package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import java.util.Calendar

/**
 * Статистикадан шығатын кеңестер (Kaspi, CoinKeeper сияқты қолданбалардағы «аналитика» идеясы).
 * Бұл жерде тек сандар есептеледі, ал мәтінді экран strings.xml арқылы құрады.
 */
sealed class Insight {
    /** Ең көп ақша кеткен санат және оның үлесі. */
    data class TopCategory(val category: Category, val share: Double, val amount: Double) : Insight()

    /** Санат шығысы өткен аймен салыстырғанда өсті (+0.25 = 25%). */
    data class CategoryGrowth(val category: Category, val change: Double, val amount: Double) : Insight()

    /** Осы айда шығыс кірістен асып кетті. */
    data class Overspending(val overBy: Double) : Insight()

    /** Табыстың қанша бөлігі жиналды (0.3 = 30%). */
    data class Savings(val rate: Double, val saved: Double) : Insight()

    /** Күніне орташа шығыс және ай соңына дейінгі болжам. */
    data class Forecast(val perDay: Double, val monthTotal: Double) : Insight()
}

object Insights {

    const val GOOD_SAVINGS_RATE = 0.2       // 50/30/20 ережесі: табыстың 20%-ы жинаққа
    private const val GROWTH_THRESHOLD = 0.2 // 20%-дан көп өссе ғана ескертеміз

    fun build(
        transactions: List<Transaction>,
        currency: String,
        ratesPerUsd: Map<String, Double>,
        now: Long = System.currentTimeMillis()
    ): List<Insight> {
        val calendar = Calendar.getInstance().apply { timeInMillis = now }
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        val thisMonthStart = monthStart(now, monthsBack = 0)
        val prevMonthStart = monthStart(now, monthsBack = 1)

        val thisMonth = transactions.filter { it.dateMillis in thisMonthStart..now }
        val prevMonth = transactions.filter { it.dateMillis in prevMonthStart until thisMonthStart }
        if (thisMonth.isEmpty()) return emptyList()

        val result = mutableListOf<Insight>()
        val summary = Analytics.summary(thisMonth, currency, ratesPerUsd)
        val stats = Analytics.expensesByCategory(thisMonth, currency, ratesPerUsd)

        // 1. Ең үлкен санат
        stats.firstOrNull()?.let { result += Insight.TopCategory(it.category, it.share, it.total) }

        // 2. Өткен аймен салыстыру: ең көп өскен санат
        val prevTotals = Analytics.expensesByCategory(prevMonth, currency, ratesPerUsd)
            .associate { it.category to it.total }
        stats
            .mapNotNull { stat ->
                val before = prevTotals[stat.category] ?: return@mapNotNull null
                if (before <= 0) return@mapNotNull null
                Insight.CategoryGrowth(stat.category, (stat.total - before) / before, stat.total)
            }
            .filter { it.change >= GROWTH_THRESHOLD }
            .maxByOrNull { it.change }
            ?.let { result += it }

        // 3. Кіріс пен шығыстың арақатынасы
        if (summary.expense > summary.income && summary.income > 0) {
            result += Insight.Overspending(summary.expense - summary.income)
        } else if (summary.income > 0) {
            result += Insight.Savings(rate = summary.balance / summary.income, saved = summary.balance)
        }

        // 4. Ай соңына дейінгі болжам
        if (summary.expense > 0) {
            val perDay = summary.expense / dayOfMonth
            result += Insight.Forecast(perDay = perDay, monthTotal = perDay * daysInMonth)
        }
        return result
    }

    /** Санат бойынша өткен айдағы шығыс (аналитика экранында салыстыру үшін). */
    fun previousMonthByCategory(
        transactions: List<Transaction>,
        currency: String,
        ratesPerUsd: Map<String, Double>,
        now: Long = System.currentTimeMillis()
    ): Map<Category, Double> {
        val from = monthStart(now, 1)
        val to = monthStart(now, 0)
        return Analytics.expensesByCategory(transactions.filter { it.dateMillis in from until to }, currency, ratesPerUsd)
            .associate { it.category to it.total }
    }

    private fun monthStart(now: Long, monthsBack: Int): Long = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, -monthsBack)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
