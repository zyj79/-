package com.zyj79.tiku;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "answer_attempts",
        foreignKeys = @ForeignKey(entity = QuestionEntity.class,
                parentColumns = "id", childColumns = "questionId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("questionId"), @Index("answeredAt")})
public class AttemptEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long questionId;
    public String selectedIndexesJson;
    public boolean correct;
    public long answeredAt;

    public AttemptEntity(long questionId, String selectedIndexesJson, boolean correct, long answeredAt) {
        this.questionId = questionId;
        this.selectedIndexesJson = selectedIndexesJson;
        this.correct = correct;
        this.answeredAt = answeredAt;
    }
}
