package com.zyj79.tiku;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions")
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String type;
    public String prompt;
    public String optionsJson;
    public String correctIndexesJson;
    public String explanation;

    public QuestionEntity(String type, String prompt, String optionsJson,
                          String correctIndexesJson, String explanation) {
        this.type = type;
        this.prompt = prompt;
        this.optionsJson = optionsJson;
        this.correctIndexesJson = correctIndexesJson;
        this.explanation = explanation;
    }
}
