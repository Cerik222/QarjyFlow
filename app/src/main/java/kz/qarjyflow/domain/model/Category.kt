package kz.qarjyflow.domain.model

/**
 * Санаттар. Әр санат кіріске не шығысқа жатады.
 * Атауы экранда strings.xml арқылы көрсетіледі (ui/components/CategoryLabels.kt).
 */
enum class Category(val type: TransactionType) {
    FOOD(TransactionType.EXPENSE),
    TRANSPORT(TransactionType.EXPENSE),
    HOUSING(TransactionType.EXPENSE),
    HEALTH(TransactionType.EXPENSE),
    EDUCATION(TransactionType.EXPENSE),
    ENTERTAINMENT(TransactionType.EXPENSE),
    SHOPPING(TransactionType.EXPENSE),
    OTHER_EXPENSE(TransactionType.EXPENSE),

    SALARY(TransactionType.INCOME),
    SCHOLARSHIP(TransactionType.INCOME),
    GIFT(TransactionType.INCOME),
    OTHER_INCOME(TransactionType.INCOME);

    companion object {
        fun forType(type: TransactionType): List<Category> = entries.filter { it.type == type }
    }
}
