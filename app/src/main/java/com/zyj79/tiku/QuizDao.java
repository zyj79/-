package com.zyj79.tiku;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface QuizDao {
    @Query("SELECT * FROM questions ORDER BY id ASC")
    List<QuestionEntity> getAllQuestions();

    @Query("SELECT * FROM questions ORDER BY RANDOM() LIMIT :limit")
    List<QuestionEntity> getRandomQuestions(int limit);

    @Query("SELECT COUNT(*) FROM questions")
    int getQuestionCount();

    @Insert
    void insertQuestions(List<QuestionEntity> questions);

    @Insert
    long insertQuestion(QuestionEntity question);

    @Update
    void updateQuestion(QuestionEntity question);

    @Delete
    void deleteQuestion(QuestionEntity question);

    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
    List<SubjectEntity> getAllSubjects();

    @Insert
    long insertSubject(SubjectEntity subject);

    @Insert
    void insertSubjects(List<SubjectEntity> subjects);

    @Query("DELETE FROM subjects WHERE id = :id")
    void deleteSubjectById(long id);

    @Query("UPDATE questions SET subject = '未分类' WHERE subject = :subject")
    void moveQuestionsToUnclassified(String subject);

    @Query("SELECT COUNT(*) FROM questions WHERE subject = :subject")
    int getQuestionCountForSubject(String subject);

    @Insert
    void insertAttempt(AttemptEntity attempt);

    @Query("SELECT COUNT(*) FROM answer_attempts")
    int getAttemptCount();

    @Query("SELECT COUNT(*) FROM answer_attempts WHERE correct = 1")
    int getCorrectAttemptCount();

    @Query("SELECT COUNT(*) FROM answer_attempts WHERE questionId = :questionId AND correct = 0")
    long getMistakeCount(long questionId);
}
