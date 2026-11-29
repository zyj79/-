# 中文刷题（Android MVP）

基于 Android 的中文刷题应用起始项目。当前是原生 Java Android 工程，暂不依赖 AnkiDroid 私有接口。

## 当前功能

- 单选题、多选题和判断题练习
- 提交答案、显示正确答案与解析、答对计数
- 独立的 `Question` 题目模型
- PDF / Word 文件选择入口
- 内置示例题

> 当前版本只完成文件选择入口；PDF/Word 内容解析、题目自动识别、题库持久化、模拟考试和 AnkiDroid 同步尚未实现。

## 构建和运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35 和 JDK 17。
3. 等待 Gradle 同步完成后运行 `app`。

项目使用 Android Gradle Plugin 8.7.3 和 Gradle 8.9。首次运行可执行：

```bash
./gradlew assembleDebug
```

在 Windows 上可使用：

```bat
gradlew.bat assembleDebug
```

## 下一步

1. 使用 Room 持久化题库、练习记录和错题本。
2. 增加题库管理与题目编辑界面。
3. 实现 PDF、DOCX 文本提取及导入预览。
4. 增加考试计时、答题卡和成绩统计。
5. 评估 AnkiDroid API 后再实现卡片同步。
