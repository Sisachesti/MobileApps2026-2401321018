package com.example.smartstudytracker.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "study_sessions")
public class StudySessionEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String subject;
    private int durationMinutes;
    private long dateTimestamp;
    private String notes;
    private String photoUri;

    public StudySessionEntity(long id, String subject, int durationMinutes, long dateTimestamp, String notes, String photoUri) {
        this.id = id;
        this.subject = subject;
        this.durationMinutes = durationMinutes;
        this.dateTimestamp = dateTimestamp;
        this.notes = notes != null ? notes : "";
        this.photoUri = photoUri != null ? photoUri : "";
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public long getDateTimestamp() {
        return dateTimestamp;
    }

    public void setDateTimestamp(long dateTimestamp) {
        this.dateTimestamp = dateTimestamp;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public void setPhotoUri(String photoUri) {
        this.photoUri = photoUri;
    }
}
