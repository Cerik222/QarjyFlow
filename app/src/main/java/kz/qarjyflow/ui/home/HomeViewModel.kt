package kz.qarjyflow.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.qarjyflow.data.mapper.toRateMap
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.Analytics
import kz.qarjyflow.domain.CategoryStat
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.Insights
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.util.isOlderThan
import kz.qarjyflow.util.startOfMonth

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Empty(val mainCurrency: String) : HomeUiState()
    data class Success(
        val transactions: List<Transaction>,
        val summary: Summary,      // барлық уақыттағы баланс
        val thisMonth: Summary,    // осы айда қанша келді / кетті
        val topCategories: List<CategoryStat>, // осы айдағы ең үлкен 3 шығыс санаты
        val insight: Insight?,     // басты экрандағы бір кеңес
        val mainCurrency: String
    ) : HomeUiState()
}

/** Бір реттік оқиғалар: экран Snackbar көрсетеді (SharedFlow, 12-дәріс). */
sealed class HomeEvent {
    data object Deleted : HomeEvent()
}

class HomeViewModel(
    private val transactionRepository: TransactionRepository,
    private val ratesRepository: RatesRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        transactionRepository.observeTransactions(),
        ratesRepository.observeRates(),
        settingsRepository.mainCurrency
    ) { transactions, rates, currency ->
        if (transactions.isEmpty()) {
            HomeUiState.Empty(currency)
        } else {
            val rateMap = rates.toRateMap()
            val monthStart = clock().startOfMonth()
            val thisMonth = transactions.filter { it.dateMillis >= monthStart }
            val insights = Insights.build(transactions, currency, rateMap, clock())
            HomeUiState.Success(
                transactions = transactions,
                summary = Analytics.summary(transactions, currency, rateMap),
                thisMonth = Analytics.summary(thisMonth, currency, rateMap),
                topCategories = Analytics.expensesByCategory(thisMonth, currency, rateMap).take(3),
                // Ескерту маңыздырақ, сондықтан бірінші соны көрсетеміз
                insight = insights.firstOrNull { it is Insight.Overspending }
                    ?: insights.firstOrNull { it is Insight.CategoryGrowth }
                    ?: insights.firstOrNull { it is Insight.Forecast },
                mainCurrency = currency
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000), // экран бұрылғанда 5 с ішінде қайта жазылмайды
        initialValue = HomeUiState.Loading
    )

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    val mainCurrency: StateFlow<String> = settingsRepository.mainCurrency

    private var lastDeleted: Transaction? = null

    init {
        refreshRatesIfStale()
    }

    /** Бағам кэші бос не 6 сағаттан ескі болса, фонда жаңартамыз. Қате болса үнсіз: кэш көрсетіле береді. */
    private fun refreshRatesIfStale() {
        viewModelScope.launch {
            val cached = ratesRepository.observeRates().first()
            val newest = cached.maxOfOrNull { it.updatedAtMillis }
            if (newest == null || newest.isOlderThan(STALE_AFTER_MILLIS)) {
                ratesRepository.refresh()
            }
        }
    }

    fun delete(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.delete(transaction.id)
            lastDeleted = transaction
            _events.emit(HomeEvent.Deleted)
        }
    }

    fun undoDelete() {
        val transaction = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch { transactionRepository.add(transaction) }
    }

    /** Барлық операцияны өшіру (мысалы, демо деректерден кейін өз деректеріңізді бастау үшін). */
    fun clearAll() {
        viewModelScope.launch { transactionRepository.clearAll() }
    }

    fun setMainCurrency(code: String) = settingsRepository.setMainCurrency(code)

    companion object {
        const val STALE_AFTER_MILLIS = 6 * 60 * 60 * 1000L
    }
}
