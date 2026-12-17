package kz.qarjyflow.data

import kz.qarjyflow.data.mapper.toDomain
import kz.qarjyflow.data.mapper.toEntities
import kz.qarjyflow.data.mapper.toEntity
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.fake.TestData.tx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MappersTest {

    @Test
    fun `transaction survives entity round trip`() {
        val original = tx(7, 1234.5, currency = "EUR")
        assertEquals(original, original.toEntity().toDomain())
    }

    @Test
    fun `dto to entities drops invalid codes and non-positive rates`() {
        val dto = RatesResponseDto(
            result = "success",
            baseCode = "USD",
            lastUpdateUnix = 1_700_000_000,
            rates = mapOf("KZT" to 500.0, "bad" to 1.0, "EUR" to 0.0, "RUB" to 90.0)
        )
        val entities = dto.toEntities(nowMillis = 1L)
        assertEquals(setOf("KZT", "RUB"), entities.map { it.code }.toSet())
        assertTrue(entities.all { it.updatedAtMillis == 1_700_000_000_000 })
    }

    @Test
    fun `dto with null rates gives empty list and uses now`() {
        val dto = RatesResponseDto(result = "error", baseCode = null, lastUpdateUnix = null, rates = null)
        assertTrue(dto.toEntities(nowMillis = 5L).isEmpty())
    }
}
