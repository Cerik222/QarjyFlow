package kz.qarjyflow.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * https://open.er-api.com/v6/latest/USD жауабы.
 * Барлық өріс nullable: сервер бір өрісті жібермесе, Gson null қояды, қолданба құламайды.
 */
data class RatesResponseDto(
    @SerializedName("result") val result: String?,
    @SerializedName("base_code") val baseCode: String?,
    @SerializedName("time_last_update_unix") val lastUpdateUnix: Long?,
    @SerializedName("rates") val rates: Map<String, Double>?
)
