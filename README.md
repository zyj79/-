# 中文刷题（Android MVP）

基于 Android 的中文刷题应用起始项目。当前已搭建原生 Java Android 工程，不依赖 AnkiDroid 私有接口。

## 当前功能

- 单选题、多选题和判断题的练习界面
- 提交答案、显示正确答案与解析、简单答对计数
- PDF / Word 文件选择入口（使用 Android 系统文档选择器）
- 内置少量示例题，便于启动后立即体验

> 当前版本只完成文件选择入口；PDF/Word 内容解析、题目自动识别、数据库持久化、模拟考试和 AnkiDroid 同步尚未实现。导入文件不会被解析或上传。

## 构建和运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35，并使用 JDK 17。
3. 等待 Gradle 同步完成后运行 `app` 配置到模拟器或设备。

项目使用 Android Gradle Plugin 8.7.3。仓库暂不包含 Gradle Wrapper；Android Studio 可使用本机 Gradle 初始化/同步。

## 后续建议

1. 将题目模型和练习状态迁移到 Room 数据库。
2. 增加题库管理与题目编辑界面。
3. 分别实现 PDF、DOCX 文本提取，并提供导入预览和人工校对。
4. 增加考试计时、答题卡、成绩统计和错题本。
5. 评估 AnkiDroid API 的可用性后再实现卡片同步。
