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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.assetm.app.data.Categories
import com.assetm.app.ui.components.AssetRow
import com.assetm.app.ui.components.EmptyHint
import com.assetm.app.ui.components.LegendRow
import com.assetm.app.ui.components.PieChart
import com.assetm.app.ui.components.LineChart
import com.assetm.app.ui.components.chartHeight
import com.assetm.app.ui.components.formatCompact
import com.assetm.app.ui.components.formatCurrency
import com.assetm.app.ui.components.formatPercent
import com.assetm.app.viewmodel.AssetViewModel

@Composable
fun DashboardScreen(viewModel: AssetViewModel, navController: NavController) {
    val total by viewModel.totalAssetsWithPhysical.collectAsState()
    val trend by viewModel.trend.collectAsState()
    val categoryTotals by viewModel.categoryTotalsWithPhysical.collectAsState()
    val assets by viewModel.assets.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("资产总览", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("总资产", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline)
                    Spacer(Modifier.height(6.dp))
                    Text(formatCurrency(total), style = MaterialTheme.typography.displaySmall)

                    Spacer(Modifier.height(16.dp))

                    if (trend.isNotEmpty()) {
                        Text("资产趋势", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        LineChart(
                            data = trend.map { it.date to it.amount },
                            modifier = Modifier.chartHeight()
                        )
                    } else {
                        Text(
                            "添加资产后，这里会自动记录并展示资产随时间的变化趋势。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("资产分布", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(12.dp))
                    if (categoryTotals.isNotEmpty()) {
                        val pieData = categoryTotals.map {
                            Triple(Categories.name(it.category), it.amount, Categories.color(it.category))
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PieChart(pieData, modifier = Modifier.size(140.dp))
                            Spacer(Modifier.height(12.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                categoryTotals.forEach { ct ->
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
                    } else {
                        EmptyHint("暂无资产数据")
                    }
                }
            }
        }

        item {
            Text("最近添加", style = MaterialTheme.typography.titleSmall)
        }

        if (assets.isEmpty()) {
            item { EmptyHint("还没有资产，点击右下角 + 添加第一笔吧") }
        } else {
            items(assets.take(5)) { asset ->
                AssetRow(
                    asset = asset,
                    onClick = { navController.navigate("edit/${asset.id}") }
                )
            }
        }
    }
}
