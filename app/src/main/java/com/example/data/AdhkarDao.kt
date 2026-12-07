package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AdhkarDao {
    @Query("SELECT * FROM adhkar_items WHERE period = :period ORDER BY sortOrder ASC")
    fun observeByPeriod(period: String): Flow<List<AdhkarEntity>>

    @Query("SELECT COUNT(*) FROM adhkar_items")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<AdhkarEntity>)

    @Query("UPDATE adhkar_items SET remainingCount = MAX(0, remainingCount - 1) WHERE id = :id AND remainingCount > 0")
    suspend fun decrementCount(id: String)

    @Query("UPDATE adhkar_items SET remainingCount = targetCount WHERE id = :id")
    suspend fun resetItem(id: String)

    @Query("UPDATE adhkar_items SET remainingCount = targetCount WHERE period = :period")
    suspend fun resetPeriod(period: String)

    @Query("UPDATE adhkar_items SET remainingCount = targetCount")
    suspend fun resetAll()
}
