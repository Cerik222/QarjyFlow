package kz.qarjyflow.domain.model

/**
 * Бір валютаның бағамы: 1 USD = [perUsd] бірлік [code].
 * Барлық бағам USD-ге қатысты сақталады, сондықтан кез келген екі валютаны
 * бір-біріне USD арқылы айырбастай аламыз.
 */
data class CurrencyRate(
    val code: String,
    val perUsd: Double,
    val updatedAtMillis: Long
)
