package kz.qarjyflow.util

import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Экспоненциалды backoff-пен қайталау (10-дәріс).
 * Тек желі қатесінде (IOException) қайталаймыз: 500 мс, 1000 мс, 2000 мс ...
 * CancellationException ешқашан ұсталмайды — ол корутинді дұрыс тоқтату үшін керек.
 */
suspend fun <T> retryWithBackoff(
    times: Int = 3,
    initialDelayMillis: Long = 500,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelayMillis
    repeat(times - 1) {
        try {
            return block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            // желі қатесі: сәл күтіп, қайта көреміз
        }
        delay(currentDelay)
        currentDelay = (currentDelay * factor).toLong()
    }
    return block() // соңғы әрекет: қате болса, жоғары жіберіледі
}
