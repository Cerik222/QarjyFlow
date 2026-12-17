package kz.qarjyflow.domain.model

/** Қолданбада таңдауға болатын валюталар. */
object Currencies {
    const val DEFAULT = "KZT"

    val supported: List<String> = listOf(
        "KZT", "USD", "EUR", "RUB", "CNY", "GBP", "TRY", "KGS", "UZS", "AED"
    )
}
