package kz.qarjyflow.data.local

import androidx.room.TypeConverter
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType

/** Room enum-ды өзі сақтай алмайды, сондықтан оны String-ке және кері айналдырамыз. */
class Converters {
    @TypeConverter
    fun fromType(type: TransactionType): String = type.name

    @TypeConverter
    fun toType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category =
        Category.entries.firstOrNull { it.name == value } ?: Category.OTHER_EXPENSE
}
