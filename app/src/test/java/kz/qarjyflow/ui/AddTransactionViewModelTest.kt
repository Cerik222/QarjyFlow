package kz.qarjyflow.ui

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.fake.FakeSettingsRepository
import kz.qarjyflow.fake.FakeTransactionRepository
import kz.qarjyflow.ui.add.AddTransactionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = FakeTransactionRepository()
    private val vm = AddTransactionViewModel(repo, FakeSettingsRepository("EUR"), clock = { 777L })

    @Test
    fun `default currency is main currency`() {
        assertEquals("EUR", vm.state.value.currency)
    }

    @Test
    fun `invalid amount shows error and saves nothing`() {
        vm.onAmountChange("abc")
        vm.save()
        assertTrue(vm.state.value.showAmountError)
        assertTrue(repo.current.isEmpty())
    }

    @Test
    fun `typing clears amount error`() {
        vm.save()
        vm.onAmountChange("1")
        assertEquals(false, vm.state.value.showAmountError)
    }

    @Test
    fun `switching type picks a category of that type`() {
        vm.onTypeChange(TransactionType.INCOME)
        assertEquals(TransactionType.INCOME, vm.state.value.category.type)
    }

    @Test
    fun `valid form is saved and saved event is sent`() = runTest {
        vm.onAmountChange("1 500,5")
        vm.onCategoryChange(Category.TRANSPORT)
        vm.onNoteChange("  такси  ")

        val saved = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.saved.first() }
        vm.save()

        val t = repo.current.single()
        assertEquals(1500.5, t.amount, 0.0)
        assertEquals("EUR", t.currency)
        assertEquals(Category.TRANSPORT, t.category)
        assertEquals("такси", t.note)
        assertEquals(777L, t.dateMillis)
        assertTrue(saved.isCompleted)
    }

    @Test
    fun `default date is today and selected date is saved`() = runTest {
        assertEquals(777L, vm.state.value.dateMillis)

        val vmLater = AddTransactionViewModel(repo, FakeSettingsRepository(), clock = { 1_800_000_000_000L })
        // 2026-12-01 00:00 UTC — DatePicker осылай береді
        vmLater.onDateSelected(1_796_083_200_000L)
        val picked = java.util.Calendar.getInstance().apply { timeInMillis = vmLater.state.value.dateMillis }
        assertEquals(2026, picked.get(java.util.Calendar.YEAR))
        assertEquals(java.util.Calendar.DECEMBER, picked.get(java.util.Calendar.MONTH))
        assertEquals(1, picked.get(java.util.Calendar.DAY_OF_MONTH))

        vmLater.onAmountChange("500")
        vmLater.save()
        assertEquals(vmLater.state.value.dateMillis, repo.current.single().dateMillis)
    }

    @Test
    fun `future date is not allowed`() {
        vm.onDateSelected(1_900_000_000_000L)
        assertEquals(777L, vm.state.value.dateMillis)
    }
}
