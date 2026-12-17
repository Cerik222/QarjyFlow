package kz.qarjyflow.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.DropdownField
import kz.qarjyflow.ui.components.EmptyView
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.icon
import kz.qarjyflow.ui.components.label
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kz.qarjyflow.util.toDateText

/** Stateful нұсқа: ViewModel-ді алып, күйді төмендегі stateless экранға береді. */
@Composable
fun HomeRoute(
    onAddClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mainCurrency by viewModel.mainCurrency.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedText = stringResource(R.string.deleted)
    val undoText = stringResource(R.string.undo)

    // Бір реттік оқиғаларды тыңдау: жойылғанда Snackbar + «Қайтару»
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                HomeEvent.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedText,
                        actionLabel = undoText,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
                }
            }
        }
    }

    HomeScreen(
        state = state,
        mainCurrency = mainCurrency,
        snackbarHostState = snackbarHostState,
        onAddClick = onAddClick,
        onDelete = viewModel::delete,
        onCurrencyChange = viewModel::setMainCurrency
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    mainCurrency: String,
    snackbarHostState: SnackbarHostState,
    onAddClick: () -> Unit,
    onDelete: (Transaction) -> Unit,
    onCurrencyChange: (String) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_transaction))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (state) {
                HomeUiState.Loading -> LoadingView()
                is HomeUiState.Empty -> Column(Modifier.contentWidth()) {
                    CurrencySelector(mainCurrency, onCurrencyChange)
                    EmptyView(
                        title = stringResource(R.string.empty_transactions_title),
                        text = stringResource(R.string.empty_transactions_text)
                    )
                }
                is HomeUiState.Success -> TransactionList(state, mainCurrency, onDelete, onCurrencyChange)
            }
        }
    }
}

@Composable
private fun TransactionList(
    state: HomeUiState.Success,
    mainCurrency: String,
    onDelete: (Transaction) -> Unit,
    onCurrencyChange: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.contentWidth(),
        contentPadding = PaddingValues(bottom = 88.dp) // FAB соңғы жолды жаппауы үшін
    ) {
        item { CurrencySelector(mainCurrency, onCurrencyChange) }
        item { BalanceCard(state.summary, state.mainCurrency) }
        if (state.summary.skippedCount > 0) {
            item { SkippedWarning(state.summary.skippedCount) }
        }
        item {
            Text(
                text = stringResource(R.string.recent_operations),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
            )
        }
        // key: элемент жойылғанда Compose қай жол екенін дұрыс біледі
        items(state.transactions, key = { it.id }) { transaction ->
            TransactionRow(transaction, onDelete = { onDelete(transaction) })
        }
    }
}

@Composable
private fun CurrencySelector(selected: String, onSelect: (String) -> Unit) {
    DropdownField(
        label = stringResource(R.string.main_currency),
        selected = selected,
        options = Currencies.supported,
        optionText = { it },
        onSelect = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun BalanceCard(summary: Summary, currency: String) {
    val colors = LocalMoneyColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(R.string.balance), style = MaterialTheme.typography.labelLarge)
            Text(
                text = summary.balance.formatMoney(currency),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MoneyColumn(stringResource(R.string.income), summary.income.formatMoney(currency), colors.income, Modifier.weight(1f))
                MoneyColumn(stringResource(R.string.expense), summary.expense.formatMoney(currency), colors.expense, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MoneyColumn(title: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.labelMedium)
        Text(value, color = color, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SkippedWarning(count: Int) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.skipped_warning, count), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TransactionRow(transaction: Transaction, onDelete: () -> Unit) {
    val colors = LocalMoneyColors.current
    val isIncome = transaction.type == TransactionType.INCOME
    val sign = if (isIncome) "+" else "−"

    ListItem(
        leadingContent = {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Icon(
                    transaction.category.icon(),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(24.dp)
                )
            }
        },
        headlineContent = { Text(transaction.category.label()) },
        supportingContent = {
            val note = if (transaction.note.isBlank()) "" else " · ${transaction.note}"
            Text(transaction.dateMillis.toDateText() + note, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = sign + transaction.amount.formatMoney(transaction.currency),
                    color = if (isIncome) colors.income else colors.expense,
                    style = MaterialTheme.typography.titleSmall
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                }
            }
        }
    )
}

@Preview(showBackground = true, name = "Тізім")
@Preview(showBackground = true, name = "Кіші экран", widthDp = 320)
@Composable
private fun HomeScreenPreview() {
    val items = listOf(
        Transaction(1, 350_000.0, "KZT", TransactionType.INCOME, Category.SALARY, "Желтоқсан", 1_765_000_000_000),
        Transaction(2, 12.5, "USD", TransactionType.EXPENSE, Category.FOOD, "Кофе", 1_765_000_000_000),
        Transaction(3, 4_500.0, "KZT", TransactionType.EXPENSE, Category.TRANSPORT, "", 1_765_000_000_000)
    )
    QarjyTheme {
        HomeScreen(
            state = HomeUiState.Success(items, Summary(350_000.0, 10_750.0, 0), "KZT"),
            mainCurrency = "KZT",
            snackbarHostState = SnackbarHostState(),
            onAddClick = {},
            onDelete = {},
            onCurrencyChange = {}
        )
    }
}

@Preview(showBackground = true, name = "Бос")
@Composable
private fun HomeEmptyPreview() {
    QarjyTheme {
        HomeScreen(HomeUiState.Empty("KZT"), "KZT", SnackbarHostState(), {}, {}, {})
    }
}
