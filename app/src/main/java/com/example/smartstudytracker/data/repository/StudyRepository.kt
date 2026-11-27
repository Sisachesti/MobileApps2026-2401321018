package com.example.smartstudytracker.data.repository

import androidx.lifecycle.LiveData
import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudyRepository(
    private val dao: StudySessionDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    val allSessions: LiveData<List<StudySessionEntity>> = dao.allSessions
    val recentSessions: LiveData<List<StudySessionEntity>> = dao.recentSessions
    @Suppress("UNCHECKED_CAST")
    val totalMinutes: LiveData<Int?> = dao.totalMinutes as LiveData<Int?>

    suspend fun getSessionById(id: Long): StudySessionEntity? = withContext(ioDispatcher) {
        dao.getSessionById(id)
    }

    suspend fun insertSession(session: StudySessionEntity) = withContext(ioDispatcher) {
        dao.insertSession(session)
    }

    suspend fun updateSession(session: StudySessionEntity) = withContext(ioDispatcher) {
        dao.updateSession(session)
    }

    suspend fun deleteSession(session: StudySessionEntity) = withContext(ioDispatcher) {
        dao.deleteSession(session)
    }
}
