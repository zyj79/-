package com.zyj79.tiku;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions")
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String type;
    @NonNull
    @ColumnInfo(defaultValue = "'未分类'")
    public String subject;
    @NonNull
    public String prompt;
    @NonNull
    public String optionsJson;
    @NonNull
    public String correctIndexesJson;
    @NonNull
    public String explanation;

    public QuestionEntity(String type, String subject, String prompt, String optionsJson,
                          String correctIndexesJson, String explanation) {
        this.type = type;
        this.subject = subject == null || subject.trim().isEmpty() ? "未分类" : subject.trim();
        this.prompt = prompt;
        this.optionsJson = optionsJson;
        this.correctIndexesJson = correctIndexesJson;
        this.explanation = explanation;
    }

    /** Keeps older call sites and imported question formats source-compatible. */
    public QuestionEntity(String type, String prompt, String optionsJson,
                          String correctIndexesJson, String explanation) {
        this(type, "未分类", prompt, optionsJson, correctIndexesJson, explanation);
    }
}
