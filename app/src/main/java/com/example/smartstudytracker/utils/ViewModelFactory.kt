package com.example.smartstudytracker.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.smartstudytracker.data.repository.StudyRepository
import com.example.smartstudytracker.ui.dashboard.DashboardViewModel
import com.example.smartstudytracker.ui.sessions.SessionsViewModel
import com.example.smartstudytracker.ui.sessiondetail.SessionDetailViewModel

class ViewModelFactory(private val repository: StudyRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository) as T
            modelClass.isAssignableFrom(SessionsViewModel::class.java) -> SessionsViewModel(repository) as T
            modelClass.isAssignableFrom(SessionDetailViewModel::class.java) -> SessionDetailViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
