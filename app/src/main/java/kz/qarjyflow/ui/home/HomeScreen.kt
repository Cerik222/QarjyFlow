@file:OptIn(ExperimentalMaterial3Api::class)

package kz.qarjyflow.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.CategoryStat
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.CategoryIcon
import kz.qarjyflow.ui.components.CurrencyChip
import kz.qarjyflow.ui.components.EmptyView
import kz.qarjyflow.ui.components.InsightCard
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.SectionCard
import kz.qarjyflow.ui.components.color
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.label
import kz.qarjyflow.ui.components.monthFull
import kz.qarjyflow.ui.theme.HeroEnd
import kz.qarjyflow.ui.theme.HeroStart
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kz.qarjyflow.util.toPercent
import java.util.Calendar

/** Stateful нұсқа: ViewModel-ді алып, күйді төмендегі stateless экранға береді. */
@Composable
fun HomeRoute(
    onAddClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val mainCurrency by viewModel.mainCurrency.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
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
        query = query,
        onQueryChange = viewModel::onQueryChange,
        snackbarHostState = snackbarHostState,
        onAddClick = onAddClick,
        onDelete = viewModel::delete,
        onCurrencyChange = viewModel::setMainCurrency,
        onClearAll = viewModel::clearAll
    )
}


@Composable
fun HomeScreen(
    state: HomeUiState,
    mainCurrency: String,
    query: String,
    onQueryChange: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    onAddClick: () -> Unit,
    onDelete: (Transaction) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            icon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
            title = { Text(stringResource(R.string.clear_all_title)) },
            text = { Text(stringResource(R.string.clear_all_text)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearAll()
                }) { Text(stringResource(R.string.confirm_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                actions = {
                    CurrencyChip(selected = mainCurrency, onSelect = onCurrencyChange)
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more_options))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.clear_all)) },
                                leadingIcon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    confirmClear = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_transaction)) }
            )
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
                is HomeUiState.Empty -> EmptyView(
                    title = stringResource(R.string.empty_transactions_title),
                    text = stringResource(R.string.empty_transactions_text),
                    modifier = Modifier.contentWidth()
                )
                is HomeUiState.Success -> HomeContent(state, query, onQueryChange, onDelete)
            }
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Success,
    query: String,
    onQueryChange: (String) -> Unit,
    onDelete: (Transaction) -> Unit
) {
    // Операцияларды күн бойынша топтаймыз: «Бүгін», «Кеше», «12 желтоқсан»
    val groups = remember(state.transactions) { state.transactions.groupBy { dayKey(it.dateMillis) } }

    LazyColumn(
        modifier = Modifier.contentWidth(),
        contentPadding = PaddingValues(bottom = 96.dp) // FAB соңғы жолды жаппауы үшін
    ) {
        item { BalanceHero(state.summary, state.thisMonth, state.mainCurrency) }

        if (state.summary.skippedCount > 0) {
            item { SkippedWarning(state.summary.skippedCount) }
        }

        if (state.topCategories.isNotEmpty()) {
            item { TopCategoriesCard(state.topCategories, state.mainCurrency) }
        }

        state.insight?.let { insight -> item { InsightCard(insight, state.mainCurrency) } }

        item {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 4.dp)) {
                Text(stringResource(R.string.recent_operations), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.swipe_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "search") { SearchField(query, onQueryChange) }

        if (state.transactions.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.search_nothing_found),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        groups.forEach { (day, dayItems) ->
            item(key = "day_$day") { DayHeader(dayItems.first().dateMillis) }
            // key: элемент жойылғанда Compose қай жол екенін дұрыс біледі
            items(dayItems, key = { it.id }) { transaction ->
                SwipeToDeleteRow(transaction, state.mainCurrency, onDelete = { onDelete(transaction) })
            }
        }
    }
}

/** Іздеу өрісі: мәтін бар кезде тазалау батырмасы шығады. */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.search_clear))
                }
            }
        } else null,
        placeholder = { Text(stringResource(R.string.search_transactions)) },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

/** Жоғарғы градиентті карточка: жалпы баланс және осы айда келген/кеткен ақша. */
@Composable
private fun BalanceHero(total: Summary, month: Summary, currency: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(HeroStart, HeroEnd)))
            .padding(20.dp)
    ) {
        Column {
            Text(stringResource(R.string.total_balance), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
            Text(
                text = total.balance.formatMoney(currency),
                color = Color.White,
                style = MaterialTheme.typography.displaySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.this_month_title) + " · " + monthFull(Calendar.getInstance().get(Calendar.MONTH)),
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HeroPill(Icons.Default.ArrowDownward, stringResource(R.string.came_in), month.income.formatMoney(currency), Modifier.weight(1f))
                HeroPill(Icons.Default.ArrowUpward, stringResource(R.string.went_out), month.expense.formatMoney(currency), Modifier.weight(1f))
            }
            if (month.income > 0) {
                Spacer(Modifier.height(14.dp))
                val share = (month.expense / month.income)
                LinearProgressIndicator(
                    progress = { share.toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (share <= 1.0) stringResource(R.string.spent_share, share.toPercent())
                    else stringResource(R.string.spent_over, (month.expense - month.income).formatMoney(currency)),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun HeroPill(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, modifier: Modifier) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
            Text(value, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Осы айда ақша ең көп кеткен 3 санат: Kaspi аналитикасы сияқты бір қарағанда түсінікті. */
@Composable
private fun TopCategoriesCard(stats: List<CategoryStat>, currency: String) {
    SectionCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.expenses_by_category), style = MaterialTheme.typography.titleMedium)
            stats.forEach { stat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryIcon(stat.category, size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(stat.category.label(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text(stat.total.formatMoney(currency), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { stat.share.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = stat.category.color(),
                            trackColor = stat.category.color().copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkippedWarning(count: Int) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.skipped_warning, count), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DayHeader(millis: Long) {
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    val text = when (dayKey(millis)) {
        dayKey(System.currentTimeMillis()) -> stringResource(R.string.today)
        dayKey(System.currentTimeMillis() - 24 * 60 * 60 * 1000L) -> stringResource(R.string.yesterday)
        else -> "${calendar.get(Calendar.DAY_OF_MONTH)} ${monthFull(calendar.get(Calendar.MONTH))}"
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, top = 14.dp, bottom = 4.dp)
    )
}

/** Солға сырғытса — жойылады (кейін Snackbar-дағы «Қайтару» арқылы қайтаруға болады). */
@Composable
private fun SwipeToDeleteRow(transaction: Transaction, mainCurrency: String, onDelete: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(LocalMoneyColors.current.expense),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = Color.White,
                    modifier = Modifier.padding(end = 20.dp)
                )
            }
        }
    ) {
        TransactionRow(transaction)
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val colors = LocalMoneyColors.current
    val isIncome = transaction.type == TransactionType.INCOME
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIcon(transaction.category)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(transaction.category.label(), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            if (transaction.note.isNotBlank()) {
                Text(
                    transaction.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = (if (isIncome) "+" else "−") + transaction.amount.formatMoney(transaction.currency),
            color = if (isIncome) colors.income else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
    }
}

/** Күннің кілті: бір күндегі операцияларды бір топқа жинау үшін. */
private fun dayKey(millis: Long): Int {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
}

@Preview(showBackground = true, name = "Басты экран")
@Preview(showBackground = true, name = "Кіші экран", widthDp = 320)
@Composable
private fun HomeScreenPreview() {
    val now = System.currentTimeMillis()
    val items = listOf(
        Transaction(1, 350_000.0, "KZT", TransactionType.INCOME, Category.SALARY, "Жалақы", now),
        Transaction(2, 12.5, "USD", TransactionType.EXPENSE, Category.FOOD, "Кофе", now),
        Transaction(3, 4_500.0, "KZT", TransactionType.EXPENSE, Category.TRANSPORT, "Такси", now - 86_400_000L)
    )
    QarjyTheme {
        HomeScreen(
            state = HomeUiState.Success(
                transactions = items,
                summary = Summary(1_200_000.0, 780_000.0, 0),
                thisMonth = Summary(395_000.0, 214_300.0, 0),
                topCategories = listOf(
                    CategoryStat(Category.HOUSING, 120_000.0, 1, 0.56),
                    CategoryStat(Category.FOOD, 54_000.0, 9, 0.25),
                    CategoryStat(Category.SHOPPING, 22_000.0, 1, 0.1)
                ),
                insight = Insight.Forecast(perDay = 12_600.0, monthTotal = 390_000.0),
                mainCurrency = "KZT"
            ),
            mainCurrency = "KZT",
            query = "", onQueryChange = {},
            snackbarHostState = SnackbarHostState(),
            onAddClick = {}, onDelete = {}, onCurrencyChange = {}, onClearAll = {}
        )
    }
}

@Preview(showBackground = true, name = "Бос")
@Composable
private fun HomeEmptyPreview() {
    QarjyTheme {
        HomeScreen(HomeUiState.Empty("KZT"), "KZT", "", {}, SnackbarHostState(), {}, {}, {}, {})
    }
}
