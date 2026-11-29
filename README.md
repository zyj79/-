# 中文刷题（Android MVP）

基于 Android 的中文刷题应用起始项目。当前是原生 Java Android 工程。

## 当前功能

- 单选题、多选题和判断题练习
- 提交答案、显示正确答案与解析
- 使用 Room 数据库在本机持久化题目和每次答题记录
- 启动时首次初始化内置示例题；后续启动从数据库读取
- 显示累计答题数、答对数和当前题目错答次数
- 题库管理：查看题目、创建、编辑和删除
- 表单校验题干、选项数量、答案序号与题型规则
- PDF / Word 文件选择入口

> 当前版本完成了本地 Room 持久化和题库管理；PDF/Word 内容解析、题目自动识别、模拟考试和 AnkiDroid 同步尚未实现。删除题目会同时删除关联的答题记录；至少保留一道题。

## 构建和运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35 和 JDK 17。
3. 等待 Gradle 同步完成后运行 `app`。

项目使用 Android Gradle Plugin 8.7.3、Gradle 8.9 和 Room 2.6.1。首次构建需要网络下载依赖：

```bash
./gradlew assembleDebug
```

Windows：

```bat
gradlew.bat assembleDebug
```

## 后续计划

1. 实现 PDF、DOCX 文本提取及导入预览。
2. 增加考试计时、答题卡和成绩统计。
3. 评估 AnkiDroid API 后再实现卡片同步。
