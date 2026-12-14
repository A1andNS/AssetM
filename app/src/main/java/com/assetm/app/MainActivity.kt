package com.assetm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import com.assetm.app.ui.AppNavigation
import com.assetm.app.ui.theme.AssetMTheme
import com.assetm.app.viewmodel.AssetViewModel
import com.assetm.app.viewmodel.PhysicalAssetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as AssetApplication
        val viewModel = ViewModelProvider(
            this,
            AssetViewModel.factory(app)
        )[AssetViewModel::class.java]
        val physicalViewModel = ViewModelProvider(
            this,
            PhysicalAssetViewModel.factory(app)
        )[PhysicalAssetViewModel::class.java]

        setContent {
            AssetMTheme {
                LaunchedEffect(Unit) { viewModel.ensureSnapshot() }
                AppNavigation(viewModel, physicalViewModel)
            }
        }
    }
}
