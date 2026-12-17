package kz.qarjyflow.domain

/**
 * Валюта айырбастау. [ratesPerUsd] — "валюта коды -> 1 USD қанша тұрады" картасы.
 * Мысал: 1 USD = 500 KZT, 1 USD = 0.9 EUR болса,
 * 100 EUR = 100 / 0.9 USD = 111.1 USD = 55 555 KZT.
 */
object CurrencyConverter {

    /** Бағам табылмаса null қайтарады (мысалы, интернетсіз алғашқы іске қосу). */
    fun convert(amount: Double, from: String, to: String, ratesPerUsd: Map<String, Double>): Double? {
        if (from == to) return amount
        val fromRate = ratesPerUsd[from] ?: return null
        val toRate = ratesPerUsd[to] ?: return null
        if (fromRate <= 0.0) return null
        return amount / fromRate * toRate
    }
}
