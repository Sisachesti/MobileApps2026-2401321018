package com.example.smartstudytracker.data.repository

import androidx.lifecycle.LiveData
import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudyRepository(private val dao: StudySessionDao) {
    val allSessions: LiveData<List<StudySessionEntity>> = dao.allSessions
    val recentSessions: LiveData<List<StudySessionEntity>> = dao.recentSessions
    @Suppress("UNCHECKED_CAST")
    val totalMinutes: LiveData<Int?> = dao.totalMinutes as LiveData<Int?>

    suspend fun getSessionById(id: Long): StudySessionEntity? = withContext(Dispatchers.IO) {
        dao.getSessionById(id)
    }

    suspend fun insertSession(session: StudySessionEntity) = withContext(Dispatchers.IO) {
        dao.insertSession(session)
    }

    suspend fun updateSession(session: StudySessionEntity) = withContext(Dispatchers.IO) {
        dao.updateSession(session)
    }

    suspend fun deleteSession(session: StudySessionEntity) = withContext(Dispatchers.IO) {
        dao.deleteSession(session)
    }
}
