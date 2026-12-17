package kz.qarjyflow.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** "rates" кестесі: желіден келген бағамның кэші. Кілт — валюта коды. */
@Entity(tableName = "rates")
data class RateEntity(
    @PrimaryKey val code: String,
    @ColumnInfo(name = "per_usd") val perUsd: Double,
    @ColumnInfo(name = "updated_at") val updatedAtMillis: Long
)
