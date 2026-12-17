package kz.qarjyflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Amber600,
    background = Color(0xFFF7F9F8),
    surface = Color(0xFFF7F9F8)
)

private val DarkColors = darkColorScheme(
    primary = Teal200,
    onPrimary = Color(0xFF00382F),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealContainer,
    secondary = Color(0xFFF5C26B),
    background = Color(0xFF101413),
    surface = Color(0xFF101413)
)

/** Кіріс/шығыс түстері Material палитрасында жоқ, сондықтан өз CompositionLocal-ымыз. */
@Immutable
data class MoneyColors(val income: Color, val expense: Color)

val LocalMoneyColors = staticCompositionLocalOf { MoneyColors(IncomeGreen, ExpenseRed) }

@Composable
fun QarjyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val moneyColors = if (darkTheme) MoneyColors(IncomeGreenDark, ExpenseRedDark)
    else MoneyColors(IncomeGreen, ExpenseRed)

    CompositionLocalProvider(LocalMoneyColors provides moneyColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            content = content
        )
    }
}
