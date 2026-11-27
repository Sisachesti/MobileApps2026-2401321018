package com.example.smartstudytracker.data.repository

import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudyRepositoryTest {

    private lateinit var fakeDao: FakeStudySessionDao
    private lateinit var repository: StudyRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        fakeDao = FakeStudySessionDao()
        repository = StudyRepository(fakeDao, testDispatcher)
    }

    @Test
    fun insertSession_and_getSessionById_success() = runTest(testDispatcher) {
        val entity = StudySessionEntity(1L, "History", 60, System.currentTimeMillis(), "WW2 notes", "")
        repository.insertSession(entity)

        val retrieved = repository.getSessionById(1L)
        assertNotNull(retrieved)
        assertEquals("History", retrieved?.subject)
    }

    @Test
    fun deleteSession_removesSession() = runTest(testDispatcher) {
        val entity = StudySessionEntity(1L, "Biology", 45, System.currentTimeMillis(), "Cells", "")
        repository.insertSession(entity)
        repository.deleteSession(entity)

        val retrieved = repository.getSessionById(1L)
        assertEquals(null, retrieved)
    }
}

private class FakeStudySessionDao : StudySessionDao {
    private val sessions = mutableListOf<StudySessionEntity>()

    override fun getAllSessions() = androidx.lifecycle.MutableLiveData(sessions.toList())
    override fun getRecentSessions() = androidx.lifecycle.MutableLiveData(sessions.take(5))
    override fun getSessionById(id: Long): StudySessionEntity? = sessions.find { it.id == id }
    override fun getTotalMinutes() = androidx.lifecycle.MutableLiveData(sessions.sumOf { it.durationMinutes })

    override fun insertSession(session: StudySessionEntity) {
        sessions.removeAll { it.id == session.id }
        sessions.add(session)
    }

    override fun updateSession(session: StudySessionEntity) {
        insertSession(session)
    }

    override fun deleteSession(session: StudySessionEntity) {
        sessions.removeAll { it.id == session.id }
    }
}
