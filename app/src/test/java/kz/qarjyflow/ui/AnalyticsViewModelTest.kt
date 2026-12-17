package kz.qarjyflow.ui

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.fake.FakeRatesRepository
import kz.qarjyflow.fake.FakeSettingsRepository
import kz.qarjyflow.fake.FakeTransactionRepository
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.fake.TestData.tx
import kz.qarjyflow.ui.analytics.AnalyticsUiState
import kz.qarjyflow.ui.analytics.AnalyticsViewModel
import kz.qarjyflow.ui.analytics.Period
import kz.qarjyflow.util.startOfMonth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val now = 1_765_000_000_000L // 2025 жылдың желтоқсаны
    private val oldDate = now.startOfMonth() - 1

    private fun vm() = AnalyticsViewModel(
        FakeTransactionRepository(
            listOf(
                tx(1, 1_000.0, category = Category.FOOD, date = now),
                tx(2, 9_000.0, category = Category.HOUSING, date = oldDate) // өткен ай
            )
        ),
        FakeRatesRepository(TestData.rates()),
        FakeSettingsRepository(),
        clock = { now }
    )

    @Test
    fun `this month shows only current month expenses`() = runTest {
        val vm = vm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value as AnalyticsUiState.Success
        assertEquals(listOf(Category.FOOD), state.stats.map { it.category })
    }

    @Test
    fun `all time includes old expenses`() = runTest {
        val vm = vm()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.selectPeriod(Period.ALL_TIME)

        val state = vm.uiState.value as AnalyticsUiState.Success
        assertEquals(listOf(Category.HOUSING, Category.FOOD), state.stats.map { it.category })
        assertEquals(10_000.0, state.summary.expense, 0.001)
        assertEquals(6, state.months.size)
        assertEquals(1_000.0, state.months.last().expense, 0.001)
    }
}
