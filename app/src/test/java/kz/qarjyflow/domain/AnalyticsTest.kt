package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.fake.TestData.tx
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalyticsTest {

    private val rates = TestData.ratesMap

    @Test
    fun `summary converts every transaction to target currency`() {
        val list = listOf(
            tx(1, 100_000.0, type = TransactionType.INCOME, category = Category.SALARY),
            tx(2, 10.0, currency = "USD"),          // 5 000 KZT
            tx(3, 2_000.0)
        )
        val summary = Analytics.summary(list, "KZT", rates)
        assertEquals(100_000.0, summary.income, 0.001)
        assertEquals(7_000.0, summary.expense, 0.001)
        assertEquals(93_000.0, summary.balance, 0.001)
        assertEquals(0, summary.skippedCount)
    }

    @Test
    fun `summary skips transactions without rate`() {
        val list = listOf(tx(1, 100.0), tx(2, 5.0, currency = "GBP"))
        val summary = Analytics.summary(list, "KZT", rates)
        assertEquals(100.0, summary.expense, 0.001)
        assertEquals(1, summary.skippedCount)
    }

    @Test
    fun `expensesByCategory groups, counts and sorts by total`() {
        val list = listOf(
            tx(1, 1_000.0, category = Category.FOOD),
            tx(2, 3_000.0, category = Category.FOOD),
            tx(3, 6_000.0, category = Category.TRANSPORT),
            tx(4, 50_000.0, type = TransactionType.INCOME, category = Category.SALARY) // кіріс есепке кірмейді
        )
        val stats = Analytics.expensesByCategory(list, "KZT", rates)

        assertEquals(listOf(Category.TRANSPORT, Category.FOOD), stats.map { it.category })
        assertEquals(6_000.0, stats[0].total, 0.001)
        assertEquals(1, stats[0].count)
        assertEquals(4_000.0, stats[1].total, 0.001)
        assertEquals(2, stats[1].count)
        assertEquals(0.6, stats[0].share, 0.001)
        assertEquals(1.0, stats.sumOf { it.share }, 0.001)
    }

    @Test
    fun `expensesByCategory of empty list is empty`() {
        assertEquals(emptyList<CategoryStat>(), Analytics.expensesByCategory(emptyList(), "KZT", rates))
    }
}
