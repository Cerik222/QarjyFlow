package kz.qarjyflow.ui.analytics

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import kz.qarjyflow.domain.MonthStat
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.CategoryIcon
import kz.qarjyflow.ui.components.DonutChart
import kz.qarjyflow.ui.components.EmptyView
import kz.qarjyflow.ui.components.InsightCard
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.MonthlyBarChart
import kz.qarjyflow.ui.components.SectionCard
import kz.qarjyflow.ui.components.color
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.label
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kz.qarjyflow.util.toPercent

@Composable
fun AnalyticsRoute(viewModel: AnalyticsViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    AnalyticsScreen(state, period, onPeriodChange = viewModel::selectPeriod)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    state: AnalyticsUiState,
    period: Period,
    onPeriodChange: (Period) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.nav_analytics), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.contentWidth()) {
                PeriodChips(period, onPeriodChange)
                when (state) {
                    AnalyticsUiState.Loading -> LoadingView()
                    AnalyticsUiState.Empty -> EmptyView(stringResource(R.string.empty_analytics))
                    is AnalyticsUiState.Success -> AnalyticsContent(state)
                }
            }
        }
    }
}

@Composable
private fun PeriodChips(selected: Period, onSelect: (Period) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selected == Period.THIS_MONTH,
            onClick = { onSelect(Period.THIS_MONTH) },
            label = { Text(stringResource(R.string.this_month)) }
        )
        FilterChip(
            selected = selected == Period.ALL_TIME,
            onClick = { onSelect(Period.ALL_TIME) },
            label = { Text(stringResource(R.string.all_time)) }
        )
    }
}

@Composable
private fun AnalyticsContent(state: AnalyticsUiState.Success) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item { SummaryGrid(state.summary, state.currency) }

        // Дөңгелек диаграмма + легенда
        item {
            SectionCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.structure_of_expenses),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    DonutChart(
                        stats = state.stats,
                        centerTitle = stringResource(R.string.total),
                        centerValue = state.summary.expense.formatMoney(state.currency)
                    )
                    if (state.stats.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(stringResource(R.string.no_expenses), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Кеңестер
        if (state.insights.isNotEmpty()) {
            item {
                Text(
                    stringResource(R.string.tips_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 2.dp)
                )
            }
            items(state.insights) { insight -> InsightCard(insight, state.currency) }
        }

        // Санаттар тізімі (өткен аймен салыстыру)
        if (state.stats.isNotEmpty()) {
            item {
                SectionCard {
                    Column {
                        Text(stringResource(R.string.expenses_by_category), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        state.stats.forEachIndexed { index, stat ->
                            if (index > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
                            CategoryRow(stat, state.currency, state.previousByCategory[stat.category])
                        }
                    }
                }
            }
        }

        // Соңғы 6 ай
        item {
            SectionCard {
                Column {
                    Text(stringResource(R.string.last_6_months), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    MonthlyBarChart(state.months)
                }
            }
        }
    }
}

/** 2×2 тор: кіріс, шығыс, қалдық, жинақ үлесі. */
@Composable
private fun SummaryGrid(summary: Summary, currency: String) {
    val colors = LocalMoneyColors.current
    val savings = if (summary.income > 0) (summary.balance / summary.income).coerceAtLeast(0.0) else 0.0
    Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
        Row {
            StatTile(stringResource(R.string.income), summary.income.formatMoney(currency), colors.income, Modifier.weight(1f))
            StatTile(stringResource(R.string.expense), summary.expense.formatMoney(currency), colors.expense, Modifier.weight(1f))
        }
        Row {
            StatTile(
                stringResource(R.string.net_result),
                summary.balance.formatMoney(currency),
                if (summary.balance >= 0) colors.income else colors.expense,
                Modifier.weight(1f)
            )
            StatTile(stringResource(R.string.savings_rate), savings.toPercent(), MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatTile(title: String, value: String, accent: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .padding(6.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(8.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CategoryRow(stat: CategoryStat, currency: String, previous: Double?) {
    val colors = LocalMoneyColors.current
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        CategoryIcon(stat.category)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
            Spacer(Modifier.height(4.dp))
            Row {
                Text(
                    "${stat.share.toPercent()} · " + stringResource(R.string.operations_count, stat.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                // Өткен аймен салыстыру: өссе қызыл, азайса жасыл
                if (previous != null && previous > 0) {
                    val change = (stat.total - previous) / previous
                    Text(
                        text = (if (change >= 0) "▲ " else "▼ ") + kotlin.math.abs(change).toPercent(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (change > 0) colors.expense else colors.income
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun AnalyticsPreview() {
    QarjyTheme {
        AnalyticsScreen(
            state = AnalyticsUiState.Success(
                stats = listOf(
                    CategoryStat(Category.HOUSING, 120_000.0, 1, 0.55),
                    CategoryStat(Category.FOOD, 60_000.0, 14, 0.28),
                    CategoryStat(Category.TRANSPORT, 20_000.0, 9, 0.09),
                    CategoryStat(Category.ENTERTAINMENT, 17_000.0, 3, 0.08)
                ),
                summary = Summary(395_000.0, 217_000.0, 0),
                months = listOf(
                    MonthStat(2026, 6, 380_000.0, 250_000.0),
                    MonthStat(2026, 7, 395_000.0, 310_000.0),
                    MonthStat(2026, 8, 350_000.0, 420_000.0),
                    MonthStat(2026, 9, 420_000.0, 280_000.0),
                    MonthStat(2026, 10, 430_000.0, 300_000.0),
                    MonthStat(2026, 11, 395_000.0, 217_000.0)
                ),
                insights = listOf(
                    Insight.TopCategory(Category.HOUSING, 0.55, 120_000.0),
                    Insight.CategoryGrowth(Category.FOOD, 0.3, 60_000.0),
                    Insight.Savings(0.45, 178_000.0)
                ),
                previousByCategory = mapOf(Category.FOOD to 46_000.0, Category.HOUSING to 120_000.0),
                currency = "KZT"
            ),
            period = Period.THIS_MONTH,
            onPeriodChange = {}
        )
    }
}
