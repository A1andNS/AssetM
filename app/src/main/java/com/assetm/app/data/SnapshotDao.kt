package com.assetm.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SnapshotDao {

    @Query("SELECT * FROM snapshots ORDER BY date ASC")
    fun getAll(): Flow<List<Snapshot>>

    @Query("SELECT * FROM snapshots WHERE date = :date")
    suspend fun getByDate(date: String): List<Snapshot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(snapshots: List<Snapshot>)

    @Query("DELETE FROM snapshots WHERE date = :date")
    suspend fun deleteByDate(date: String)
}
