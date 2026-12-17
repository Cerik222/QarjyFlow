package kz.qarjyflow.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kz.qarjyflow.data.local.dao.RateDao
import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.mapper.toDomain
import kz.qarjyflow.data.mapper.toEntities
import kz.qarjyflow.data.remote.RatesApi
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.util.retryWithBackoff
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException

interface RatesRepository {
    /** Экран бағамды ТЕК осы жерден (Room-нан) оқиды — single source of truth. */
    fun observeRates(): Flow<List<CurrencyRate>>

    /** Желіден жаңа бағам алып, Room-ға жазады. Құламайды, нәтижені қайтарады. */
    suspend fun refresh(): RefreshResult

    /** Кэш бос болса, шамамен алынған бағамдарды жазады (интернетсіз алғашқы іске қосу үшін). */
    suspend fun ensureFallbackRates(ratesPerUsd: Map<String, Double>)
}

/**
 * Offline-first репозиторий:
 * 1) экран Room-дағы кэшті бірден көрсетеді;
 * 2) refresh() желіден жүктеп, Room-ды жаңартады;
 * 3) Room өзгерсе, Flow экранға жаңа тізімді өзі жібереді.
 */
class DefaultRatesRepository(
    private val api: RatesApi,
    private val dao: RateDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeoutMillis: Long = 15_000,
    private val clock: () -> Long = System::currentTimeMillis
) : RatesRepository {

    override fun observeRates(): Flow<List<CurrencyRate>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun ensureFallbackRates(ratesPerUsd: Map<String, Double>) {
        if (dao.count() > 0) return
        // updatedAt = 0: экран бұл бағамды «ескірген» деп көрсетеді
        dao.upsertAll(ratesPerUsd.map { (code, value) -> RateEntity(code, value, updatedAtMillis = 0L) })
    }

    override suspend fun refresh(): RefreshResult = withContext(ioDispatcher) {
        try {
            // withTimeoutOrNull: уақыт бітсе null қайтарады (OkHttp таймаутына қосымша қорғаныс)
            val response = withTimeoutOrNull(timeoutMillis) {
                retryWithBackoff(times = 3) { api.getLatestRates("USD") }
            } ?: return@withContext RefreshResult.Failure(AppError.TIMEOUT)

            val entities = response.toEntities(nowMillis = clock())
            if (response.result != "success" || entities.isEmpty()) {
                return@withContext RefreshResult.Failure(AppError.EMPTY_RESPONSE)
            }

            dao.upsertAll(entities)
            RefreshResult.Success(entities.size)
        } catch (e: CancellationException) {
            throw e // корутин тоқтатылды: қатені жұтпаймыз
        } catch (e: SocketTimeoutException) {
            RefreshResult.Failure(AppError.TIMEOUT)
        } catch (e: IOException) {
            RefreshResult.Failure(AppError.NO_INTERNET)
        } catch (e: HttpException) {
            RefreshResult.Failure(AppError.SERVER)
        } catch (e: Exception) {
            RefreshResult.Failure(AppError.UNKNOWN)
        }
    }
}
