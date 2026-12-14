package com.assetm.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单笔资产记录。
 *
 * @param id         自增主键
 * @param name       资产名称（如「招商银行储蓄卡」「比亚迪汉」）
 * @param category   类别 key，对应 [Categories]
 * @param amount     金额（人民币元）
 * @param account    账户 / 平台（可选，如银行名、券商名）
 * @param note       备注（可选）
 * @param createdAt  创建时间戳
 * @param updatedAt  最近更新时间戳
 */
@Entity(tableName = "assets")
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val amount: Double,
    val account: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
