package kz.qarjyflow.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.Category

// Доменді модельдер Android-қа тәуелді емес, сондықтан мәтін мен иконканы UI қабатында қосамыз.

@StringRes
fun Category.labelRes(): Int = when (this) {
    Category.FOOD -> R.string.cat_food
    Category.TRANSPORT -> R.string.cat_transport
    Category.HOUSING -> R.string.cat_housing
    Category.HEALTH -> R.string.cat_health
    Category.EDUCATION -> R.string.cat_education
    Category.ENTERTAINMENT -> R.string.cat_entertainment
    Category.SHOPPING -> R.string.cat_shopping
    Category.OTHER_EXPENSE -> R.string.cat_other_expense
    Category.SALARY -> R.string.cat_salary
    Category.SCHOLARSHIP -> R.string.cat_scholarship
    Category.GIFT -> R.string.cat_gift
    Category.OTHER_INCOME -> R.string.cat_other_income
}

fun Category.icon(): ImageVector = when (this) {
    Category.FOOD -> Icons.Default.Fastfood
    Category.TRANSPORT -> Icons.Default.DirectionsBus
    Category.HOUSING -> Icons.Default.Home
    Category.HEALTH -> Icons.Default.LocalHospital
    Category.EDUCATION -> Icons.Default.School
    Category.ENTERTAINMENT -> Icons.Default.SportsEsports
    Category.SHOPPING -> Icons.Default.ShoppingCart
    Category.OTHER_EXPENSE -> Icons.Default.MoreHoriz
    Category.SALARY -> Icons.Default.Work
    Category.SCHOLARSHIP -> Icons.Default.EmojiEvents
    Category.GIFT -> Icons.Default.CardGiftcard
    Category.OTHER_INCOME -> Icons.Default.Savings
}

@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NO_INTERNET -> R.string.error_no_internet
    AppError.TIMEOUT -> R.string.error_timeout
    AppError.SERVER -> R.string.error_server
    AppError.EMPTY_RESPONSE -> R.string.error_empty
    AppError.UNKNOWN -> R.string.error_unknown
}

@Composable
fun Category.label(): String = stringResource(labelRes())

/** Әр санаттың өз түсі: диаграммада және иконкада бірдей болады. */
fun Category.color(): Color = when (this) {
    Category.FOOD -> Color(0xFFF2994A)
    Category.TRANSPORT -> Color(0xFF2D9CDB)
    Category.HOUSING -> Color(0xFF6C5CE7)
    Category.HEALTH -> Color(0xFFEB5757)
    Category.EDUCATION -> Color(0xFF00A3A3)
    Category.ENTERTAINMENT -> Color(0xFFE056A0)
    Category.SHOPPING -> Color(0xFFF2C94C)
    Category.OTHER_EXPENSE -> Color(0xFF8D99AE)
    Category.SALARY -> Color(0xFF27AE60)
    Category.SCHOLARSHIP -> Color(0xFF219653)
    Category.GIFT -> Color(0xFFBB6BD9)
    Category.OTHER_INCOME -> Color(0xFF56CCF2)
}

/** Валюта атауы қазақша (белгісіз болса — тек код). */
fun currencyName(code: String): String = when (code) {
    "KZT" -> "Қазақстан теңгесі"
    "USD" -> "АҚШ доллары"
    "EUR" -> "Еуро"
    "RUB" -> "Ресей рублі"
    "CNY" -> "Қытай юані"
    "GBP" -> "Фунт стерлинг"
    "TRY" -> "Түрік лирасы"
    "KGS" -> "Қырғыз сомы"
    "UZS" -> "Өзбек сумы"
    "AED" -> "БАӘ дирхамы"
    "JPY" -> "Жапон иенасы"
    "CHF" -> "Швейцар франкі"
    "KRW" -> "Корей воны"
    else -> code
}

/** Валюта белгісі: тізімде дөңгелек ішінде көрсетіледі. */
fun currencySymbol(code: String): String = when (code) {
    "KZT" -> "₸"
    "USD" -> "$"
    "EUR" -> "€"
    "RUB" -> "₽"
    "CNY", "JPY" -> "¥"
    "GBP" -> "£"
    "TRY" -> "₺"
    "KRW" -> "₩"
    else -> code.take(2)
}

@Composable
fun monthShort(month: Int): String = stringArrayResource(R.array.months_short)[month]

@Composable
fun monthFull(month: Int): String = stringArrayResource(R.array.months_full)[month]
