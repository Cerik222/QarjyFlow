package kz.qarjyflow.data

import kotlinx.coroutines.test.runTest
import kz.qarjyflow.data.repository.FirstLaunchSeeder
import kz.qarjyflow.fake.FakeRatesRepository
import kz.qarjyflow.fake.FakeSettingsRepository
import kz.qarjyflow.fake.FakeTransactionRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstLaunchSeederTest {

    private val transactions = FakeTransactionRepository()
    private val rates = FakeRatesRepository()
    private val settings = FakeSettingsRepository()
    private val seeder = FirstLaunchSeeder(transactions, rates, settings)

    @Test
    fun `first launch adds demo data and offline rates`() = runTest {
        seeder.seedIfNeeded()
        assertTrue(transactions.current.isNotEmpty())
        assertTrue(rates.rates.value.isNotEmpty())
        assertTrue(settings.demoSeeded)
    }

    @Test
    fun `demo is not added again after user cleared it`() = runTest {
        seeder.seedIfNeeded()
        transactions.clearAll()
        seeder.seedIfNeeded()
        assertEquals(0, transactions.current.size)
    }
}
