package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ReceivableRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceivableDao {
    @Query("SELECT * FROM receivable_records ORDER BY updatedAt DESC, id DESC")
    fun observeAll(): Flow<List<ReceivableRecord>>

    @Query("SELECT COUNT(*) FROM receivable_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ReceivableRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ReceivableRecord>)

    @Update
    suspend fun update(record: ReceivableRecord)

    @Delete
    suspend fun delete(record: ReceivableRecord)
}
