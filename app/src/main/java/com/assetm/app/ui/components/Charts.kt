package com.assetm.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * 饼图（环形）：用于展示「各类资产占比」。
 *
 * @param data  分类列表，元素为 (标签, 数值, 颜色)
 * @param holeRatio 中心镂空比例（0 = 实心饼图，0.55 = 环形）
 */
@Composable
fun PieChart(
    data: List<Triple<String, Double, Color>>,
    modifier: Modifier = Modifier,
    holeRatio: Float = 0.55f
) {
    val total = data.sumOf { it.second }
    val surface = MaterialTheme.colorScheme.surface
    Canvas(modifier = modifier) {
        if (total <= 0.0) return@Canvas
        val diameter = minOf(size.width, size.height)
        val radius = diameter / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        var startAngle = -90f
        data.forEach { (_, value, color) ->
            val sweep = (value / total * 360f).toFloat()
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2f, radius * 2f)
            )
            startAngle += sweep
        }
        // 中心镂空，形成环形
        if (holeRatio > 0f) {
            drawCircle(
                color = surface,
                radius = radius * holeRatio,
                center = Offset(cx, cy)
            )
        }
    }
}

/**
 * 折线图：用于展示「资产趋势」。
 *
 * @param data 趋势点列表，元素为 (日期标签, 数值)
 */
@Composable
fun LineChart(
    data: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        if (data.isEmpty()) return@Canvas

        val padX = 14.dp.toPx()
        val padTop = 14.dp.toPx()
        val padBottom = 22.dp.toPx()
        val innerW = size.width - padX * 2
        val innerH = size.height - padTop - padBottom

        val rawMax = data.maxOf { it.second }
        val rawMin = data.minOf { it.second }
        val max = maxOf(rawMax, 0.0)
        val min = minOf(rawMin, 0.0)
        val span = (max - min).coerceAtLeast(1.0)

        val n = data.size
        fun x(i: Int): Float = if (n == 1) padX + innerW / 2f else padX + innerW * i / (n - 1)
        fun y(v: Double): Float = padTop + innerH * (1f - ((v - min) / span).toFloat())

        // 横向网格线（4 条）
        val gridColor = lineColor.copy(alpha = 0.15f)
        repeat(4) { i ->
            val gy = padTop + innerH * i / 4f
            drawLine(gridColor, Offset(padX, gy), Offset(size.width - padX, gy), strokeWidth = 1.dp.toPx())
        }

        // 折线 + 面积
        val linePath = Path().apply {
            data.forEachIndexed { i, (_, v) ->
                val px = x(i)
                val py = y(v)
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
        }
        val areaPath = Path().apply {
            data.forEachIndexed { i, (_, v) ->
                val px = x(i)
                val py = y(v)
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            lineTo(x(n - 1), padTop + innerH)
            lineTo(x(0), padTop + innerH)
            close()
        }
        drawPath(areaPath, lineColor.copy(alpha = 0.15f))
        drawPath(linePath, lineColor, style = Stroke(width = 3.dp.toPx()))

        // 数据点
        data.forEachIndexed { i, (_, v) ->
            drawCircle(lineColor, radius = 3.5.dp.toPx(), center = Offset(x(i), y(v)))
        }
    }
}

/** 便捷修饰符组合：让图表在屏幕上有合适尺寸 */
fun Modifier.chartHeight() = this.fillMaxWidth().height(200.dp)
