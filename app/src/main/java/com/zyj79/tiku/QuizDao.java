package com.zyj79.tiku;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface QuizDao {
    @Query("SELECT * FROM questions ORDER BY id ASC")
    List<QuestionEntity> getAllQuestions();

    @Insert
    void insertQuestions(List<QuestionEntity> questions);

    @Insert
    void insertAttempt(AttemptEntity attempt);

    @Query("SELECT COUNT(*) FROM answer_attempts")
    int getAttemptCount();

    @Query("SELECT COUNT(*) FROM answer_attempts WHERE correct = 1")
    int getCorrectAttemptCount();

    @Query("SELECT COUNT(*) FROM answer_attempts WHERE questionId = :questionId AND correct = 0")
    int getMistakeCount(long questionId);
}
