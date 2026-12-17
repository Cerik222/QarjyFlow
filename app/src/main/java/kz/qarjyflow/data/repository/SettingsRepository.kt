package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.StateFlow

/** Пайдаланушы таңдаған негізгі валюта (баланс пен аналитика осы валютада көрсетіледі). */
interface SettingsRepository {
    val mainCurrency: StateFlow<String>
    fun setMainCurrency(code: String)

    /** Демо деректер бір рет қана қосылуы үшін белгі. */
    fun isDemoSeeded(): Boolean
    fun markDemoSeeded()
}
