package kz.qarjyflow.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kz.qarjyflow.R
import kz.qarjyflow.domain.CategoryStat
import kz.qarjyflow.domain.MonthStat
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatCompact

/** Санат иконкасы: санат түсіндегі жұмсақ дөңгелек ішінде. */
@Composable
fun CategoryIcon(category: Category, size: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(category.color().copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(category.icon(), contentDescription = null, tint = category.color(), modifier = Modifier.size(size * 0.55f))
    }
}

/** Ақ (не қараңғы) фондағы дөңгелектенген блок — экрандағы әр бөлім осының ішінде. */
@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}

/**
 * Дөңгелек диаграмма (donut). Әр санат — өз түсіндегі доға, ортасында жалпы сома.
 * Canvas-та drawArc арқылы салынады, ашылғанда 0-ден 360°-қа дейін анимацияланады.
 */
@Composable
fun DonutChart(
    stats: List<CategoryStat>,
    centerTitle: String,
    centerValue: String,
    modifier: Modifier = Modifier,
    diameter: Dp = 180.dp,
    thickness: Dp = 26.dp
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(stats) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 700))
    }
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = thickness.toPx()
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(strokePx / 2, strokePx / 2)

            if (stats.isEmpty()) {
                drawArc(emptyColor, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(strokePx))
                return@Canvas
            }
            var start = -90f // жоғарыдан бастаймыз
            stats.forEach { stat ->
                val sweep = (stat.share * 360f).toFloat() * progress.value
                // Доғалар арасында кішкене саңылау — оқуға жеңіл
                val gap = if (stats.size > 1) 1.5f else 0f
                drawArc(
                    color = stat.category.color(),
                    startAngle = start + gap / 2,
                    sweepAngle = (sweep - gap).coerceAtLeast(0.5f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(thickness + 8.dp)) {
            Text(centerTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                centerValue,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Айлық бағаналы график: әр айда екі бағана — кіріс (жасыл) және шығыс (қызыл).
 * Бағананың биіктігі = сома / ең үлкен сома. Canvas-сыз, қарапайым Box-тармен салынған.
 */
@Composable
fun MonthlyBarChart(months: List<MonthStat>, modifier: Modifier = Modifier, chartHeight: Dp = 150.dp) {
    val colors = LocalMoneyColors.current
    val max = months.maxOfOrNull { maxOf(it.income, it.expense) }?.takeIf { it > 0 } ?: 1.0

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            months.forEach { month ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    // Сома қысқа түрде: 350k, 1.2M
                    Text(
                        text = month.expense.formatCompact(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.height(chartHeight - 24.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Bar(fraction = (month.income / max).toFloat(), color = colors.income)
                        Bar(fraction = (month.expense / max).toFloat(), color = colors.expense)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            months.forEach { month ->
                Text(
                    monthShort(month.month),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendDot(colors.income, stringResource(R.string.income))
            LegendDot(colors.expense, stringResource(R.string.expense))
        }
    }
}

@Composable
private fun Bar(fraction: Float, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .width(10.dp)
            .fillMaxHeight(fraction.coerceIn(0.02f, 1f))
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            .background(color)
    )
}

@Composable
fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun ChartsPreview() {
    QarjyTheme {
        Column(Modifier.padding(16.dp)) {
            DonutChart(
                stats = listOf(
                    CategoryStat(Category.HOUSING, 120_000.0, 1, 0.5),
                    CategoryStat(Category.FOOD, 72_000.0, 12, 0.3),
                    CategoryStat(Category.TRANSPORT, 48_000.0, 9, 0.2)
                ),
                centerTitle = "Барлығы",
                centerValue = "240 000 ₸"
            )
            Spacer(Modifier.height(16.dp))
            MonthlyBarChart(
                months = listOf(
                    MonthStat(2026, 6, 380_000.0, 250_000.0),
                    MonthStat(2026, 7, 395_000.0, 310_000.0),
                    MonthStat(2026, 8, 350_000.0, 420_000.0),
                    MonthStat(2026, 9, 420_000.0, 280_000.0),
                    MonthStat(2026, 10, 430_000.0, 300_000.0),
                    MonthStat(2026, 11, 200_000.0, 150_000.0)
                )
            )
        }
    }
}
