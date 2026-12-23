package kz.qarjyflow.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class ExtensionsTest {

    @Test
    fun `roundTo2 rounds half up`() {
        assertEquals(10.46, 10.456.roundTo2(), 0.0)
        assertEquals(3.0, 2.999.roundTo2(), 0.0)
    }

    @Test
    fun `formatMoney separates thousands with space`() {
        assertEquals("12 500,50 KZT", 12500.5.formatMoney("KZT"))
    }

    @Test
    fun `toPercent converts share to percent text`() {
        assertEquals("26%", 0.256.toPercent())
    }

    @Test
    fun `toAmountOrNull accepts comma and dot`() {
        assertEquals(12.5, "12,5".toAmountOrNull()!!, 0.0)
        assertEquals(1000.0, " 1 000 ".toAmountOrNull()!!, 0.0)
    }

    @Test
    fun `toAmountOrNull rejects zero negative and text`() {
        assertNull("0".toAmountOrNull())
        assertNull("-5".toAmountOrNull())
        assertNull("abc".toAmountOrNull())
        assertNull("".toAmountOrNull())
    }

    @Test
    fun `isCurrencyCode checks three uppercase letters`() {
        assertTrue("KZT".isCurrencyCode())
        assertFalse("kzt".isCurrencyCode())
        assertFalse("KZ".isCurrencyCode())
        assertFalse("K1T".isCurrencyCode())
    }

    @Test
    fun `isOlderThan compares with now`() {
        assertTrue(0L.isOlderThan(maxAgeMillis = 10, now = 100))
        assertFalse(95L.isOlderThan(maxAgeMillis = 10, now = 100))
    }

    @Test
    fun `toPickerUtcMillis keeps local date at night`() {
        // 23.12.2026 02:00 (UTC+5) — UTC бойынша әлі 22.12.2026 21:00
        val night = 1_797_973_200_000L
        // 23.12.2026 00:00 UTC
        assertEquals(1_797_984_000_000L, night.toPickerUtcMillis(TimeZone.getTimeZone("GMT+05:00")))
    }

    @Test
    fun `toPickerUtcMillis in UTC zone returns start of the same day`() {
        val utc = TimeZone.getTimeZone("UTC")
        // 22.12.2026 21:00 UTC -> 22.12.2026 00:00 UTC
        assertEquals(1_797_897_600_000L, 1_797_973_200_000L.toPickerUtcMillis(utc))
        // Күннің басы өзгермейді
        assertEquals(1_797_984_000_000L, 1_797_984_000_000L.toPickerUtcMillis(utc))
    }

    @Test
    fun `formatCompact shortens big numbers`() {
        assertEquals("950", 950.0.formatCompact())
        assertEquals("12.5k", 12_500.0.formatCompact())
        assertEquals("350k", 350_000.0.formatCompact())
        assertEquals("1.3M", 1_250_000.0.formatCompact())
    }
}
