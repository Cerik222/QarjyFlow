package kz.qarjyflow.fake

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType

object TestData {
    /** Есептеу оңай болуы үшін дөңгелек бағамдар: 1 USD = 500 KZT = 0.5 EUR. */
    val ratesMap = mapOf("USD" to 1.0, "KZT" to 500.0, "EUR" to 0.5)

    fun rates(updatedAt: Long = 1_000L) = ratesMap.map { (code, value) -> CurrencyRate(code, value, updatedAt) }

    fun tx(
        id: Long,
        amount: Double,
        currency: String = "KZT",
        type: TransactionType = TransactionType.EXPENSE,
        category: Category = Category.FOOD,
        date: Long = 10_000L
    ) = Transaction(id, amount, currency, type, category, "", date)
}
