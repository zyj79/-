package com.zyj79.studypractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class QuestionType(val label: String) {
    SINGLE("单选题"), MULTIPLE("多选题"), TRUE_FALSE("判断题")
}

private data class Question(
    val id: Int,
    val type: QuestionType,
    val prompt: String,
    val options: List<String>,
    val answer: String,
    val explanation: String
)

private val sampleQuestions = listOf(
    Question(1, QuestionType.SINGLE, "下列哪种数据结构遵循先进先出（FIFO）原则？", listOf("A. 栈", "B. 队列", "C. 二叉树", "D. 图"), "B. 队列", "队列从队尾入队、队头出队，符合先进先出。"),
    Question(2, QuestionType.MULTIPLE, "以下哪些属于 Kotlin 的空安全语法？", listOf("A. ?.", "B. !!", "C. ?: ", "D. <>"), "A、B、C", "?. 是安全调用，!! 断言非空，?: 提供 Elvis 默认值。"),
    Question(3, QuestionType.TRUE_FALSE, "Android 应用的 Activity 一定只有一个生命周期实例。", emptyList(), "错误", "Activity 会根据配置变更、任务栈等情况创建多个实例。"),
    Question(4, QuestionType.SINGLE, "Jetpack Compose 中用于描述可组合界面的注解是？", listOf("A. @Composable", "B. @Component", "C. @Layout", "D. @View"), "A. @Composable", "@Composable 标记可以参与 Compose UI 构建的函数。"),
    Question(5, QuestionType.MULTIPLE, "以下哪些是常见的 Android 本地数据存储方案？", listOf("A. DataStore", "B. Room", "C. SharedPreferences", "D. Canvas"), "A、B、C", "DataStore、Room 和 SharedPreferences 都可用于本地数据存储。"),
    Question(6, QuestionType.TRUE_FALSE, "Compose UI 通过状态驱动界面更新。", emptyList(), "正确", "状态变化会触发相关可组合函数重新组合。")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudyPracticeApp() }
    }
}

@Composable
private fun StudyPracticeApp() {
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF315EFB), secondary = Color(0xFF5C6BC0))) {
        var search by remember { mutableStateOf("") }
        var selectedType by remember { mutableStateOf<QuestionType?>(null) }
        var revealed by remember { mutableStateOf(setOf<Int>()) }

        val visibleQuestions = sampleQuestions.filter { question ->
            (selectedType == null || question.type == selectedType) &&
                (search.isBlank() || question.prompt.contains(search.trim(), ignoreCase = true))
        }

        Scaffold(containerColor = Color(0xFFF6F7FB)) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                Text("刷题小站", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF172033))
                Text("把知识点练熟，把进步看见。", color = Color(0xFF6B7280), fontSize = 14.sp)
                SummaryCard()
                SearchBox(value = search, onValueChange = { search = it })
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = selectedType == null, onClick = { selectedType = null }, label = { Text("全部") })
                    QuestionType.values().forEach { type ->
                        FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type.label) })
                    }
                }
                Text("题库 · ${visibleQuestions.size} 题", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Color(0xFF172033))
                if (visibleQuestions.isEmpty()) {
                    Text("没有找到匹配的题目，试试其他关键词。", color = Color(0xFF6B7280), modifier = Modifier.padding(vertical = 24.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(visibleQuestions, key = { it.id }) { question ->
                            QuestionCard(
                                question = question,
                                answerVisible = question.id in revealed,
                                onToggleAnswer = {
                                    revealed = if (question.id in revealed) revealed - question.id else revealed + question.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF315EFB))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("今日继续学习", color = Color.White.copy(alpha = 0.82f), fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                Text("每天进步一点点", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            Text("✦", color = Color.White, fontSize = 32.sp)
        }
    }
}

@Composable
private fun SearchBox(value: String, onValueChange: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = Color.White, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⌕", color = Color(0xFF6B7280), fontSize = 22.sp)
            Spacer(Modifier.padding(horizontal = 4.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF172033)),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) Text("搜索题目关键词", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    innerTextField()
                }
            )
        }
    }
}

@Composable
private fun QuestionCard(question: Question, answerVisible: Boolean, onToggleAnswer: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(question.type.label, color = Color(0xFF315EFB), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(question.prompt, color = Color(0xFF172033), fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp)
            question.options.forEach { option ->
                Text(option, color = Color(0xFF4B5563), fontSize = 14.sp, lineHeight = 20.sp)
            }
            if (answerVisible) {
                Surface(color = Color(0xFFF0F4FF), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("答案：${question.answer}", color = Color(0xFF2449C6), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(question.explanation, color = Color(0xFF4B5563), fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
            TextButton(onClick = onToggleAnswer, contentPadding = PaddingValues(0.dp)) {
                Text(if (answerVisible) "收起解析" else "查看答案与解析")
            }
        }
    }
}
