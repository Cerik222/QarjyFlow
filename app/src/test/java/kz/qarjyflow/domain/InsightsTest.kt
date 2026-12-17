package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.fake.TestData
import kz.qarjyflow.fake.TestData.tx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class InsightsTest {

    private fun date(month: Int, day: Int): Long =
        Calendar.getInstance().apply { clear(); set(2026, month, day, 12, 0) }.timeInMillis

    private val now = date(Calendar.APRIL, 10) // сәуірде 30 күн

    private val list = listOf(
        // наурыз
        tx(1, 10_000.0, category = Category.FOOD, date = date(Calendar.MARCH, 5)),
        // сәуір
        tx(2, 100_000.0, type = TransactionType.INCOME, category = Category.SALARY, date = date(Calendar.APRIL, 1)),
        tx(3, 15_000.0, category = Category.FOOD, date = date(Calendar.APRIL, 3)),
        tx(4, 5_000.0, category = Category.TRANSPORT, date = date(Calendar.APRIL, 4))
    )

    private val insights = Insights.build(list, "KZT", TestData.ratesMap, now)

    @Test
    fun `top category is the biggest expense of this month`() {
        val top = insights.filterIsInstance<Insight.TopCategory>().single()
        assertEquals(Category.FOOD, top.category)
        assertEquals(0.75, top.share, 0.001)
    }

    @Test
    fun `growth compared with previous month`() {
        val growth = insights.filterIsInstance<Insight.CategoryGrowth>().single()
        assertEquals(Category.FOOD, growth.category)
        assertEquals(0.5, growth.change, 0.001)
    }

    @Test
    fun `savings rate and forecast`() {
        val savings = insights.filterIsInstance<Insight.Savings>().single()
        assertEquals(0.8, savings.rate, 0.001)
        val forecast = insights.filterIsInstance<Insight.Forecast>().single()
        assertEquals(2_000.0, forecast.perDay, 0.001)    // 20 000 / 10 күн
        assertEquals(60_000.0, forecast.monthTotal, 0.001) // * 30 күн
    }

    @Test
    fun `overspending when expense exceeds income`() {
        val extra = list + tx(5, 200_000.0, category = Category.SHOPPING, date = date(Calendar.APRIL, 8))
        val result = Insights.build(extra, "KZT", TestData.ratesMap, now)
        assertEquals(120_000.0, result.filterIsInstance<Insight.Overspending>().single().overBy, 0.001)
        assertTrue(result.none { it is Insight.Savings })
    }

    @Test
    fun `no transactions this month gives no insights`() {
        assertTrue(Insights.build(list, "KZT", TestData.ratesMap, date(Calendar.JUNE, 1)).isEmpty())
    }
}
