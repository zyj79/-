# 中文刷题（Android MVP）

基于 Android 的中文刷题应用起始项目。当前是原生 Java Android 工程。

## 当前功能

- 单选题、多选题和判断题练习
- 提交答案、显示正确答案与解析
- 使用 Room 持久化题目和答题记录
- 显示累计答题数、答对数和错题次数
- 题库管理：查看、新增、编辑和删除题目
- 表单校验题干、选项数量、答案序号与题型规则
- PDF / Word 文件选择入口

> PDF/Word 内容解析、题目自动识别、模拟考试和 AnkiDroid 同步尚未实现。删除题目会同时删除关联答题记录，并至少保留一道题。

## 构建与运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35 和 JDK 17。
3. 等待 Gradle 同步后运行 `app`。

项目使用 Android Gradle Plugin 8.7.3、Gradle 8.9 和 Room 2.6.1。

```bash
./gradlew assembleDebug
```

## 后续计划

1. 实现 PDF、DOCX 文本提取及导入预览。
2. 增加考试计时、答题卡和成绩统计。
3. 评估 AnkiDroid API 后再实现卡片同步。
