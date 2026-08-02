package com.example.battery

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.flowOf

class BatteryViewModel(application: Application) : AndroidViewModel(application) {
    private val batteryDao = BatteryDatabase.getDatabase(application).batteryDao()

    val allSessions: StateFlow<List<Long>> = batteryDao.getAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSessionId = MutableStateFlow<Long?>(null)
    val selectedSessionId: StateFlow<Long?> = _selectedSessionId.asStateFlow()

    val currentSessionLogs: StateFlow<List<BatteryLog>> = _selectedSessionId.flatMapLatest { sessionId ->
        if (sessionId != null) {
            batteryDao.getLogsForSession(sessionId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSession(sessionId: Long) {
        _selectedSessionId.value = sessionId
    }

    fun startNewSession(sessionId: Long) {
        _selectedSessionId.value = sessionId
    }
}
