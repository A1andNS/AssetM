package com.assetm.app.data

import androidx.room.Entity

/**
 * 每日资产快照。
 *
 * 每当资产发生变化时，仓库会重新计算当天的「各分类总额」并覆盖写入，
 * 从而形成一条按天累积的资产历史，用于「资产趋势」折线图与跨天对比。
 *
 * 主键为 (date, category) 组合，保证同一天同一分类只有一行。
 */
@Entity(tableName = "snapshots", primaryKeys = ["date", "category"])
data class Snapshot(
    val date: String,       // yyyy-MM-dd
    val category: String,   // 类别 key
    val amount: Double      // 该分类当天的合计金额
)
