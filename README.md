# 刷题小站

基于 Jetpack Compose 和 Room 的中文 Android 刷题应用原型。

第一阶段提供题库浏览、关键词搜索、题型筛选和答案解析展示。
第二阶段将首次启动时自动初始化示例题目并通过 Room 持久化，题目由数据库 Flow 观察并实时刷新。

## 运行

使用 Android Studio 打开仓库根目录，安装 Android SDK 35，并同步 Gradle。应用最低支持 Android 7.0（API 24）。首次运行会在本地 SQLite 数据库中创建题库。

## 当前范围

- Jetpack Compose 单 Activity 应用
- Room 实体、DAO 和数据库
- 首次启动自动初始化示例题目
- 搜索、题型筛选、答案/解析展示
- 本地持久化，不包含题目编辑、文档导入或考试流程
