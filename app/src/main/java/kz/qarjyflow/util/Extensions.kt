package kz.qarjyflow.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToLong

/** Екі таңбаға дейін дөңгелектеу: 10.456 -> 10.46 */
fun Double.roundTo2(): Double = (this * 100).roundToLong() / 100.0

/** Ақшаны көрсету: 12500.5 -> "12 500,50 KZT" */
fun Double.formatMoney(currency: String): String {
    val text = String.format(Locale.FRANCE, "%,.2f", this) // FRANCE: мыңдарды бос орынмен бөледі
        .replace('\u202F', ' ')
        .replace('\u00A0', ' ')
    return "$text $currency"
}

/** Пайыз: 0.256 -> "26%" */
fun Double.toPercent(): String = "${(this * 100).roundToLong()}%"

/**
 * Пайдаланушы енгізген мәтінді сомаға айналдыру.
 * Үтір мен нүкте екеуі де жарайды. Дұрыс емес не 0-ден кіші/тең болса null.
 */
fun String.toAmountOrNull(): Double? {
    val value = trim().replace(" ", "").replace(',', '.').toDoubleOrNull() ?: return null
    return if (value > 0 && value.isFinite()) value else null
}

/** Валюта коды дұрыс па: үш латын бас әрпі. */
fun String.isCurrencyCode(): Boolean = length == 3 && all { it in 'A'..'Z' }

/** Миллисекундты күнге айналдыру: "17.12.2026" */
fun Long.toDateText(): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(this))

/** Миллисекундты уақытқа айналдыру: "17.12.2026 14:05" */
fun Long.toDateTimeText(): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(this))

/** Ағымдағы айдың бірінші күнінің басы (аналитикада "осы ай" сүзгісі үшін). */
fun Long.startOfMonth(): Long = Calendar.getInstance().apply {
    timeInMillis = this@startOfMonth
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/**
 * DatePicker күнді UTC бойынша 00:00 деп түсінеді. Сондықтан [zone] белдеуіндегі
 * күнтізбелік күнді алып, сол күннің UTC бойынша басын қайтарамыз.
 */
fun Long.toPickerUtcMillis(zone: TimeZone = TimeZone.getDefault()): Long {
    val local = Calendar.getInstance(zone).apply { timeInMillis = this@toPickerUtcMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/** Бағам ескі ме: соңғы жаңартудан бері [maxAgeMillis]-тен көп уақыт өтсе true. */
fun Long.isOlderThan(maxAgeMillis: Long, now: Long = System.currentTimeMillis()): Boolean =
    now - this > maxAgeMillis

/** Графикке арналған қысқа жазу: 950 -> "950", 12 500 -> "12.5k", 1 250 000 -> "1.3M" */
fun Double.formatCompact(): String = when {
    this >= 1_000_000 -> trimZero(this / 1_000_000) + "M"
    this >= 1_000 -> trimZero(this / 1_000) + "k"
    else -> roundToLong().toString()
}

private fun trimZero(value: Double): String {
    val rounded = (value * 10).roundToLong() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
}
