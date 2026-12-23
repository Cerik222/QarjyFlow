package kz.qarjyflow.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.util.toAmountOrNull
import java.util.Calendar
import java.util.TimeZone

/** Форманың күйі. Экран осыны көрсетеді, өзгерісті ViewModel-ге жібереді (бір бағытты ағын). */
data class AddFormState(
    val amountText: String = "",
    val currency: String,
    val type: TransactionType = TransactionType.EXPENSE,
    val category: Category = Category.FOOD,
    val note: String = "",
    val dateMillis: Long = 0L, // операция күні (әдепкі — бүгін)
    val showAmountError: Boolean = false,
    val isSaving: Boolean = false
)

class AddTransactionViewModel(
    private val repository: TransactionRepository,
    settingsRepository: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _state = MutableStateFlow(
        AddFormState(currency = settingsRepository.mainCurrency.value, dateMillis = clock())
    )
    val state: StateFlow<AddFormState> = _state.asStateFlow()

    /** Сақталғанда экран артқа қайтуы үшін бір реттік оқиға. */
    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved.asSharedFlow()

    fun onAmountChange(text: String) =
        _state.update { it.copy(amountText = text, showAmountError = false) }

    fun onCurrencyChange(code: String) = _state.update { it.copy(currency = code) }

    /** Түр ауысса, санат та сол түрдің алғашқы санатына ауысады. */
    fun onTypeChange(type: TransactionType) = _state.update {
        val category = if (it.category.type == type) it.category else Category.forType(type).first()
        it.copy(type = type, category = category)
    }

    fun onCategoryChange(category: Category) = _state.update { it.copy(category = category) }

    fun onNoteChange(note: String) = _state.update { it.copy(note = note.take(MAX_NOTE_LENGTH)) }

    /**
     * DatePicker күнді UTC бойынша түн ортасы ретінде береді.
     * Сағат белдеуіне байланысты күн ауысып кетпеуі үшін жыл/ай/күнді алып,
     * жергілікті уақыт бойынша сол күннің 12:00-іне қоямыз. Болашақ күнді қабылдамаймыз.
     */
    fun onDateSelected(utcMillis: Long) {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
        val local = Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 12, 0)
        }.timeInMillis
        _state.update { it.copy(dateMillis = minOf(local, clock())) }
    }

    fun save() {
        val form = _state.value
        if (form.isSaving) return // батырманы екі рет басудан қорғау

        val amount = form.amountText.toAmountOrNull()
        if (amount == null) {
            _state.update { it.copy(showAmountError = true) }
            return
        }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            repository.add(
                Transaction(
                    amount = amount,
                    currency = form.currency,
                    type = form.type,
                    category = form.category,
                    note = form.note.trim(),
                    dateMillis = form.dateMillis
                )
            )
            _state.update { it.copy(isSaving = false) }
            _saved.emit(Unit)
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 100
    }
}
