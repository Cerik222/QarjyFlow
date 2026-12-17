package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType

/** Санат бойынша бір жолдың нәтижесі: жалпы сома, операция саны және үлесі (0..1). */
data class CategoryStat(
    val category: Category,
    val total: Double,
    val count: Int,
    val share: Double
)

data class Summary(
    val income: Double,
    val expense: Double,
    val skippedCount: Int // бағамы жоқ болғандықтан есептелмеген операциялар
) {
    val balance: Double get() = income - expense
}

object Analytics {

    /**
     * Кіріс, шығыс және баланс. Әр соманы [targetCurrency]-ге айырбастаймыз.
     * Бағамы жоқ операцияларды санап, экранда ескерту көрсетеміз.
     */
    fun summary(
        transactions: List<Transaction>,
        targetCurrency: String,
        ratesPerUsd: Map<String, Double>
    ): Summary {
        var income = 0.0
        var expense = 0.0
        var skipped = 0
        for (t in transactions) {
            val value = CurrencyConverter.convert(t.amount, t.currency, targetCurrency, ratesPerUsd)
            if (value == null) {
                skipped++
                continue
            }
            when (t.type) {
                TransactionType.INCOME -> income += value
                TransactionType.EXPENSE -> expense += value
            }
        }
        return Summary(income, expense, skipped)
    }

    /**
     * Шығыстарды санат бойынша топтау. 4-дәрістегі groupingBy қолданылады:
     * eachCount() — санын, fold — сомасын береді.
     */
    fun expensesByCategory(
        transactions: List<Transaction>,
        targetCurrency: String,
        ratesPerUsd: Map<String, Double>
    ): List<CategoryStat> {
        val expenses = transactions.filter { it.type == TransactionType.EXPENSE }

        val counts: Map<Category, Int> = expenses
            .groupingBy { it.category }
            .eachCount()

        val totals: Map<Category, Double> = expenses
            .groupingBy { it.category }
            .fold(0.0) { sum, t ->
                sum + (CurrencyConverter.convert(t.amount, t.currency, targetCurrency, ratesPerUsd) ?: 0.0)
            }

        val grandTotal = totals.values.sum()

        return totals
            .map { (category, total) ->
                CategoryStat(
                    category = category,
                    total = total,
                    count = counts[category] ?: 0,
                    share = if (grandTotal > 0) total / grandTotal else 0.0
                )
            }
            .sortedByDescending { it.total }
    }
}

/** Бір айдың қорытындысы. [month] — 0..11 (Calendar.MONTH сияқты). */
data class MonthStat(
    val year: Int,
    val month: Int,
    val income: Double,
    val expense: Double
) {
    val balance: Double get() = income - expense
}

object MonthlyAnalytics {

    /**
     * Соңғы [months] айдың кірісі мен шығысы, ескісінен жаңасына қарай.
     * Операциясы жоқ ай да тізімде болады (0 мәнімен), график тегіс шығуы үшін.
     */
    fun lastMonths(
        transactions: List<Transaction>,
        targetCurrency: String,
        ratesPerUsd: Map<String, Double>,
        months: Int = 6,
        now: Long = System.currentTimeMillis()
    ): List<MonthStat> {
        val calendar = java.util.Calendar.getInstance()

        // Әр операцияны "жыл*12 + ай" кілті бойынша топтаймыз
        fun keyOf(millis: Long): Int {
            calendar.timeInMillis = millis
            return calendar.get(java.util.Calendar.YEAR) * 12 + calendar.get(java.util.Calendar.MONTH)
        }

        val byMonth: Map<Int, List<Transaction>> = transactions.groupBy { keyOf(it.dateMillis) }
        val currentKey = keyOf(now)

        return (months - 1 downTo 0).map { back ->
            val key = currentKey - back
            val summary = Analytics.summary(byMonth[key].orEmpty(), targetCurrency, ratesPerUsd)
            MonthStat(year = key / 12, month = key % 12, income = summary.income, expense = summary.expense)
        }
    }
}
