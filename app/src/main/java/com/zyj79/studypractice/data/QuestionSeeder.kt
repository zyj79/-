package com.zyj79.studypractice.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object QuestionSeeder {
    suspend fun seedIfEmpty(database: StudyDatabase) = withContext(Dispatchers.IO) {
        val dao = database.questionDao()
        if (dao.count() == 0) {
            dao.insertAll(
                listOf(
                    QuestionEntity(type = "SINGLE", prompt = "下列哪种数据结构遵循先进先出（FIFO）原则？", optionsJson = "A. 栈\u001FB. 队列\u001FC. 二叉树\u001FD. 图", answer = "B. 队列", explanation = "队列从队尾入队、队头出队，符合先进先出。"),
                    QuestionEntity(type = "MULTIPLE", prompt = "以下哪些属于 Kotlin 的空安全语法？", optionsJson = "A. ?.\u001FB. !!\u001FC. ?: \u001FD. <>", answer = "A、B、C", explanation = "?. 是安全调用，!! 断言非空，?: 提供 Elvis 默认值。"),
                    QuestionEntity(type = "TRUE_FALSE", prompt = "Android 应用的 Activity 一定只有一个生命周期实例。", optionsJson = "", answer = "错误", explanation = "Activity 会根据配置变更、任务栈等情况创建多个实例。"),
                    QuestionEntity(type = "SINGLE", prompt = "Jetpack Compose 中用于描述可组合界面的注解是？", optionsJson = "A. @Composable\u001FB. @Component\u001FC. @Layout\u001FD. @View", answer = "A. @Composable", explanation = "@Composable 标记可以参与 Compose UI 构建的函数。"),
                    QuestionEntity(type = "MULTIPLE", prompt = "以下哪些是常见的 Android 本地数据存储方案？", optionsJson = "A. DataStore\u001FB. Room\u001FC. SharedPreferences\u001FD. Canvas", answer = "A、B、C", explanation = "DataStore、Room 和 SharedPreferences 都可用于本地数据存储。"),
                    QuestionEntity(type = "TRUE_FALSE", prompt = "Compose UI 通过状态驱动界面更新。", optionsJson = "", answer = "正确", explanation = "状态变化会触发相关可组合函数重新组合。")
                )
            )
        }
    }
}
