package kz.qarjyflow.ui

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.fake.FakeRatesRepository
import kz.qarjyflow.fake.FakeSettingsRepository
import kz.qarjyflow.fake.FakeTransactionRepository
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.fake.TestData.tx
import kz.qarjyflow.ui.home.HomeEvent
import kz.qarjyflow.ui.home.HomeUiState
import kz.qarjyflow.ui.home.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `empty database gives Empty state`() = runTest {
        val vm = HomeViewModel(FakeTransactionRepository(), FakeRatesRepository(TestData.rates()), FakeSettingsRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} } // WhileSubscribed: жазылушы керек

        assertEquals(HomeUiState.Empty("KZT"), vm.uiState.value)
    }

    @Test
    fun `balance is shown in main currency`() = runTest {
        val transactions = FakeTransactionRepository(
            listOf(
                tx(1, 200.0, currency = "USD", type = TransactionType.INCOME), // 100 000 KZT
                tx(2, 20_000.0)
            )
        )
        val vm = HomeViewModel(transactions, FakeRatesRepository(TestData.rates()), FakeSettingsRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals(80_000.0, state.summary.balance, 0.001)
    }

    @Test
    fun `changing main currency recalculates balance`() = runTest {
        val settings = FakeSettingsRepository("KZT")
        val vm = HomeViewModel(
            FakeTransactionRepository(listOf(tx(1, 1_000.0, type = TransactionType.INCOME))),
            FakeRatesRepository(TestData.rates()),
            settings
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.setMainCurrency("USD")

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals("USD", state.mainCurrency)
        assertEquals(2.0, state.summary.balance, 0.001)
    }

    @Test
    fun `stale cache triggers refresh, fresh cache does not`() = runTest {
        val empty = FakeRatesRepository()
        HomeViewModel(FakeTransactionRepository(), empty, FakeSettingsRepository())
        assertEquals(1, empty.refreshCalls)

        val fresh = FakeRatesRepository(TestData.rates(updatedAt = System.currentTimeMillis()))
        HomeViewModel(FakeTransactionRepository(), fresh, FakeSettingsRepository())
        assertEquals(0, fresh.refreshCalls)
    }

    @Test
    fun `delete emits event and undo restores transaction`() = runTest {
        val item = tx(1, 500.0)
        val repo = FakeTransactionRepository(listOf(item))
        val vm = HomeViewModel(repo, FakeRatesRepository(TestData.rates()), FakeSettingsRepository())

        val event = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { assertEquals(HomeEvent.Deleted, vm.events.first()) }
        vm.delete(item)
        assertTrue(repo.current.isEmpty())
        assertTrue(event.isCompleted)

        vm.undoDelete()
        assertEquals(listOf(item), repo.current)
    }

    @Test
    fun `this month summary ignores older transactions`() = runTest {
        val now = 1_765_000_000_000L
        val repo = FakeTransactionRepository(
            listOf(
                tx(1, 1_000.0, date = now),
                tx(2, 5_000.0, date = 0L) // 1970 жыл
            )
        )
        val vm = HomeViewModel(repo, FakeRatesRepository(TestData.rates()), FakeSettingsRepository(), clock = { now })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals(1_000.0, state.thisMonth.expense, 0.001)
        assertEquals(6_000.0, state.summary.expense, 0.001)
    }

    @Test
    fun `search filters list but not summary`() = runTest {
        val coffee = tx(1, 1_000.0, category = Category.FOOD).copy(note = "Кофе")
        val bus = tx(2, 500.0, category = Category.TRANSPORT)
        val vm = HomeViewModel(
            FakeTransactionRepository(listOf(coffee, bus)),
            FakeRatesRepository(TestData.rates()),
            FakeSettingsRepository(),
            categoryLabel = { if (it == Category.TRANSPORT) "Көлік" else "Тамақ" }
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        fun state() = vm.uiState.value as HomeUiState.Success
        assertEquals(setOf(coffee, bus), state().transactions.toSet())

        vm.onQueryChange("көлік")
        advanceTimeBy(400)
        assertEquals(listOf(bus), state().transactions)
        assertEquals(1_500.0, state().summary.expense, 0.001)

        vm.onQueryChange("")
        advanceTimeBy(1)
        assertEquals(setOf(coffee, bus), state().transactions.toSet())
    }

    @Test
    fun `clearAll removes everything`() = runTest {
        val repo = FakeTransactionRepository(listOf(tx(1, 1.0), tx(2, 2.0)))
        val vm = HomeViewModel(repo, FakeRatesRepository(TestData.rates()), FakeSettingsRepository())
        vm.clearAll()
        assertTrue(repo.current.isEmpty())
    }
}
