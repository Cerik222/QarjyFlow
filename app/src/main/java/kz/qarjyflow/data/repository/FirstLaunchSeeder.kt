package kz.qarjyflow.data.repository

import kz.qarjyflow.domain.DemoData

/**
 * Алғашқы іске қосу: бос дерекқорға мысал операциялар мен шамамен алынған бағамдарды қосады.
 * Белгі SharedPreferences-те сақталады, сондықтан пайдаланушы демоны өшірсе, ол қайта пайда болмайды.
 */
class FirstLaunchSeeder(
    private val transactionRepository: TransactionRepository,
    private val ratesRepository: RatesRepository,
    private val settingsRepository: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun seedIfNeeded() {
        ratesRepository.ensureFallbackRates(DemoData.fallbackRatesPerUsd)
        if (settingsRepository.isDemoSeeded()) return
        transactionRepository.addAll(DemoData.generate(clock()))
        settingsRepository.markDemoSeeded()
    }
}
