package kz.qarjyflow.data.mapper

import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.local.entity.TransactionEntity
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.util.isCurrencyCode

// Dto (желі) -> Entity (Room) -> доменді модель (экран). Әр қабаттың өз моделі бар.

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    amount = amount,
    currency = currency,
    type = type,
    category = category,
    note = note,
    dateMillis = dateMillis
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    currency = currency,
    type = type,
    category = category,
    note = note,
    dateMillis = dateMillis
)

fun RateEntity.toDomain(): CurrencyRate = CurrencyRate(code, perUsd, updatedAtMillis)

/**
 * Сервер жауабын Room жолдарына айналдыру.
 * Дұрыс емес кодты не 0/теріс бағамды тастап кетеміз.
 */
fun RatesResponseDto.toEntities(nowMillis: Long): List<RateEntity> {
    val updatedAt = lastUpdateUnix?.times(1000) ?: nowMillis
    return rates.orEmpty()
        .filter { (code, value) -> code.isCurrencyCode() && value > 0.0 }
        .map { (code, value) -> RateEntity(code = code, perUsd = value, updatedAtMillis = updatedAt) }
}

/** Бағам тізімін айырбастау үшін ыңғайлы картаға айналдыру. */
fun List<CurrencyRate>.toRateMap(): Map<String, Double> = associate { it.code to it.perUsd }
