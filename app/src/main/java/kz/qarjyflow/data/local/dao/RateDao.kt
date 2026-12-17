package kz.qarjyflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kz.qarjyflow.data.local.entity.RateEntity

@Dao
interface RateDao {

    @Query("SELECT * FROM rates ORDER BY code")
    fun observeAll(): Flow<List<RateEntity>>

    /** REPLACE: бұрынғы бағам болса, жаңасымен ауыстырылады. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<RateEntity>)

    @Query("SELECT COUNT(*) FROM rates")
    suspend fun count(): Int
}
