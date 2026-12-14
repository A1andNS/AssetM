package com.assetm.app

import android.app.Application
import com.assetm.app.data.AppDatabase
import com.assetm.app.data.AssetRepository
import com.assetm.app.data.PhysicalAssetRepository

/**
 * 应用入口：负责构建 Room 数据库与数据仓库（Repository），
 * 供 ViewModel 通过 application 获取。
 */
class AssetApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val repository: AssetRepository by lazy {
        AssetRepository(database.assetDao(), database.snapshotDao())
    }

    val physicalRepository: PhysicalAssetRepository by lazy {
        PhysicalAssetRepository(database.physicalAssetDao())
    }
}
