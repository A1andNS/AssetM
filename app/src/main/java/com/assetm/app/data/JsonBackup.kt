package com.assetm.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * 资产数据的 JSON 备份编解码。
 *
 * 使用 Android 内置的 [org.json]，避免引入额外依赖。
 *
 * 导出结构示例（version = 2，含实物资产）：
 * {
 *   "app": "AssetM",
 *   "version": 2,
 *   "exportedAt": 1690000000000,
 *   "assets":         [ { "id":.., "name":.., "category":.., "amount":.., ... }, ... ],
 *   "physicalAssets": [ { "id":.., "name":.., "price":.., "purchaseTime":.., "note":.. }, ... ]
 * }
 *
 * 解析时同时兼容以下旧格式，提升健壮性：
 *   - 顶层为对象但只有 "assets" 字段（version = 1，不含实物）
 *   - 顶层为纯资产数组（更早的兼容格式）
 * 当备份中不含 "physicalAssets" 字段时，[BackupData.hasPhysical] 为 false，
 * 调用方据此「保留现有实物资产、不误删」，避免用旧备份导入反而清空实物数据。
 */
object JsonBackup {

    /** 一次备份解析后的结果 */
    data class BackupData(
        val assets: List<Asset>,
        val physicalAssets: List<PhysicalAsset>,
        /** 该备份是否包含实物资产字段（用于决定是否覆盖实物数据） */
        val hasPhysical: Boolean
    )

    fun toJson(assets: List<Asset>, physicalAssets: List<PhysicalAsset>): String {
        val assetArr = JSONArray()
        assets.forEach { a ->
            val o = JSONObject()
            o.put("id", a.id)
            o.put("name", a.name)
            o.put("category", a.category)
            o.put("amount", a.amount)
            o.put("account", a.account)
            o.put("note", a.note)
            o.put("createdAt", a.createdAt)
            o.put("updatedAt", a.updatedAt)
            assetArr.put(o)
        }

        val physicalArr = JSONArray()
        physicalAssets.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("price", p.price)
            o.put("purchaseTime", p.purchaseTime)
            o.put("note", p.note)
            physicalArr.put(o)
        }

        val root = JSONObject()
        root.put("app", "AssetM")
        root.put("version", 2)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("assets", assetArr)
        root.put("physicalAssets", physicalArr)
        return root.toString(2)
    }

    fun fromJson(json: String): BackupData {
        var assetsArr: JSONArray
        var physicalArr: JSONArray? = null

        try {
            val root = JSONObject(json)
            assetsArr = if (root.has("assets")) root.getJSONArray("assets") else JSONArray()
            // 旧备份可能没有实物字段，记下来以便调用方判断
            physicalArr = if (root.has("physicalAssets")) root.getJSONArray("physicalAssets") else null
        } catch (_: Exception) {
            // 兼容「顶层为纯资产数组」的最早格式
            assetsArr = JSONArray(json)
        }

        val assets = mutableListOf<Asset>()
        for (i in 0 until assetsArr.length()) {
            val o = assetsArr.getJSONObject(i)
            assets.add(
                Asset(
                    id = if (o.has("id")) o.optInt("id", 0) else 0,
                    name = o.optString("name", ""),
                    category = o.optString("category", "other"),
                    amount = o.optDouble("amount", 0.0),
                    account = o.optString("account", ""),
                    note = o.optString("note", ""),
                    createdAt = if (o.has("createdAt")) o.optLong("createdAt") else System.currentTimeMillis(),
                    updatedAt = if (o.has("updatedAt")) o.optLong("updatedAt") else System.currentTimeMillis()
                )
            )
        }

        val physical = mutableListOf<PhysicalAsset>()
        if (physicalArr != null) {
            for (i in 0 until physicalArr.length()) {
                val o = physicalArr.getJSONObject(i)
                physical.add(
                    PhysicalAsset(
                        id = if (o.has("id")) o.optInt("id", 0) else 0,
                        name = o.optString("name", ""),
                        price = o.optDouble("price", 0.0),
                        purchaseTime = if (o.has("purchaseTime")) o.optLong("purchaseTime") else System.currentTimeMillis(),
                        note = o.optString("note", "")
                    )
                )
            }
        }

        return BackupData(assets, physical, physicalArr != null)
    }
}
