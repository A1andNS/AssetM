package com.assetm.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.assetm.app.data.Categories
import com.assetm.app.ui.components.EmptyHint
import com.assetm.app.ui.components.LegendRow
import com.assetm.app.ui.components.LineChart
import com.assetm.app.ui.components.PieChart
import com.assetm.app.ui.components.SectionTitle
import com.assetm.app.ui.components.StatCard
import com.assetm.app.ui.components.chartHeight
import com.assetm.app.ui.components.formatCompact
import com.assetm.app.ui.components.formatCurrency
import com.assetm.app.ui.components.formatPercent
import com.assetm.app.viewmodel.AssetViewModel

@Composable
fun StatsScreen(viewModel: AssetViewModel) {
    val totals by viewModel.categoryTotalsWithPhysical.collectAsState()
    val trend by viewModel.trend.collectAsState()
    val total by viewModel.totalAssetsWithPhysical.collectAsState()
    val assets by viewModel.assets.collectAsState()
    val physicalItems by viewModel.physicalItems.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Text("资产统计", style = MaterialTheme.typography.headlineSmall) }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionTitle("资产占比")
                    if (totals.isEmpty()) {
                        EmptyHint("暂无资产数据")
                    } else {
                        val pieData = totals.map {
                            Triple(Categories.name(it.category), it.amount, Categories.color(it.category))
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PieChart(pieData, modifier = Modifier.size(160.dp))
                            Spacer(Modifier.height(12.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                totals.forEach { ct ->
                                    val pct = if (total > 0) ct.amount / total * 100 else 0.0
                                    LegendRow(
                                        color = Categories.color(ct.category),
                                        name = Categories.name(ct.category),
                                        percent = formatPercent(pct),
                                        amount = formatCompact(ct.amount)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionTitle("资产趋势（每日总额）")
                    if (trend.isEmpty()) {
                        EmptyHint("暂无趋势数据，添加或调整资产后会自动记录")
                    } else {
                        SpacerHeight()
                        LineChart(
                            data = trend.map { it.date to it.amount },
                            modifier = Modifier.chartHeight()
                        )
                        SpacerHeight()
                        Text(
                            "共记录 ${trend.size} 天，最新一日总额 ${formatCurrency(trend.last().amount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("资产笔数", "${assets.size + physicalItems.size}", modifier = Modifier.weight(1f))
                StatCard("资产类别", "${totals.size}", modifier = Modifier.weight(1f))
            }
        }

        item {
            val top = totals.firstOrNull()
            if (top != null) {
                val pct = if (total > 0) top.amount / total * 100 else 0.0
                StatCard(
                    "最大占比类别",
                    "${Categories.name(top.category)} · ${formatPercent(pct)}",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SpacerHeight() {
    androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
}
