package com.example.smartstudytracker.ui.sessions

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.data.repository.StudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionsViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun deleteSession_callsRepositoryDelete() {
        var deleteCalled = false
        val deletedEntities = mutableListOf<StudySessionEntity>()

        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>(emptyList())
            override fun getRecentSessions() = MutableLiveData<List<StudySessionEntity>>(emptyList())
            override fun getSessionById(id: Long) = null
            override fun getTotalMinutes() = MutableLiveData<Int>(0)
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {
                deleteCalled = true
                if (session != null) deletedEntities.add(session)
            }
        }

        val repository = StudyRepository(fakeDao, testDispatcher)
        val viewModel = SessionsViewModel(repository)

        val entityToDelete = StudySessionEntity(1L, "Biology", 45, 1000L, "Notes", "")
        viewModel.deleteSession(entityToDelete)

        assertTrue(deleteCalled)
        assertEquals(1, deletedEntities.size)
        assertEquals("Biology", deletedEntities.first().subject)
    }
}
