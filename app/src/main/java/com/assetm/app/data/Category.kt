package com.assetm.app.data

import androidx.compose.ui.graphics.Color

/**
 * 资产类别定义。
 * 用户添加的每一笔资产都必须归属到一个类别，类别决定了图标、颜色与统计分组。
 */
data class CategoryInfo(
    val key: String,
    val name: String,
    val emoji: String,
    val color: Color
)

object Categories {

    /**
     * 实物资产（拾物）在统计 / 占比中的聚合分类 key。
     * 仅用于统计聚合，不放入 [all]，因此不会出现在资产添加页的类别选择里。
     */
    const val PHYSICAL = "physical"

    val all: List<CategoryInfo> = listOf(
        CategoryInfo("cash", "现金", "💵", Color(0xFF4CAF50)),
        CategoryInfo("ewallet", "电子钱包", "📱", Color(0xFF00BCD4)),
        CategoryInfo("bank", "银行存款", "🏦", Color(0xFF2196F3)),
        CategoryInfo("investment", "股票基金", "📈", Color(0xFF9C27B0)),
        CategoryInfo("realestate", "房产", "🏠", Color(0xFFFF9800)),
        CategoryInfo("vehicle", "车辆", "🚗", Color(0xFF009688)),
        CategoryInfo("crypto", "数字货币", "🪙", Color(0xFFFBC02D)),
        CategoryInfo("receivable", "应收款项", "📄", Color(0xFF795548)),
        CategoryInfo("housing_fund", "公积金", "🏛️", Color(0xFF5C6BC0)),
        CategoryInfo("social_security", "社保基金", "🛡️", Color(0xFF0097A7)),
        CategoryInfo("medical_fund", "医保基金", "🏥", Color(0xFFE91E63)),
        CategoryInfo("other", "自定义", "📦", Color(0xFF607D8B))
    )

    private val map = all.associateBy { it.key }

    fun get(key: String): CategoryInfo = when (key) {
        PHYSICAL -> CategoryInfo(PHYSICAL, "实物资产", "🎒", Color(0xFF8D6E63))
        else -> map[key] ?: all.last()
    }

    fun name(key: String): String = get(key).name

    fun emoji(key: String): String = get(key).emoji

    fun color(key: String): Color = get(key).color
}
