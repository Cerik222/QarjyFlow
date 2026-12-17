package kz.qarjyflow.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kz.qarjyflow.data.local.dao.RateDao
import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.remote.RatesApi
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.domain.model.Transaction

/** Room-сыз, жадта жұмыс істейтін репозиторий: ViewModel тесттері үшін. */
class FakeTransactionRepository(initial: List<Transaction> = emptyList()) : TransactionRepository {
    private val items = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    val current: List<Transaction> get() = items.value

    override fun observeTransactions(): Flow<List<Transaction>> = items

    override suspend fun add(transaction: Transaction) {
        val withId = if (transaction.id == 0L) transaction.copy(id = nextId++) else transaction
        items.update { list -> list.filterNot { it.id == withId.id } + withId }
    }

    override suspend fun addAll(transactions: List<Transaction>) {
        transactions.forEach { add(it) }
    }

    override suspend fun delete(id: Long) {
        items.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun clearAll() {
        items.value = emptyList()
    }
}

class FakeRatesRepository(
    initial: List<CurrencyRate> = emptyList(),
    var nextResult: RefreshResult = RefreshResult.Success(0)
) : RatesRepository {
    val rates = MutableStateFlow(initial)
    var refreshCalls = 0
        private set

    override fun observeRates(): Flow<List<CurrencyRate>> = rates

    override suspend fun refresh(): RefreshResult {
        refreshCalls++
        return nextResult
    }

    override suspend fun ensureFallbackRates(ratesPerUsd: Map<String, Double>) {
        if (rates.value.isEmpty()) rates.value = ratesPerUsd.map { (c, v) -> CurrencyRate(c, v, 0L) }
    }
}

class FakeSettingsRepository(currency: String = "KZT") : SettingsRepository {
    private val _main = MutableStateFlow(currency)
    override val mainCurrency: StateFlow<String> = _main.asStateFlow()
    override fun setMainCurrency(code: String) {
        _main.value = code
    }

    var demoSeeded = false
    override fun isDemoSeeded(): Boolean = demoSeeded
    override fun markDemoSeeded() {
        demoSeeded = true
    }
}

class FakeRateDao : RateDao {
    val rows = MutableStateFlow<List<RateEntity>>(emptyList())

    override fun observeAll(): Flow<List<RateEntity>> = rows

    override suspend fun upsertAll(rates: List<RateEntity>) {
        val byCode = rows.value.associateBy { it.code }.toMutableMap()
        rates.forEach { byCode[it.code] = it }
        rows.value = byCode.values.sortedBy { it.code }
    }

    override suspend fun count(): Int = rows.value.size
}

/** API-дің орнына: не жауап қайтарады, не берілген қатені лақтырады. */
class FakeRatesApi(
    var response: RatesResponseDto? = null,
    var error: Throwable? = null,
    var delayMillis: Long = 0
) : RatesApi {
    var calls = 0
        private set

    override suspend fun getLatestRates(base: String): RatesResponseDto {
        calls++
        if (delayMillis > 0) kotlinx.coroutines.delay(delayMillis)
        error?.let { throw it }
        return response ?: error("response is not set")
    }
}
