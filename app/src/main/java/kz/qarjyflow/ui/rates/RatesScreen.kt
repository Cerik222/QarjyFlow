package kz.qarjyflow.ui.rates

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.DropdownField
import kz.qarjyflow.ui.components.ErrorView
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.contentWidth
import kz.qarjyflow.ui.components.currencyName
import kz.qarjyflow.ui.components.currencySymbol
import kz.qarjyflow.ui.components.messageRes
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kz.qarjyflow.util.toDateTimeText

@Composable
fun RatesRoute(viewModel: RatesViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val converter by viewModel.converter.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Кэш бар кезде жаңарту сәтсіз болса — экранды бұзбай, Snackbar көрсетеміз
    LaunchedEffect(viewModel) {
        viewModel.errors.collect { error ->
            snackbarHostState.showSnackbar(context.getString(error.messageRes()))
        }
    }

    RatesScreen(
        state = state,
        converter = converter,
        query = query,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onQueryChange = viewModel::onQueryChange,
        onAmountChange = viewModel::onConverterAmountChange,
        onFromChange = viewModel::onConverterFromChange,
        onToChange = viewModel::onConverterToChange,
        onSwap = viewModel::swapConverter
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen(
    state: RatesUiState,
    converter: ConverterState,
    query: String,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.rates_title)) },
                actions = {
                    IconButton(onClick = onRefresh, enabled = state !is RatesUiState.Loading) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (state) {
                RatesUiState.Loading -> LoadingView()
                is RatesUiState.Error -> ErrorView(state.error, onRetry = onRefresh)
                is RatesUiState.Success -> RatesContent(state, converter, query, onQueryChange, onAmountChange, onFromChange, onToChange, onSwap)
            }
        }
    }
}

@Composable
private fun RatesContent(
    state: RatesUiState.Success,
    converter: ConverterState,
    query: String,
    onQueryChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit
) {
    Column(Modifier.contentWidth()) {
        // Кэш көрініп тұрғанда фонда жаңартылып жатыр — жіңішке индикатор
        if (state.isRefreshing) LinearProgressIndicator(Modifier.fillMaxWidth())

        LazyColumn(Modifier.fillMaxSize()) {
            item { ConverterCard(converter, onAmountChange, onFromChange, onToChange, onSwap) }
            item {
                Text(
                    text = if (state.updatedAtMillis == 0L) stringResource(R.string.offline_rates)
                    else stringResource(R.string.updated_at, state.updatedAtMillis.toDateTimeText()),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            if (state.isStale && state.updatedAtMillis != 0L) {
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            stringResource(R.string.stale_rates),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(R.string.search_currency)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
            if (state.rows.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_search_results),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                Text(
                    stringResource(R.string.rates_hint, state.mainCurrency),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                )
            }
            items(state.rows, key = { it.code }) { row ->
                ListItem(
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                currencySymbol(row.code),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    headlineContent = { Text(row.code, fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text(currencyName(row.code), maxLines = 1) },
                    trailingContent = {
                        Text(
                            row.valueInMain.formatMoney(state.mainCurrency),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                )
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
private fun ConverterCard(
    state: ConverterState,
    onAmountChange: (String) -> Unit,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
    onSwap: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.converter), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.amountText,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.amount)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                DropdownField(
                    label = stringResource(R.string.from),
                    selected = state.from,
                    options = Currencies.supported,
                    optionText = { "${currencySymbol(it)} $it" },
                    onSelect = onFromChange,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSwap) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = stringResource(R.string.swap))
                }
                DropdownField(
                    label = stringResource(R.string.to),
                    selected = state.to,
                    options = Currencies.supported,
                    optionText = { "${currencySymbol(it)} $it" },
                    onSelect = onToChange,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = state.result?.formatMoney(state.to) ?: stringResource(R.string.no_rate),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatesPreview() {
    QarjyTheme {
        RatesScreen(
            state = RatesUiState.Success(
                rows = listOf(RateRow("USD", 512.3), RateRow("EUR", 540.1), RateRow("RUB", 5.6)),
                mainCurrency = "KZT",
                updatedAtMillis = 1_765_000_000_000,
                isRefreshing = true,
                isStale = true
            ),
            converter = ConverterState(result = 51_230.0),
            query = "",
            snackbarHostState = SnackbarHostState(),
            onRefresh = {}, onQueryChange = {}, onAmountChange = {}, onFromChange = {}, onToChange = {}, onSwap = {}
        )
    }
}

@Preview(showBackground = true, name = "Интернетсіз, кэш бос")
@Composable
private fun RatesErrorPreview() {
    QarjyTheme {
        RatesScreen(
            RatesUiState.Error(AppError.NO_INTERNET), ConverterState(), "", SnackbarHostState(),
            {}, {}, {}, {}, {}, {}
        )
    }
}
