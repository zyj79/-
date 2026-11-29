package com.zyj79.studypractice.data

import androidx.room.Entity
import androidx.room.PrimaryKey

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
