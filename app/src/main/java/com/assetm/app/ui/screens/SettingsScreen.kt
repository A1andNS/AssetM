package com.assetm.app.ui.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.assetm.app.viewmodel.AssetViewModel
import kotlinx.coroutines.launch
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 导出文档时预填默认文件名（部分系统会采用 EXTRA_TITLE 作为初始名） */
private class CreateJsonBackup : ActivityResultContracts.CreateDocument("application/json") {
    override fun createIntent(context: Context, input: String): Intent {
        val name = "AssetM备份_" +
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(Date()) + ".json"
        return super.createIntent(context, input).apply {
            putExtra(Intent.EXTRA_TITLE, name)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AssetViewModel, navController: NavController) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    // 等待用户确认后执行的导入内容
    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(CreateJsonBackup()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = viewModel.exportToString()
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(json.toByteArray(StandardCharsets.UTF_8))
                } ?: throw IOException("无法打开文件用于写入")
            }.onSuccess {
                Toast.makeText(context, "导出成功", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "导出失败：${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
                    ?: throw IOException("无法读取文件")
            }.onSuccess { json ->
                pendingImportJson = json
            }.onFailure {
                Toast.makeText(context, "读取失败：${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("数据备份", style = MaterialTheme.typography.titleMedium)

            // 导出
            SettingsCard(
                title = "导出数据",
                desc = "将全部资产与实物（拾物）数据导出为 JSON 文件，便于备份或迁移到其它设备。"
            ) {
                Button(onClick = { exportLauncher.launch("application/json") }) {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text("导出为 JSON")
                }
            }

            // 导入
            SettingsCard(
                title = "导入数据",
                desc = "从 JSON 备份文件恢复资产与实物数据。导入会覆盖当前对应数据，请谨慎操作。"
            ) {
                OutlinedButton(onClick = {
                    importLauncher.launch(arrayOf("application/json", "*/*"))
                }) {
                    Icon(Icons.Filled.Upload, contentDescription = null)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text("选择备份文件")
                }
            }

            // 关于
            Text("关于", style = MaterialTheme.typography.titleMedium)
            SettingsCard(
                title = "关于资产管家",
                desc = "查看应用信息与版本。"
            ) {
                OutlinedButton(onClick = { navController.navigate("about") }) {
                    Icon(Icons.Filled.Info, contentDescription = null)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text("查看关于")
                }
            }
        }
    }

    // 导入确认弹窗
    if (pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = { pendingImportJson = null },
            title = { Text("确认导入") },
            text = { Text("导入将覆盖当前全部资产与实物数据，确定要从该备份恢复吗？") },
            confirmButton = {
                TextButton(onClick = {
                    val json = pendingImportJson!!
                    pendingImportJson = null
                    scope.launch {
                        runCatching { viewModel.replaceAllFromJson(json) }
                            .onSuccess { n ->
                                Toast.makeText(context, "已导入 $n 条数据（资产与实物）", Toast.LENGTH_SHORT).show()
                            }
                            .onFailure { e ->
                                Toast.makeText(context, "导入失败：${e.message}", Toast.LENGTH_LONG).show()
                            }
                    }
                }) { Text("确定导入") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportJson = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    desc: String,
    action: @Composable () -> Unit
) {
    androidx.compose.material3.Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                action()
            }
        }
    }
}
