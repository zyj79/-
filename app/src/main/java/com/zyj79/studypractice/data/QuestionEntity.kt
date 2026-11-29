package com.zyj79.studypractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val prompt: String,
    val optionsJson: String,
    val answer: String,
    val explanation: String
)

object StringListConverter {
    @TypeConverter
    @JvmStatic
    fun fromList(value: List<String>?): String = value.orEmpty().joinToString("\u001F")

    @TypeConverter
    @JvmStatic
    fun toList(value: String?): List<String> =
        value?.takeIf { it.isNotBlank() }?.split("\u001F")?.filter { it.isNotEmpty() } ?: emptyList()
}
