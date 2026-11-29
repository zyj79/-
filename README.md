# 中文刷题（Android MVP）

基于 Android 的原生 Java 刷题应用。

## 当前功能

- 单选题、多选题和判断题练习
- 使用 Room 在本机保存题库、答题记录和错题统计
- 题库管理：查看、新增、编辑和删除题目
- 从 TXT、可搜索文本 PDF、DOCX 导入题目
- 导入前预览识别结果，可取消不需要的题目后保存到本地题库

### 导入文本格式

每道题以数字加点号/顿号开头；选项使用 A-H；答案写选项字母。答案行必填，解析可选：

```text
1. Android 中负责显示界面的组件是什么？
A. Activity
B. Service
C. CSS Selector
答案：A
解析：Activity 通常负责可交互界面。

2、以下哪些是 Android 组件？
A、Activity
B、Service
C、BroadcastReceiver
D、CSS
答案：A、B、C
```

支持 `.txt`、`.pdf`、`.docx`。PDF 仅支持含可提取文本的文件；扫描版 PDF/OCR、旧版 `.doc` 暂不支持。文件上限为 20 MB。导入在设备本地处理，不会上传文件。

## 构建与运行

1. 使用 Android Studio 打开仓库根目录。
2. 安装 Android SDK Platform 35 和 JDK 17。
3. 等待 Gradle 同步后运行 `app`。

项目使用 Android Gradle Plugin 8.7.3、Gradle 8.9、Room 2.6.1 和 PDFBox-Android。

```bash
./gradlew assembleDebug
```

## 后续计划

1. 增加考试计时、答题卡和成绩统计。
2. 评估 AnkiDroid API 后再实现卡片同步。
