package kz.qarjyflow.domain.model

/** Экран мен бизнес-логика қолданатын операция моделі (Room-ға тәуелді емес). */
data class Transaction(
    val id: Long = 0,
    val amount: Double,
    val currency: String,
    val type: TransactionType,
    val category: Category,
    val note: String = "",
    val dateMillis: Long
)
