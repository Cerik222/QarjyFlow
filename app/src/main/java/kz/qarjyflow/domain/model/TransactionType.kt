package kz.qarjyflow.domain.model

/** Операция түрі: кіріс не шығыс. */
enum class TransactionType(val sign: Int) {
    INCOME(+1),
    EXPENSE(-1)
}
