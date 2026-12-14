package com.assetm.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 实物资产：用户购买的实体物品（如手机、电脑、家电等）。
 * 记录名称、购入价格与购入时间，用于折算到年 / 月 / 日的持有成本。
 */
@Entity(tableName = "physical_assets")
data class PhysicalAsset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val purchaseTime: Long,
    val note: String = ""
)

/** 均摊口径：按日 / 按月 / 按年 */
enum class AmortizePeriod { DAY, MONTH, YEAR }

private const val DAY_MS = 24L * 60 * 60 * 1000

/** 已持有天数（至少 1 天，避免除以 0） */
fun PhysicalAsset.daysOwned(now: Long = System.currentTimeMillis()): Long {
    val ms = now - purchaseTime
    val d = ms / DAY_MS
    return if (d < 1L) 1L else d
}

/** 折合到指定口径的单期成本 */
fun PhysicalAsset.amortizedCost(
    period: AmortizePeriod,
    now: Long = System.currentTimeMillis()
): Double {
    val days = daysOwned(now).toDouble()
    return when (period) {
        AmortizePeriod.DAY -> price / days
        AmortizePeriod.MONTH -> price / (days / 30.0)
        AmortizePeriod.YEAR -> price / (days / 365.0)
    }
}
