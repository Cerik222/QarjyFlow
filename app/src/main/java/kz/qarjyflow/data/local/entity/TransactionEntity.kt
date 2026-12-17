package kz.qarjyflow.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType

/** "transactions" кестесі. Enum өрістерін Converters класы мәтінге айналдырады. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val currency: String,
    val type: TransactionType,
    val category: Category,
    @ColumnInfo(defaultValue = "") val note: String,
    @ColumnInfo(name = "date_millis") val dateMillis: Long
)
