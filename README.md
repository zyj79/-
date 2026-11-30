# 刷题小站

基于 Android 原生界面与 Room 的中文刷题应用。

## 当前功能

- 日常单选、多选和判断题练习
- 使用 Room 在本机保存题库、答题记录和错题统计
- 学科管理：新增、查看及删除自定义学科；删除学科时题目自动转入“未分类”
- 题库管理：查看、新增、编辑和删除题目，并为题目选择学科
- 练习支持学科与题型组合筛选
- 从 TXT、可搜索文本 PDF、DOCX 导入题目，并在导入前预览、选择目标学科
- 模拟考试：随机抽题、设置题数和限时、答题卡跳转、未答提醒、超时自动交卷
- 考试结果统计正确/错误/未作答数量和正确率，并支持逐题复盘
- 数据库从版本 1 自动迁移至版本 2，旧题目归入“未分类”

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
