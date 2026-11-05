package com.example.smartstudytracker.ui.sessiondetail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstudytracker.data.local.StudySessionEntity
import com.example.smartstudytracker.data.repository.StudyRepository
import kotlinx.coroutines.launch

class SessionDetailViewModel(private val repository: StudyRepository) : ViewModel() {

    private val _session = MutableLiveData<StudySessionEntity?>()
    val session: LiveData<StudySessionEntity?> = _session

    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    fun loadSession(id: Long) {
        if (id <= 0) return
        viewModelScope.launch {
            _session.value = repository.getSessionById(id)
        }
    }

    fun saveSession(id: Long, subject: String, minutes: Int, notes: String) {
        saveSessionWithTimestamp(id, subject, minutes, System.currentTimeMillis(), notes)
    }

    fun saveSessionWithTimestamp(id: Long, subject: String, minutes: Int, timestamp: Long, notes: String) {
        viewModelScope.launch {
            val entityId = if (id > 0) id else 0L
            val entity = StudySessionEntity(entityId, subject, minutes, timestamp, notes)

            if (id > 0) {
                repository.updateSession(entity)
            } else {
                repository.insertSession(entity)
            }
            _saveSuccess.value = true
        }
    }
}
