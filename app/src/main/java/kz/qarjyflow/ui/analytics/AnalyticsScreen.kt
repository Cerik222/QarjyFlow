package kz.qarjyflow.ui.analytics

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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.CategoryStat
import kz.qarjyflow.domain.Summary
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.EmptyView
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.icon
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
        topBar = { TopAppBar(title = { Text(stringResource(R.string.nav_analytics)) }) }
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
                    is AnalyticsUiState.Success -> StatsList(state)
                }
            }
        }
    }
}

@Composable
private fun PeriodChips(selected: Period, onSelect: (Period) -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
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
private fun StatsList(state: AnalyticsUiState.Success) {
    val colors = LocalMoneyColors.current
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(Modifier.padding(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.income), style = MaterialTheme.typography.labelMedium)
                        Text(state.summary.income.formatMoney(state.currency), color = colors.income, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.expense), style = MaterialTheme.typography.labelMedium)
                        Text(state.summary.expense.formatMoney(state.currency), color = colors.expense, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        item {
            Text(
                stringResource(R.string.expenses_by_category),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
        if (state.stats.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.no_expenses),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.stats, key = { it.category.name }) { stat -> CategoryRow(stat, state.currency) }
    }
}

@Composable
private fun CategoryRow(stat: CategoryStat, currency: String) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(stat.category.icon(), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stat.category.label(), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.operations_count, stat.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(stat.total.formatMoney(currency), style = MaterialTheme.typography.bodyMedium)
                Text(stat.share.toPercent(), style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(6.dp))
        // Санаттың үлесі: жолақтың ұзындығы = пайыз
        LinearProgressIndicator(
            progress = { stat.share.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsPreview() {
    QarjyTheme {
        AnalyticsScreen(
            state = AnalyticsUiState.Success(
                stats = listOf(
                    CategoryStat(Category.HOUSING, 120_000.0, 1, 0.6),
                    CategoryStat(Category.FOOD, 60_000.0, 14, 0.3),
                    CategoryStat(Category.TRANSPORT, 20_000.0, 9, 0.1)
                ),
                summary = Summary(350_000.0, 200_000.0, 0),
                currency = "KZT"
            ),
            period = Period.THIS_MONTH,
            onPeriodChange = {}
        )
    }
}
