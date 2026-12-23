package kz.qarjyflow.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kz.qarjyflow.util.toDateText
import kz.qarjyflow.util.toPickerUtcMillis
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.DropdownField
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.color
import kz.qarjyflow.ui.components.icon
import kz.qarjyflow.ui.components.label
import kz.qarjyflow.ui.theme.QarjyTheme

@Composable
fun AddTransactionRoute(
    onBack: () -> Unit,
    viewModel: AddTransactionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Сақталды деген оқиға келгенде алдыңғы экранға қайтамыз
    LaunchedEffect(viewModel) {
        viewModel.saved.collect { onBack() }
    }

    AddTransactionScreen(
        state = state,
        onBack = onBack,
        onAmountChange = viewModel::onAmountChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onTypeChange = viewModel::onTypeChange,
        onCategoryChange = viewModel::onCategoryChange,
        onNoteChange = viewModel::onNoteChange,
        onDateSelected = viewModel::onDateSelected,
        onSave = viewModel::save
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    state: AddFormState,
    onBack: () -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onCategoryChange: (Category) -> Unit,
    onNoteChange: (String) -> Unit,
    onDateSelected: (Long) -> Unit,
    onSave: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    if (showDatePicker) {
        TransactionDatePicker(
            initialMillis = state.dateMillis,
            onConfirm = { millis ->
                onDateSelected(millis)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_transaction)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(), // пернетақта ашылса, батырма жабылмайды
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .contentWidth()
                    .verticalScroll(rememberScrollState()) // кіші экранда айналдыруға болады
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TypeSelector(state.type, onTypeChange)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.amountText,
                        onValueChange = onAmountChange,
                        label = { Text(stringResource(R.string.amount)) },
                        isError = state.showAmountError,
                        supportingText = if (state.showAmountError) {
                            { Text(stringResource(R.string.amount_error)) }
                        } else null,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                        modifier = Modifier.weight(1.4f)
                    )
                    DropdownField(
                        label = stringResource(R.string.currency),
                        selected = state.currency,
                        options = Currencies.supported,
                        optionText = { it },
                        onSelect = onCurrencyChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
                CategoryGrid(
                    categories = Category.forType(state.type),
                    selected = state.category,
                    onSelect = onCategoryChange
                )

                // Күн: батырманы басқанда күнтізбе ашылады
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.date_label, state.dateMillis.toDateText()))
                }

                OutlinedTextField(
                    value = state.note,
                    onValueChange = onNoteChange,
                    label = { Text(stringResource(R.string.note)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    }
}

/** Material 3 күнтізбесі. Болашақ күндерді таңдауға болмайды. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDatePicker(initialMillis: Long, onConfirm: (Long) -> Unit, onDismiss: () -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis.toPickerUtcMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis <= System.currentTimeMillis().toPickerUtcMillis()
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { pickerState.selectedDateMillis?.let(onConfirm) ?: onDismiss() }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

/** Санаттар торы: иконкасы мен түсі бар чиптер — ашылмалы тізімнен түсініктірек. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryGrid(categories: List<Category>, selected: Category, onSelect: (Category) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(category.label()) },
                leadingIcon = {
                    Icon(category.icon(), contentDescription = null, tint = category.color(), modifier = Modifier.size(18.dp))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TypeSelector(selected: TransactionType, onSelect: (TransactionType) -> Unit) {
    val types = listOf(TransactionType.EXPENSE, TransactionType.INCOME)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        types.forEachIndexed { index, type ->
            SegmentedButton(
                selected = type == selected,
                onClick = { onSelect(type) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size)
            ) {
                Text(
                    stringResource(if (type == TransactionType.INCOME) R.string.income else R.string.expense)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, widthDp = 320, name = "Кіші экран, қате")
@Composable
private fun AddTransactionPreview() {
    QarjyTheme {
        AddTransactionScreen(
            state = AddFormState(amountText = "abc", currency = "KZT", showAmountError = true),
            onBack = {}, onAmountChange = {}, onCurrencyChange = {}, onTypeChange = {},
            onCategoryChange = {}, onNoteChange = {}, onDateSelected = {}, onSave = {}
        )
    }
}
