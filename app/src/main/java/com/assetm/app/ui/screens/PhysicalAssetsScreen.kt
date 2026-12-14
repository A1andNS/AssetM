package com.assetm.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavController
import com.assetm.app.data.AmortizePeriod
import com.assetm.app.data.PhysicalAsset
import com.assetm.app.data.amortizedCost
import com.assetm.app.data.daysOwned
import com.assetm.app.ui.components.EmptyHint
import com.assetm.app.ui.components.formatCurrency
import com.assetm.app.ui.components.formatDate
import com.assetm.app.viewmodel.PhysicalAssetViewModel

@Composable
fun PhysicalAssetsScreen(viewModel: PhysicalAssetViewModel, navController: NavController) {
    val items by viewModel.items.collectAsState()
    val period = AmortizePeriod.DAY
    var toDelete by remember { mutableStateOf<PhysicalAsset?>(null) }
    val now = System.currentTimeMillis()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("拾物", style = MaterialTheme.typography.headlineSmall) }

        item {
            Text(
                "记录实物资产的价格与购入时间，查看折合到每日的持有成本，" +
                        "帮你看清单件物品的真实开销，轻松坚持长期主义。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }

        if (items.isEmpty()) {
            item { EmptyHint("还没有实物资产，点击右下角 + 添加第一件吧") }
        } else {
            // 全局视角：当前周期下所有实物资产的折摊成本合计
            val totalCost = items.sumOf { it.amortizedCost(period, now) }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "全部实物资产 · 共 ${items.size} 件 · 日均成本合计",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatCurrency(totalCost),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "把每件物品的持有成本加总，提供一个全局视角",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            items(items) { item ->
                PhysicalAssetCard(item, period, now) {
                    IconButton(onClick = { toDelete = item }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("删除实物资产") },
            text = { Text("确定要删除「${toDelete!!.name}」吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(toDelete!!)
                    toDelete = null
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun PhysicalAssetCard(
    item: PhysicalAsset,
    period: AmortizePeriod,
    now: Long,
    trailing: @Composable () -> Unit
) {
    val cost = item.amortizedCost(period, now)
    val days = item.daysOwned(now)
    val label = "日均成本"
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                trailing()
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "购入价 ${formatCurrency(item.price)} · ${formatDate(item.purchaseTime)} · 已持有 ${days} 天",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            Text(formatCurrency(cost), style = MaterialTheme.typography.titleLarge)
        }
    }
}
