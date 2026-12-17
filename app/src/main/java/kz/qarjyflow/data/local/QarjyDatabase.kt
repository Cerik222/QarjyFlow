package kz.qarjyflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kz.qarjyflow.data.local.dao.RateDao
import kz.qarjyflow.data.local.dao.TransactionDao
import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, RateEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class QarjyDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun rateDao(): RateDao

    companion object {
        /**
         * 1-нұсқада операцияда "note" бағаны болмаған.
         * Migration пайдаланушының деректерін өшірмей, жаңа баған қосады.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN note TEXT NOT NULL DEFAULT ''")
            }
        }

        fun create(context: Context): QarjyDatabase =
            Room.databaseBuilder(context.applicationContext, QarjyDatabase::class.java, "qarjyflow.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
