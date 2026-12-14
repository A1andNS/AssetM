package com.assetm.app.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 标准金额格式：¥1,234.56 */
fun formatCurrency(value: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.CHINA)
    nf.maximumFractionDigits = 2
    nf.minimumFractionDigits = 2
    return "¥${nf.format(value)}"
}

/** 紧凑金额：超过 1 万显示「万」，超过 1 亿显示「亿」 */
fun formatCompact(value: Double): String {
    return when {
        value >= 100_000_000 -> String.format(Locale.CHINA, "%.2f亿", value / 100_000_000.0)
        value >= 10_000 -> String.format(Locale.CHINA, "%.2f万", value / 10_000.0)
        else -> formatCurrency(value)
    }
}

/** 百分比格式：23.5% */
fun formatPercent(value: Double): String {
    return String.format(Locale.CHINA, "%.1f%%", value)
}

/** 日期格式：2026-08-20 */
fun formatDate(millis: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date(millis))
}
