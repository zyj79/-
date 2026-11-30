package com.zyj79.tiku;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {QuestionEntity.class, AttemptEntity.class, SubjectEntity.class}, version = 2, exportSchema = false)
@TypeConverters(QuizConverters.class)
public abstract class QuizDatabase extends RoomDatabase {
    private static volatile QuizDatabase instance;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE questions ADD COLUMN subject TEXT NOT NULL DEFAULT '未分类'");
            database.execSQL("CREATE TABLE IF NOT EXISTS subjects (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)");
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_subjects_name ON subjects(name)");
            database.execSQL("INSERT OR IGNORE INTO subjects(name) VALUES ('未分类')");
        }
    };

    public abstract QuizDao quizDao();

    public static QuizDatabase getInstance(android.content.Context context) {
        if (instance == null) {
            synchronized (QuizDatabase.class) {
                if (instance == null) {
                    instance = androidx.room.Room.databaseBuilder(
                            context.getApplicationContext(), QuizDatabase.class, "quiz.db")
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return instance;
    }
}
