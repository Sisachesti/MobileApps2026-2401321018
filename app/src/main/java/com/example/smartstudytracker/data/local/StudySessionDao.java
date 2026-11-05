package com.example.smartstudytracker.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudySessionDao {

    @Query("SELECT * FROM study_sessions ORDER BY dateTimestamp DESC")
    LiveData<List<StudySessionEntity>> getAllSessions();

    @Query("SELECT * FROM study_sessions ORDER BY dateTimestamp DESC LIMIT 5")
    LiveData<List<StudySessionEntity>> getRecentSessions();

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    StudySessionEntity getSessionById(long id);

    @Query("SELECT SUM(durationMinutes) FROM study_sessions")
    LiveData<Integer> getTotalMinutes();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSession(StudySessionEntity session);

    @Update
    void updateSession(StudySessionEntity session);

    @Delete
    void deleteSession(StudySessionEntity session);
}
