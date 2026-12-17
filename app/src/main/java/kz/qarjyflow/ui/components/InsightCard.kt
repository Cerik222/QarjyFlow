package kz.qarjyflow.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kz.qarjyflow.R
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.Insights
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kz.qarjyflow.util.toPercent

/** Бір кеңестің мәтіні мен көрінісі. */
private data class InsightText(val icon: ImageVector, val tint: Color, val title: String, val text: String)

@Composable
private fun Insight.toText(currency: String): InsightText {
    val money = LocalMoneyColors.current
    return when (this) {
        is Insight.TopCategory -> InsightText(
            icon = category.icon(),
            tint = category.color(),
            title = stringResource(R.string.insight_top_title, category.label()),
            text = stringResource(R.string.insight_top_text, share.toPercent(), amount.formatMoney(currency))
        )
        is Insight.CategoryGrowth -> InsightText(
            icon = Icons.Default.TrendingUp,
            tint = money.expense,
            title = stringResource(R.string.insight_growth_title, category.label()),
            text = stringResource(R.string.insight_growth_text, change.toPercent(), amount.formatMoney(currency))
        )
        is Insight.Overspending -> InsightText(
            icon = Icons.Default.Warning,
            tint = money.expense,
            title = stringResource(R.string.insight_over_title),
            text = stringResource(R.string.insight_over_text, overBy.formatMoney(currency))
        )
        is Insight.Savings -> if (rate >= Insights.GOOD_SAVINGS_RATE) {
            InsightText(
                icon = Icons.Default.EmojiEvents,
                tint = money.income,
                title = stringResource(R.string.insight_savings_good_title),
                text = stringResource(R.string.insight_savings_good_text, rate.toPercent(), saved.formatMoney(currency))
            )
        } else {
            InsightText(
                icon = Icons.Default.Lightbulb,
                tint = MaterialTheme.colorScheme.tertiary,
                title = stringResource(R.string.insight_savings_low_title),
                text = stringResource(R.string.insight_savings_low_text, rate.toPercent())
            )
        }
        is Insight.Forecast -> InsightText(
            icon = Icons.Default.Insights,
            tint = MaterialTheme.colorScheme.tertiary,
            title = stringResource(R.string.insight_forecast_title),
            text = stringResource(R.string.insight_forecast_text, perDay.formatMoney(currency), monthTotal.formatMoney(currency))
        )
    }
}

/** Кеңес карточкасы: түсті иконка, тақырып және түсіндірме. */
@Composable
fun InsightCard(insight: Insight, currency: String, modifier: Modifier = Modifier) {
    val content = insight.toText(currency)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.large,
        color = content.tint.copy(alpha = 0.10f)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(content.icon, contentDescription = null, tint = content.tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(content.title, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.size(4.dp))
                Text(
                    content.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InsightCardPreview() {
    QarjyTheme {
        Column {
            InsightCard(Insight.CategoryGrowth(Category.FOOD, 0.34, 54_000.0), "KZT")
            InsightCard(Insight.Savings(0.31, 120_000.0), "KZT")
        }
    }
}
