package com.example.smartstudytracker.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.data.repository.StudyRepository
import kotlinx.coroutines.launch

class SessionsViewModel(private val repository: StudyRepository) : ViewModel() {
    val allSessions = repository.allSessions

    fun deleteSession(session: StudySessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }
}
