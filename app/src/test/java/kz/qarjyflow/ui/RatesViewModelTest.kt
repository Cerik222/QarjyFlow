package kz.qarjyflow.ui

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.fake.FakeRatesRepository
import kz.qarjyflow.fake.FakeSettingsRepository
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.ui.rates.RatesUiState
import kz.qarjyflow.ui.rates.RatesViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RatesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `no cache and no internet shows Error state`() = runTest {
        val repo = FakeRatesRepository(nextResult = RefreshResult.Failure(AppError.NO_INTERNET))
        val vm = RatesViewModel(repo, FakeSettingsRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceTimeBy(500)

        assertEquals(RatesUiState.Error(AppError.NO_INTERNET), vm.uiState.value)
    }

    @Test
    fun `cache is shown even when refresh fails (offline-first)`() = runTest {
        val repo = FakeRatesRepository(
            initial = TestData.rates(updatedAt = 0L), // ескі кэш -> init-те refresh шақырылады
            nextResult = RefreshResult.Failure(AppError.TIMEOUT)
        )
        val vm = RatesViewModel(repo, FakeSettingsRepository("KZT"), clock = { 2 * RatesViewModel.STALE_AFTER_MILLIS })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceTimeBy(500)

        val state = vm.uiState.value as RatesUiState.Success
        assertTrue(state.isStale)
        assertEquals(setOf("USD", "EUR"), state.rows.map { it.code }.toSet())
        assertEquals(500.0, state.rows.first { it.code == "USD" }.valueInMain, 0.001)
    }

    @Test
    fun `refresh error is sent once as event`() = runTest {
        val repo = FakeRatesRepository(TestData.rates(updatedAt = System.currentTimeMillis()))
        val vm = RatesViewModel(repo, FakeSettingsRepository())
        repo.nextResult = RefreshResult.Failure(AppError.SERVER)

        val error = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { assertEquals(AppError.SERVER, vm.errors.first()) }
        vm.refresh()
        assertTrue(error.isCompleted)
    }

    @Test
    fun `search filters rows after debounce`() = runTest {
        val repo = FakeRatesRepository(TestData.rates(updatedAt = System.currentTimeMillis()))
        val vm = RatesViewModel(repo, FakeSettingsRepository("KZT"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onQueryChange("eu")
        advanceTimeBy(400)

        val state = vm.uiState.value as RatesUiState.Success
        assertEquals(listOf("EUR"), state.rows.map { it.code })
    }

    @Test
    fun `converter calculates and swaps`() = runTest {
        val repo = FakeRatesRepository(TestData.rates(updatedAt = System.currentTimeMillis()))
        val vm = RatesViewModel(repo, FakeSettingsRepository("KZT"))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.converter.collect {} }

        vm.onConverterAmountChange("10")
        vm.onConverterFromChange("EUR")
        assertEquals(10_000.0, vm.converter.value.result!!, 0.001)

        vm.swapConverter()
        assertEquals("KZT", vm.converter.value.from)
        assertEquals(0.01, vm.converter.value.result!!, 0.0001)
    }
}
