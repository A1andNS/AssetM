package com.assetm.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.assetm.app.data.Categories
import com.assetm.app.viewmodel.AssetViewModel
import kotlinx.coroutines.flow.flowOf

@Composable
fun AddEditAssetScreen(
    viewModel: AssetViewModel,
    navController: NavController,
    assetId: Int?
) {
    val isEdit = assetId != null
    val existing by (if (assetId != null) viewModel.getAssetById(assetId) else flowOf(null))
        .collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Categories.all.first().key) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val onSave: () -> Unit = {
        val amount = amountText.toDoubleOrNull()
        when {
            name.isBlank() -> error = "请填写资产名称"
            amount == null || amount <= 0 -> error = "请输入大于 0 的有效金额"
            else -> {
                if (isEdit && existing != null) {
                    viewModel.updateAsset(
                        existing!!.copy(
                            name = name,
                            category = category,
                            amount = amount,
                            note = note,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                } else {
                    viewModel.addAsset(name, category, amount, note)
                }
                navController.popBackStack()
            }
        }
    }

    // 编辑时回填表单
    LaunchedEffect(existing) {
        existing?.let {
            name = it.name
            category = it.category
            amountText = if (it.amount % 1 == 0.0) it.amount.toLong().toString() else it.amount.toString()
            note = it.note
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "编辑资产" else "添加资产") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        bottomBar = {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isEdit) "保存修改" else "保存资产")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("资产名称") },
                placeholder = { Text("如：招商银行储蓄卡 / 比亚迪汉") },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = Categories.name(category),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("类别") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    Categories.all.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text("${cat.emoji}  ${cat.name}") },
                            onClick = {
                                category = cat.key
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("金额（元）") },
                placeholder = { Text("0.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("备注（可选）") },
                placeholder = { Text("补充说明，如用途、到期日等") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            if (error != null) {
                Text(
                    error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
