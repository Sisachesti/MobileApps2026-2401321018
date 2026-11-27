package com.example.smartstudytracker.ui.sessiondetail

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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionDetailViewModelTest {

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
    fun loadSession_invalidId_doesNotLoadSession() {
        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getSessionById(id: Long) = StudySessionEntity(id, "Math", 60, 1000L, "", "")
            override fun getTotalMinutes() = MutableLiveData<Int>()
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {}
        }

        val repository = StudyRepository(fakeDao, testDispatcher)
        val viewModel = SessionDetailViewModel(repository)

        viewModel.loadSession(0L)
        assertNull(viewModel.session.value)

        viewModel.loadSession(-1L)
        assertNull(viewModel.session.value)
    }

    @Test
    fun loadSession_validId_loadsSession() {
        val existingSession = StudySessionEntity(5L, "Chemistry", 90, 2000L, "Notes", "uri")
        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getSessionById(id: Long) = if (id == 5L) existingSession else null
            override fun getTotalMinutes() = MutableLiveData<Int>()
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {}
        }

        val repository = StudyRepository(fakeDao, testDispatcher)
        val viewModel = SessionDetailViewModel(repository)

        viewModel.loadSession(5L)
        assertEquals("Chemistry", viewModel.session.value?.subject)
        assertEquals(90, viewModel.session.value?.durationMinutes)
    }

    @Test
    fun saveSessionWithPhoto_newSession_insertsAndSignalsSuccess() {
        var insertedSession: StudySessionEntity? = null
        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getSessionById(id: Long) = null
            override fun getTotalMinutes() = MutableLiveData<Int>()
            override fun insertSession(session: StudySessionEntity?) {
                insertedSession = session
            }
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {}
        }

        val repository = StudyRepository(fakeDao, testDispatcher)
        val viewModel = SessionDetailViewModel(repository)

        viewModel.saveSessionWithPhoto(0L, "Physics", 120, 5000L, "Lab notes", "file:///photo.jpg")

        assertTrue(viewModel.saveSuccess.value == true)
        assertEquals("Physics", insertedSession?.subject)
        assertEquals(120, insertedSession?.durationMinutes)
        assertEquals("file:///photo.jpg", insertedSession?.photoUri)
    }

    @Test
    fun saveSessionWithPhoto_existingSession_updatesAndSignalsSuccess() {
        var updatedSession: StudySessionEntity? = null
        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getSessionById(id: Long) = null
            override fun getTotalMinutes() = MutableLiveData<Int>()
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {
                updatedSession = session
            }
            override fun deleteSession(session: StudySessionEntity?) {}
        }

        val repository = StudyRepository(fakeDao, testDispatcher)
        val viewModel = SessionDetailViewModel(repository)

        viewModel.saveSessionWithPhoto(10L, "Literature", 45, 6000L, "Poetry", "")

        assertTrue(viewModel.saveSuccess.value == true)
        assertEquals(10L, updatedSession?.id)
        assertEquals("Literature", updatedSession?.subject)
    }
}
