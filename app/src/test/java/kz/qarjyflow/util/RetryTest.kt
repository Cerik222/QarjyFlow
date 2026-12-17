package kz.qarjyflow.util

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class RetryTest {

    @Test
    fun `retries on IOException and then succeeds`() = runTest {
        var calls = 0
        val result = retryWithBackoff(times = 3) {
            calls++
            if (calls < 3) throw IOException("no network")
            "ok"
        }
        assertEquals("ok", result)
        assertEquals(3, calls)
    }

    @Test(expected = IOException::class)
    fun `throws after last attempt`() = runTest {
        retryWithBackoff(times = 2) { throw IOException("still no network") }
    }

    @Test(expected = IllegalStateException::class)
    fun `does not retry other exceptions`() = runTest {
        var calls = 0
        try {
            retryWithBackoff(times = 3) {
                calls++
                throw IllegalStateException()
            }
        } finally {
            assertEquals(1, calls)
        }
    }
}
