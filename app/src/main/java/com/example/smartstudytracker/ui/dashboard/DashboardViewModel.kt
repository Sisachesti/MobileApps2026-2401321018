package com.example.smartstudytracker.ui.dashboard

import androidx.lifecycle.ViewModel
import com.example.smartstudytracker.data.repository.StudyRepository

class DashboardViewModel(repository: StudyRepository) : ViewModel() {
    val recentSessions = repository.recentSessions
    val totalMinutes = repository.totalMinutes
}
