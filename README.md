feature/stage-one-question-bank
# 刷题小站

基于 Jetpack Compose 和 Room 的中文 Android 刷题应用原型。

第一阶段提供题库浏览、关键词搜索、题型筛选和答案解析展示。
第二阶段通过 Room 持久化题目，并在首次启动时自动初始化示例数据。

## 验证

在 Android Studio 中运行以下 Gradle task：

```shell
./gradlew :app:assembleDebug
```

首次运行会在本地 SQLite 数据库中创建题库；关闭并重新打开应用后，数据仍保留。

## 当前范围

- Jetpack Compose 单 Activity 应用
- Room 实体、DAO 和数据库
- 首次启动自动初始化示例题目
- 搜索、题型筛选、答案/解析展示
- 本地持久化，不包含题目编辑、文档导入或考试流程

# 中文刷题（Android MVP）

基于 Android 的原生 Java 刷题应用。

## 当前功能

- 日常单选、多选和判断题练习
- 使用 Room 在本机保存题库、答题记录和错题统计
- 题库管理：查看、新增、编辑和删除题目
- 从 TXT、可搜索文本 PDF、DOCX 导入题目，并在导入前预览
- 模拟考试：随机抽题、设置题数和限时、答题卡跳转、未答提醒、超时自动交卷
- 考试结果统计正确/错误/未作答数量和正确率，并支持逐题复盘

## 导入文本格式

每道题以数字加点号/顿号开头；选项使用 A-H；答案写选项字母。答案行必填，解析可选：

```text
1. Android 中负责显示界面的组件是什么？
A. Activity
B. Service
C. CSS Selector
答案：A
解析：Activity 通常负责可交互界面。
```

支持 `.txt`、可搜索文本 `.pdf` 和 `.docx`。扫描版 PDF/OCR、旧版 `.doc` 暂不支持；文件上限为 20 MB。导入在设备本地处理，不会上传文件。

## 构建与运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35 和 JDK 17。
3. 等待 Gradle 同步后运行 `app`。

项目使用 Android Gradle Plugin 8.7.3、Gradle 8.9、Room 2.6.1 和 PDFBox-Android。

```bash
./gradlew assembleDebug
```
main
