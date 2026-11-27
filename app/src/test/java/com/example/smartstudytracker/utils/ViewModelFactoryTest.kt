package com.example.smartstudytracker.utils

import androidx.lifecycle.ViewModel
import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.data.repository.StudyRepository
import com.example.smartstudytracker.ui.dashboard.DashboardViewModel
import com.example.smartstudytracker.ui.sessiondetail.SessionDetailViewModel
import com.example.smartstudytracker.ui.sessions.SessionsViewModel
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ViewModelFactoryTest {

    private lateinit var factory: ViewModelFactory

    @Before
    fun setUp() {
        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = androidx.lifecycle.MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = androidx.lifecycle.MutableLiveData<List<StudySessionEntity>>()
            override fun getSessionById(id: Long) = null
            override fun getTotalMinutes() = androidx.lifecycle.MutableLiveData<Int>()
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {}
        }
        val repository = StudyRepository(fakeDao)
        factory = ViewModelFactory(repository)
    }

    @Test
    fun create_dashboardViewModel_returnsDashboardViewModel() {
        val vm = factory.create(DashboardViewModel::class.java)
        assertNotNull(vm)
        assertTrue(vm is DashboardViewModel)
    }

    @Test
    fun create_sessionsViewModel_returnsSessionsViewModel() {
        val vm = factory.create(SessionsViewModel::class.java)
        assertNotNull(vm)
        assertTrue(vm is SessionsViewModel)
    }

    @Test
    fun create_sessionDetailViewModel_returnsSessionDetailViewModel() {
        val vm = factory.create(SessionDetailViewModel::class.java)
        assertNotNull(vm)
        assertTrue(vm is SessionDetailViewModel)
    }

    @Test(expected = IllegalArgumentException::class)
    fun create_unknownViewModel_throwsIllegalArgumentException() {
        class UnknownViewModel : ViewModel()
        factory.create(UnknownViewModel::class.java)
    }
}
