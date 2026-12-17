package kz.qarjyflow.domain

import kz.qarjyflow.fake.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyConverterTest {

    private val rates = TestData.ratesMap

    @Test
    fun `same currency returns same amount even without rates`() {
        assertEquals(42.0, CurrencyConverter.convert(42.0, "KZT", "KZT", emptyMap())!!, 0.0)
    }

    @Test
    fun `converts through USD`() {
        // 10 EUR = 20 USD = 10 000 KZT
        assertEquals(10_000.0, CurrencyConverter.convert(10.0, "EUR", "KZT", rates)!!, 0.001)
        assertEquals(1.0, CurrencyConverter.convert(500.0, "KZT", "USD", rates)!!, 0.001)
    }

    @Test
    fun `unknown currency returns null`() {
        assertNull(CurrencyConverter.convert(1.0, "GBP", "KZT", rates))
        assertNull(CurrencyConverter.convert(1.0, "KZT", "GBP", rates))
    }
}
