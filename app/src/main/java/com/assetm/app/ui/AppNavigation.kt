package com.assetm.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.assetm.app.ui.screens.AboutScreen
import com.assetm.app.ui.screens.AddEditAssetScreen
import com.assetm.app.ui.screens.AddEditPhysicalScreen
import com.assetm.app.ui.screens.AssetsScreen
import com.assetm.app.ui.screens.DashboardScreen
import com.assetm.app.ui.screens.PhysicalAssetsScreen
import com.assetm.app.ui.screens.SettingsScreen
import com.assetm.app.ui.screens.StatsScreen
import com.assetm.app.viewmodel.AssetViewModel
import com.assetm.app.viewmodel.PhysicalAssetViewModel

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val TABS = listOf(
    Tab("dashboard", "概览", Icons.Filled.Home),
    Tab("assets", "资产", Icons.Filled.AccountBalanceWallet),
    Tab("stats", "统计", Icons.Filled.PieChart),
    Tab("physical", "拾物", Icons.Filled.ShoppingBag),
    Tab("settings", "设置", Icons.Filled.Settings)
)

@Composable
fun AppNavigation(viewModel: AssetViewModel, physicalViewModel: PhysicalAssetViewModel) {
    val navController = rememberNavController()
    var selectedRoute by remember { mutableStateOf("dashboard") }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    // 悬浮“添加”按钮只出现在主内容页；进入添加/编辑/设置/关于页时隐藏，避免逻辑冲突
    val showFab = currentRoute in listOf("dashboard", "assets", "stats", "physical")
    // 在「拾物」页点击悬浮按钮跳转到添加实物资产，其余主页面跳转到添加金融资产
    val fabTarget = if (currentRoute == "physical") "addPhysical" else "add"

    Scaffold(
        bottomBar = {
            NavigationBar {
                TABS.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            selectedRoute = tab.route
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(onClick = { navController.navigate(fabTarget) }) {
                    Icon(Icons.Filled.Add, contentDescription = "添加")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") { DashboardScreen(viewModel, navController) }
            composable("assets") { AssetsScreen(viewModel, physicalViewModel, navController) }
            composable("stats") { StatsScreen(viewModel) }
            composable("physical") { PhysicalAssetsScreen(physicalViewModel, navController) }
            composable("settings") { SettingsScreen(viewModel, navController) }
            composable("about") { AboutScreen(navController) }
            composable("add") { AddEditAssetScreen(viewModel, navController, assetId = null) }
            composable("edit/{id}") { backStack ->
                val id = backStack.arguments?.getString("id")?.toIntOrNull()
                AddEditAssetScreen(viewModel, navController, assetId = id)
            }
            composable("addPhysical") { AddEditPhysicalScreen(physicalViewModel, navController, assetId = null) }
            composable("editPhysical/{id}") { backStack ->
                val id = backStack.arguments?.getString("id")?.toIntOrNull()
                AddEditPhysicalScreen(physicalViewModel, navController, assetId = id)
            }
        }
    }
}
