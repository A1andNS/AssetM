package com.assetm.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.assetm.app.data.Asset
import com.assetm.app.data.Categories
import com.assetm.app.ui.components.AssetRow
import com.assetm.app.ui.components.EmptyHint
import com.assetm.app.ui.components.formatCurrency
import com.assetm.app.viewmodel.AssetViewModel
import com.assetm.app.viewmodel.PhysicalAssetViewModel

@Composable
fun AssetsScreen(
    viewModel: AssetViewModel,
    physicalViewModel: PhysicalAssetViewModel,
    navController: NavController
) {
    val assets by viewModel.assets.collectAsState()
    val totals by viewModel.categoryTotals.collectAsState()
    val total by viewModel.totalAssets.collectAsState()
    val physicalItems by physicalViewModel.items.collectAsState()
    val physicalTotal = physicalItems.sumOf { it.price }
    val grandTotal = total + physicalTotal
    var toDelete by remember { mutableStateOf<Asset?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("我的资产", style = MaterialTheme.typography.headlineSmall) }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("资产合计", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline)
                    Text(formatCurrency(grandTotal), style = MaterialTheme.typography.displaySmall)
                }
            }
        }

        // 实体资产项：自动同步自「拾物」页的全部实物资产，不可修改、不可删除
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "实体资产（自动同步）",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "来自「拾物」页全部实物资产，不可手动修改",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Text(
                        formatCurrency(physicalTotal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (assets.isEmpty()) {
            item { EmptyHint("还没有资产，点击右下角 + 添加第一笔吧") }
        } else {
            Categories.all.forEach { cat ->
                val items = assets.filter { it.category == cat.key }
                if (items.isNotEmpty()) {
                    val subTotal = items.sumOf { it.amount }
                    item {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Text(
                                "${cat.emoji} ${cat.name}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                formatCurrency(subTotal),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    items(items) { asset ->
                        AssetRow(
                            asset = asset,
                            onClick = { navController.navigate("edit/${asset.id}") },
                            trailing = {
                                IconButton(onClick = { toDelete = asset }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "删除",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("删除资产") },
            text = { Text("确定要删除「${toDelete!!.name}」吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteAsset(toDelete!!)
                    toDelete = null
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("取消") }
            }
        )
    }
}
