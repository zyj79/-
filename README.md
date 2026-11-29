# 刷题小站

基于 Jetpack Compose 的中文 Android 刷题应用原型。第一阶段提供题库浏览、关键词搜索、题型筛选，以及答案和解析查看；当前示例题目保存在内存中，尚未接入持久化或文档导入。

## 运行

使用 Android Studio 打开仓库根目录，安装 Android SDK 35，并同步 Gradle。应用最低支持 Android 7.0（API 24）。

## 第一阶段范围

- Jetpack Compose 单 Activity 应用骨架
- 单选题、多选题、判断题示例题库
- 题目关键词搜索和题型筛选
- 答案/解析展开与收起

后续可在此基础上接入 Room 持久化、题目编辑、PDF/Word 导入和模拟考试。
