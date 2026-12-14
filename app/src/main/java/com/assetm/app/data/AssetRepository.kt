package com.assetm.app.data

import android.text.format.DateFormat
import kotlinx.coroutines.flow.Flow
import java.util.Date

/**
 * 数据仓库：封装所有数据读写，并向 UI 层暴露可观察的数据流。
 *
 * 关键的副作用逻辑是 [refreshSnapshot]：每当资产增删改后，
 * 重新计算「当天各分类合计」并覆盖写入 snapshots 表，
 * 这样资产趋势图就能随着日常使用自然累积历史数据。
 */
class AssetRepository(
    private val assetDao: AssetDao,
    private val snapshotDao: SnapshotDao
) {

    val assets: Flow<List<Asset>> = assetDao.getAll()

    val snapshots: Flow<List<Snapshot>> = snapshotDao.getAll()

    fun getAssetById(id: Int): Flow<Asset?> = assetDao.getById(id)

    /** 一次性读取全部资产（供导出备份使用） */
    suspend fun getAllAssets(): List<Asset> = assetDao.getAllOnce()

    /** 用一份完整备份覆盖当前数据（先清空再写入，并刷新快照） */
    suspend fun replaceAll(list: List<Asset>) {
        assetDao.clearAll()
        if (list.isNotEmpty()) {
            assetDao.insertAll(list)
        }
        refreshSnapshot()
    }

    suspend fun insert(asset: Asset) {
        assetDao.insert(asset)
        refreshSnapshot()
    }

    suspend fun update(asset: Asset) {
        assetDao.update(asset)
        refreshSnapshot()
    }

    suspend fun delete(asset: Asset) {
        assetDao.delete(asset)
        refreshSnapshot()
    }

    /** 确保今天至少存在一条快照，避免首屏趋势图为空 */
    suspend fun ensureTodaySnapshot() {
        val date = todayStr()
        if (snapshotDao.getByDate(date).isEmpty()) {
            refreshSnapshot()
        }
    }

    private suspend fun refreshSnapshot() {
        val date = todayStr()
        val totals = assetDao.getAllOnce()
            .groupBy { it.category }
            .map { (category, items) ->
                Snapshot(date, category, items.sumOf { it.amount })
            }
        snapshotDao.deleteByDate(date)
        if (totals.isNotEmpty()) {
            snapshotDao.insertAll(totals)
        }
    }

    private fun todayStr(): String {
        return DateFormat.format("yyyy-MM-dd", Date()).toString()
    }
}
