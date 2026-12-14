# 资产管家 (AssetM)

一个轻量、私密的 Android 资产管理应用。所有数据仅保存在本机（Room 数据库），不上传任何服务器，让你简单、清晰地掌握自己的资产全貌，并自动生成统计图表。

## 功能特性

- **自定义资产录入**：支持现金、银行存款、股票基金、房产、车辆、数字货币、应收款项、其他等类别，可自由添加任意资产，附「账户/平台」与备注。
- **资产总览（概览页）**：一眼看到总资产，自动绘制资产趋势折线图与资产分布环形图，并列出最近添加的资产。
- **资产清单（资产页）**：按类别分组展示，每类显示小计与合计；点击任意资产可编辑，右侧按钮可删除（带确认弹窗）。
- **统计页**：
  - 资产占比饼图 + 各类别图例（金额、百分比）。
  - 资产趋势折线图（按天累计的总额历史）。
  - 汇总卡片：资产笔数、资产类别数、最大占比类别。
- **自动统计**：每次增删改资产后，后台会自动把当天的「各类别合计」写入快照表，于是趋势图会随着日常使用自然累积历史数据，无需手工记账趋势。
- **完全离线 / 隐私优先**：无网络权限、无广告、无账号体系。

## 技术栈

- Kotlin + Jetpack Compose (Material 3)
- 架构：MVVM + Repository
- 本地持久化：Room（含 `assets` 资产表、`snapshots` 每日快照表）
- 图表：使用 Compose Canvas 自绘饼图与折线图，零第三方图表库依赖
- 最低支持 Android 7.0 (API 24)，目标 / 编译 SDK 34

## 目录结构

```
AssetM/
├─ app/
│  ├─ build.gradle.kts
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/com/assetm/app/
│     │  ├─ AssetApplication.kt        # 应用入口，构建 DB / Repository
│     │  ├─ MainActivity.kt            # 主 Activity + Compose 入口
│     │  ├─ data/                      # 实体、DAO、数据库、仓库、类别定义
│     │  ├─ viewmodel/                 # AssetViewModel（派生统计数据）
│     │  └─ ui/                        # 主题、图表、组件、各页面、导航
│     └─ res/                          # 字符串、主题、启动图标
├─ build.gradle.kts / settings.gradle.kts / gradle.properties
└─ README.md
```

## 如何构建与运行

### 方式一：Android Studio（推荐）
1. 安装 [Android Studio](https://developer.android.com/studio)（含 Android SDK 34 与 SDK Build-Tools）。
2. 选择 **File → Open**，打开本目录 `D:\AssetM`。
3. 首次打开时 Android Studio 会提示缺少 Gradle Wrapper，按提示「OK / Fix」即可（或自行执行一次 `gradle wrapper`）。
4. 用 USB 连接 Android 手机并开启「开发者选项 → USB 调试」，或新建一个手机模拟器（API 24+）。
5. 点击 ▶ Run 即可安装并运行。

### 方式二：命令行
```bash
# 确保已安装 Gradle 8.9+，并配置好 ANDROID_SDK_ROOT
cd D:\AssetM
gradle wrapper        # 若缺少 gradle-wrapper.jar，先生成
./gradlew assembleDebug
```
生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

### 本地 SDK 路径
项目根目录的 `local.properties` 需包含你的 Android SDK 路径，例如：
```
sdk.dir=C\:\\Users\\<你的用户名>\\AppData\\Local\\Android\\Sdk
```
Android Studio 通常会自动生成该文件。

## 使用说明

1. 打开应用后进入「概览」页，此时总资产为 0。
2. 点击右下角 **＋** 悬浮按钮，填写资产名称、选择类别、输入金额并保存。
3. 在「资产」页查看所有资产并按类别分组管理；点击条目可编辑，点击右侧删除图标可删除。
4. 在「统计」页查看占比饼图与趋势折线图等自动生成的统计。
5. 趋势图按「天」累计：每次修改资产后，当天快照会被刷新；跨天后再次修改，便会形成第二、第三个趋势点。

## 后续可扩展方向（可选）

- 支持资产「买入价 / 现价」对比，计算收益率。
- 增加负债管理，展示净资产（资产 − 负债）。
- 支持数据导出（CSV / Excel）与本地备份恢复。
- 增加「记账流水」维度，记录资产变动原因。
