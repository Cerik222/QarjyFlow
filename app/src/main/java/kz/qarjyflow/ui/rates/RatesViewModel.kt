package kz.qarjyflow.ui.rates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.qarjyflow.data.mapper.toRateMap
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.domain.CurrencyConverter
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.util.isOlderThan
import kz.qarjyflow.util.toAmountOrNull

/** Бір жол: 1 [code] негізгі валютада қанша тұрады. */
data class RateRow(val code: String, val valueInMain: Double)

sealed class RatesUiState {
    data object Loading : RatesUiState()
    data class Error(val error: AppError) : RatesUiState()   // кэш бос және жүктеу сәтсіз
    data class Success(
        val rows: List<RateRow>,
        val mainCurrency: String,
        val updatedAtMillis: Long,
        val isRefreshing: Boolean,
        val isStale: Boolean
    ) : RatesUiState()
}

data class ConverterState(
    val amountText: String = "100",
    val from: String = "USD",
    val to: String = "KZT",
    val result: Double? = null
)

@OptIn(FlowPreview::class)
class RatesViewModel(
    private val ratesRepository: RatesRepository,
    settingsRepository: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val lastError = MutableStateFlow<AppError?>(null)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Кэш бар кезде шыққан қате Snackbar ретінде бір рет көрсетіледі. */
    private val _errors = MutableSharedFlow<AppError>()
    val errors: SharedFlow<AppError> = _errors.asSharedFlow()

    private val debouncedQuery = _query
        .debounce(300) // әр әріп сайын емес, жазу тоқтағанда сүзгілейміз
        .distinctUntilChanged()

    val uiState: StateFlow<RatesUiState> = combine(
        ratesRepository.observeRates(),
        settingsRepository.mainCurrency,
        isRefreshing,
        lastError,
        debouncedQuery
    ) { rates, main, refreshing, error, query ->
        buildState(rates, main, refreshing, error, query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RatesUiState.Loading)

    private val _converter = MutableStateFlow(ConverterState(to = settingsRepository.mainCurrency.value))

    val converter: StateFlow<ConverterState> = combine(
        _converter,
        ratesRepository.observeRates()
    ) { form, rates ->
        val amount = form.amountText.toAmountOrNull()
        form.copy(result = amount?.let { CurrencyConverter.convert(it, form.from, form.to, rates.toRateMap()) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), _converter.value)

    init {
        viewModelScope.launch {
            val cached = ratesRepository.observeRates().first()
            val newest = cached.maxOfOrNull { it.updatedAtMillis }
            if (newest == null || newest.isOlderThan(STALE_AFTER_MILLIS, clock())) refresh()
        }
    }

    fun refresh() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            lastError.value = null
            when (val result = ratesRepository.refresh()) {
                is RefreshResult.Success -> Unit
                is RefreshResult.Failure -> {
                    lastError.value = result.error
                    _errors.emit(result.error)
                }
            }
            isRefreshing.value = false
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onConverterAmountChange(text: String) = _converter.update { it.copy(amountText = text) }
    fun onConverterFromChange(code: String) = _converter.update { it.copy(from = code) }
    fun onConverterToChange(code: String) = _converter.update { it.copy(to = code) }
    fun swapConverter() = _converter.update { it.copy(from = it.to, to = it.from) }

    private fun buildState(
        rates: List<CurrencyRate>,
        main: String,
        refreshing: Boolean,
        error: AppError?,
        query: String
    ): RatesUiState {
        if (rates.isEmpty()) {
            return if (error != null && !refreshing) RatesUiState.Error(error) else RatesUiState.Loading
        }
        val map = rates.toRateMap()
        val rows = rates
            .asSequence()
            .filter { it.code != main }
            .filter { query.isBlank() || it.code.contains(query.trim(), ignoreCase = true) }
            .mapNotNull { rate ->
                CurrencyConverter.convert(1.0, rate.code, main, map)?.let { RateRow(rate.code, it) }
            }
            .toList()
        val updatedAt = rates.maxOf { it.updatedAtMillis }
        return RatesUiState.Success(
            rows = rows,
            mainCurrency = main,
            updatedAtMillis = updatedAt,
            isRefreshing = refreshing,
            isStale = updatedAt.isOlderThan(STALE_AFTER_MILLIS, clock())
        )
    }

    companion object {
        const val STALE_AFTER_MILLIS = 24 * 60 * 60 * 1000L
    }
}
