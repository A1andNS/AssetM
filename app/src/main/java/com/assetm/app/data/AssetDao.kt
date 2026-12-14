package com.assetm.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {

    @Query("SELECT * FROM assets ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<Asset>>

    @Query("SELECT * FROM assets WHERE id = :id")
    fun getById(id: Int): Flow<Asset?>

    /** 一次性读取全部（供仓库内部计算使用，不观察变化） */
    @Query("SELECT * FROM assets")
    suspend fun getAllOnce(): List<Asset>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(asset: Asset)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(assets: List<Asset>)

    @Query("DELETE FROM assets")
    suspend fun clearAll()

    @Update
    suspend fun update(asset: Asset)

    @Delete
    suspend fun delete(asset: Asset)
}
