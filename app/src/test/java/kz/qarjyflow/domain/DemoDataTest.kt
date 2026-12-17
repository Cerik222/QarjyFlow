package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class DemoDataTest {

    private val now = Calendar.getInstance().apply { clear(); set(2026, Calendar.MARCH, 20, 18, 0) }.timeInMillis

    @Test
    fun `demo data has no future dates and both types`() {
        val list = DemoData.generate(now)
        assertTrue(list.isNotEmpty())
        assertTrue(list.all { it.dateMillis <= now })
        assertTrue(list.any { it.type == TransactionType.INCOME })
        assertTrue(list.any { it.type == TransactionType.EXPENSE })
        assertTrue(list.all { it.amount > 0 })
    }

    @Test
    fun `fallback rates cover every supported currency`() {
        assertTrue(Currencies.supported.all { it in DemoData.fallbackRatesPerUsd })
    }
}
