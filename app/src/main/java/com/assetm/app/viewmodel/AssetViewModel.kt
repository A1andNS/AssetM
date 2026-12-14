package com.assetm.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.assetm.app.AssetApplication
import com.assetm.app.data.Asset
import com.assetm.app.data.AssetRepository
import com.assetm.app.data.Categories
import com.assetm.app.data.JsonBackup
import com.assetm.app.data.PhysicalAsset
import com.assetm.app.data.PhysicalAssetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 某一分类的合计（用于占比图与列表分组） */
data class CategoryTotal(
    val category: String,
    val amount: Double,
    val count: Int
)

/** 趋势图上的一个点（某天的资产总额） */
data class TrendPoint(
    val date: String,
    val amount: Double
)

/**
 * UI 状态中枢：持有所有原始数据流，并派生出总资产、分类占比、趋势等统计结果。
 * 所有派生数据都通过 [stateIn] 转成 StateFlow，供 Compose 直接观察。
 */
class AssetViewModel(
    private val repository: AssetRepository,
    private val physicalRepository: PhysicalAssetRepository
) : ViewModel() {

    val assets: StateFlow<List<Asset>> = repository.assets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 实物资产（拾物）列表，供统计聚合使用 */
    val physicalItems: StateFlow<List<PhysicalAsset>> = physicalRepository.all
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val snapshots: StateFlow<List<SnapshotLike>> = repository.snapshots
        .map { list -> list.map { SnapshotLike(it.date, it.category, it.amount) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 各分类合计，按金额降序 */
    val categoryTotals: StateFlow<List<CategoryTotal>> = assets
        .map { list ->
            list.groupBy { it.category }
                .map { (category, items) ->
                    CategoryTotal(category, items.sumOf { it.amount }, items.size)
                }
                .sortedByDescending { it.amount }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /**
     * 各分类合计（含实物资产）：把全部实物资产聚合为一个「实物资产」分类，
     * 其金额为实物购入价总和、数量为实物件数。用于统计页与概览页的资产占比。
     */
    val categoryTotalsWithPhysical: StateFlow<List<CategoryTotal>> =
        combine(categoryTotals, physicalItems) { cats, phys ->
            val list = cats.toMutableList()
            if (phys.isNotEmpty()) {
                list.add(CategoryTotal(Categories.PHYSICAL, phys.sumOf { it.price }, phys.size))
            }
            list.sortedByDescending { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 总资产（仅金融资产） */
    val totalAssets: StateFlow<Double> = categoryTotals
        .map { it.sumOf { c -> c.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** 实物资产总价值（购入价之和） */
    val physicalTotalValue: StateFlow<Double> = physicalItems
        .map { list -> list.fold(0.0) { acc, item -> acc + item.price } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** 总资产（含实物资产），用于概览页总资产与全局口径 */
    val totalAssetsWithPhysical: StateFlow<Double> =
        combine(totalAssets, physicalTotalValue) { a, p -> a + p }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /** 资产趋势（按天聚合的总额，升序） */
    val trend: StateFlow<List<TrendPoint>> = snapshots
        .map { snaps ->
            snaps.groupBy { it.date }
                .toSortedMap()
                .map { (date, items) -> TrendPoint(date, items.sumOf { it.amount }) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getAssetById(id: Int) = repository.getAssetById(id)

    /** 将全部资产与实物（拾物）数据序列化为 JSON 字符串（用于备份导出） */
    suspend fun exportToString(): String =
        JsonBackup.toJson(repository.getAllAssets(), physicalRepository.getAllOnce())

    /**
     * 用 JSON 备份覆盖当前数据，返回导入的记录总数（资产 + 实物）。
     * - 资产始终按备份重建；
     * - 实物仅在备份包含 "physicalAssets" 字段时才重建，避免用旧备份导入时误删现有实物。
     */
    suspend fun replaceAllFromJson(json: String): Int {
        val data = JsonBackup.fromJson(json)
        repository.replaceAll(data.assets)
        if (data.hasPhysical) {
            physicalRepository.replaceAll(data.physicalAssets)
        }
        return data.assets.size + (if (data.hasPhysical) data.physicalAssets.size else 0)
    }

    fun addAsset(
        name: String,
        category: String,
        amount: Double,
        note: String
    ) {
        viewModelScope.launch {
            repository.insert(
                Asset(
                    name = name,
                    category = category,
                    amount = amount,
                    note = note
                )
            )
        }
    }

    fun updateAsset(asset: Asset) {
        viewModelScope.launch { repository.update(asset) }
    }

    fun deleteAsset(asset: Asset) {
        viewModelScope.launch { repository.delete(asset) }
    }

    fun ensureSnapshot() {
        viewModelScope.launch { repository.ensureTodaySnapshot() }
    }

    companion object {
        fun factory(app: AssetApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(AssetViewModel::class.java)) {
                        return AssetViewModel(app.repository, app.physicalRepository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
                }
            }
    }
}

/**
 * 内部使用的轻量快照结构，避免在 ViewModel 层直接依赖 Room 实体类型。
 */
data class SnapshotLike(
    val date: String,
    val category: String,
    val amount: Double
)
