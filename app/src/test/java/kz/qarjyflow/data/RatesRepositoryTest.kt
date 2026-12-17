package kz.qarjyflow.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.data.repository.DefaultRatesRepository
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.fake.FakeRateDao
import kz.qarjyflow.fake.FakeRatesApi
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

/** Интернетсіз, таймаут, сервер қатесі және бос жауап жағдайлары. */
class RatesRepositoryTest {

    private val api = FakeRatesApi()
    private val dao = FakeRateDao()

    private fun repository(scheduler: kotlinx.coroutines.test.TestCoroutineScheduler) = DefaultRatesRepository(
        api = api,
        dao = dao,
        ioDispatcher = StandardTestDispatcher(scheduler),
        timeoutMillis = 15_000,
        clock = { 42L }
    )

    private val okResponse = RatesResponseDto("success", "USD", 1_700_000_000, mapOf("KZT" to 500.0, "EUR" to 0.9))

    @Test
    fun `success saves rates to Room`() = runTest {
        api.response = okResponse
        val result = repository(testScheduler).refresh()

        assertEquals(RefreshResult.Success(2), result)
        assertEquals(listOf("EUR", "KZT"), repository(testScheduler).observeRates().first().map { it.code })
    }

    @Test
    fun `no internet returns NO_INTERNET and keeps old cache`() = runTest {
        api.response = okResponse
        repository(testScheduler).refresh()          // кэш толды
        api.error = IOException("offline")

        val result = repository(testScheduler).refresh()

        assertEquals(RefreshResult.Failure(AppError.NO_INTERNET), result)
        assertEquals(2, dao.count())                  // ескі бағам өшпеді
        assertEquals(1 + 3, api.calls)                // 1 сәтті + 3 әрекет (retry)
    }

    @Test
    fun `socket timeout returns TIMEOUT`() = runTest {
        api.error = SocketTimeoutException()
        assertEquals(RefreshResult.Failure(AppError.TIMEOUT), repository(testScheduler).refresh())
    }

    @Test
    fun `slow server hits withTimeout`() = runTest {
        api.response = okResponse
        api.delayMillis = 60_000
        assertEquals(RefreshResult.Failure(AppError.TIMEOUT), repository(testScheduler).refresh())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `http error returns SERVER`() = runTest {
        api.error = HttpException(Response.error<Any>(503, "".toResponseBody()))
        assertEquals(RefreshResult.Failure(AppError.SERVER), repository(testScheduler).refresh())
    }

    @Test
    fun `empty rates return EMPTY_RESPONSE`() = runTest {
        api.response = RatesResponseDto("success", "USD", null, emptyMap())
        assertEquals(RefreshResult.Failure(AppError.EMPTY_RESPONSE), repository(testScheduler).refresh())
    }

    @Test
    fun `api error result returns EMPTY_RESPONSE`() = runTest {
        api.response = RatesResponseDto("error", null, null, null)
        assertEquals(RefreshResult.Failure(AppError.EMPTY_RESPONSE), repository(testScheduler).refresh())
    }
}
