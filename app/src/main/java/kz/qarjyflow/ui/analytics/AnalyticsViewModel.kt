package kz.qarjyflow.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kz.qarjyflow.data.mapper.toRateMap
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.Analytics
import kz.qarjyflow.domain.CategoryStat
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.Insights
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.MonthStat
import kz.qarjyflow.domain.MonthlyAnalytics
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.util.startOfMonth

enum class Period { THIS_MONTH, ALL_TIME }

sealed class AnalyticsUiState {
    data object Loading : AnalyticsUiState()
    data object Empty : AnalyticsUiState()
    data class Success(
        val stats: List<CategoryStat>,
        val summary: Summary,
        val months: List<MonthStat>, // соңғы 6 ай (график үшін), кезең сүзгісіне тәуелді емес
        val insights: List<Insight>,  // кеңестер (осы ай бойынша)
        val previousByCategory: Map<Category, Double>, // өткен айдағы шығыс, салыстыру үшін (тек «Осы ай»)
        val currency: String
    ) : AnalyticsUiState()
}

class AnalyticsViewModel(
    transactionRepository: TransactionRepository,
    ratesRepository: RatesRepository,
    settingsRepository: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _period = MutableStateFlow(Period.THIS_MONTH)
    val period: StateFlow<Period> = _period.asStateFlow()

    val uiState: StateFlow<AnalyticsUiState> = combine(
        transactionRepository.observeTransactions(),
        ratesRepository.observeRates(),
        settingsRepository.mainCurrency,
        _period
    ) { transactions, rates, currency, period ->
        val from = if (period == Period.THIS_MONTH) clock().startOfMonth() else 0L
        val filtered = transactions.filter { it.dateMillis >= from }
        val rateMap = rates.toRateMap()
        val stats = Analytics.expensesByCategory(filtered, currency, rateMap)
        if (filtered.isEmpty()) {
            AnalyticsUiState.Empty
        } else {
            AnalyticsUiState.Success(
                stats = stats,
                summary = Analytics.summary(filtered, currency, rateMap),
                months = MonthlyAnalytics.lastMonths(transactions, currency, rateMap, months = 6, now = clock()),
                insights = Insights.build(transactions, currency, rateMap, clock()),
                previousByCategory = if (period == Period.THIS_MONTH) {
                    Insights.previousMonthByCategory(transactions, currency, rateMap, clock())
                } else emptyMap(),
                currency = currency
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState.Loading)

    fun selectPeriod(period: Period) {
        _period.value = period
    }
}
