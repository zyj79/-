package com.zyj79.tiku;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {QuestionEntity.class, AttemptEntity.class}, version = 1, exportSchema = false)
@TypeConverters(QuizConverters.class)
public abstract class QuizDatabase extends RoomDatabase {
    private static volatile QuizDatabase instance;

    public abstract QuizDao quizDao();

    public static QuizDatabase getInstance(android.content.Context context) {
        if (instance == null) {
            synchronized (QuizDatabase.class) {
                if (instance == null) {
                    instance = androidx.room.Room.databaseBuilder(
                            context.getApplicationContext(), QuizDatabase.class, "quiz.db").build();
                }
            }
        }
        return instance;
    }
}
