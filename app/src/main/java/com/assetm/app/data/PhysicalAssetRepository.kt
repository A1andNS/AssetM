package com.assetm.app.data

import kotlinx.coroutines.flow.Flow

class PhysicalAssetRepository(private val dao: PhysicalAssetDao) {

    val all: Flow<List<PhysicalAsset>> = dao.getAll()

    fun getById(id: Int): Flow<PhysicalAsset?> = dao.getById(id)

    /** 一次性读取全部实物资产（供备份导出使用） */
    suspend fun getAllOnce(): List<PhysicalAsset> = dao.getAllOnce()

    /**
     * 用一份完整备份覆盖当前实物资产数据（先清空再写入）。
     * 与资产备份的 replaceAll 保持一致的语义，确保导入后数据一致。
     */
    suspend fun replaceAll(list: List<PhysicalAsset>) {
        dao.clearAll()
        if (list.isNotEmpty()) {
            dao.insertAll(list)
        }
    }

    suspend fun insert(item: PhysicalAsset) = dao.insert(item)

    suspend fun update(item: PhysicalAsset) = dao.update(item)

    suspend fun delete(item: PhysicalAsset) = dao.delete(item)
}
