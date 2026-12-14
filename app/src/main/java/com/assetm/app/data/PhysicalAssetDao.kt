package com.assetm.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PhysicalAssetDao {

    @Query("SELECT * FROM physical_assets ORDER BY purchaseTime DESC")
    fun getAll(): Flow<List<PhysicalAsset>>

    @Query("SELECT * FROM physical_assets WHERE id = :id")
    fun getById(id: Int): Flow<PhysicalAsset?>

    /** 一次性读取全部（供备份导出、整体替换使用，不观察变化） */
    @Query("SELECT * FROM physical_assets")
    suspend fun getAllOnce(): List<PhysicalAsset>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PhysicalAsset)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PhysicalAsset>)

    @Query("DELETE FROM physical_assets")
    suspend fun clearAll()

    @Update
    suspend fun update(item: PhysicalAsset)

    @Delete
    suspend fun delete(item: PhysicalAsset)
}
