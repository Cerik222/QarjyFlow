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
}
