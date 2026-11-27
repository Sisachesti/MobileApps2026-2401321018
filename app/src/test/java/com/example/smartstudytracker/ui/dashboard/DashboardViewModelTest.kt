package com.example.smartstudytracker.ui.dashboard

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.MutableLiveData
import com.example.smartstudytracker.data.local.StudySessionDao
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.data.repository.StudyRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class DashboardViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun dashboardViewModel_exposesRecentSessionsAndTotalMinutes() {
        val fakeRecentSessions = MutableLiveData<List<StudySessionEntity>>(
            listOf(StudySessionEntity(1L, "Math", 60, 1000L, "Notes", ""))
        )
        val fakeTotalMinutes = MutableLiveData<Int?>(60)

        val fakeDao = object : StudySessionDao {
            override fun getAllSessions() = MutableLiveData<List<StudySessionEntity>>()
            override fun getRecentSessions() = fakeRecentSessions
            override fun getSessionById(id: Long) = null
            override fun getTotalMinutes() = fakeTotalMinutes
            override fun insertSession(session: StudySessionEntity?) {}
            override fun updateSession(session: StudySessionEntity?) {}
            override fun deleteSession(session: StudySessionEntity?) {}
        }

        val repository = StudyRepository(fakeDao)
        val viewModel = DashboardViewModel(repository)

        assertNotNull(viewModel.recentSessions)
        assertNotNull(viewModel.totalMinutes)

        assertEquals(1, viewModel.recentSessions.value?.size)
        assertEquals("Math", viewModel.recentSessions.value?.first()?.subject)
        assertEquals(60, viewModel.totalMinutes.value)
    }
}
