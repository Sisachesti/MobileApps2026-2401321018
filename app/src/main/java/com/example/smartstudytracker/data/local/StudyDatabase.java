package com.example.smartstudytracker.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {StudySessionEntity.class}, version = 2, exportSchema = false)
public abstract class StudyDatabase extends RoomDatabase {

    public abstract StudySessionDao studySessionDao();

    private static volatile StudyDatabase INSTANCE;

    public static StudyDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (StudyDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            StudyDatabase.class,
                            "study_tracker_db"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
