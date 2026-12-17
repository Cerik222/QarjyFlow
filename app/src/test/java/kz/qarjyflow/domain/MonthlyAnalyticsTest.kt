package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.fake.TestData.tx
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class MonthlyAnalyticsTest {

    private fun date(year: Int, month: Int, day: Int): Long =
        Calendar.getInstance().apply { clear(); set(year, month, day, 12, 0) }.timeInMillis

    private val now = date(2026, Calendar.MARCH, 15)

    @Test
    fun `returns requested months oldest first, including empty ones`() {
        val result = MonthlyAnalytics.lastMonths(emptyList(), "KZT", TestData.ratesMap, months = 3, now = now)
        assertEquals(listOf(Calendar.JANUARY, Calendar.FEBRUARY, Calendar.MARCH), result.map { it.month })
        assertEquals(0.0, result.sumOf { it.income + it.expense }, 0.0)
    }

    @Test
    fun `sums income and expense per month and crosses year boundary`() {
        val list = listOf(
            tx(1, 1_000.0, type = TransactionType.INCOME, date = date(2025, Calendar.DECEMBER, 5)),
            tx(2, 300.0, date = date(2026, Calendar.JANUARY, 2)),
            tx(3, 2.0, currency = "USD", date = date(2026, Calendar.MARCH, 1)) // 1 000 KZT
        )
        val result = MonthlyAnalytics.lastMonths(list, "KZT", TestData.ratesMap, months = 4, now = now)

        assertEquals(2025, result[0].year)
        assertEquals(1_000.0, result[0].income, 0.001)
        assertEquals(300.0, result[1].expense, 0.001)
        assertEquals(1_000.0, result[3].expense, 0.001)
        assertEquals(-1_000.0, result[3].balance, 0.001)
    }
}
