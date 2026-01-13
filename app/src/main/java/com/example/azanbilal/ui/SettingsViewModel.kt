package com.example.azanbilal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.azanbilal.data.model.AdhanSource
import com.example.azanbilal.data.model.AdhanType
import com.example.azanbilal.data.repository.AdhanSettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = AdhanSettingsRepository(application)

    // استهلاك الإعدادات كـ StateFlow لضمان تحديث الواجهة فوراً
    val settings = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = com.example.azanbilal.data.model.AdhanSettings()
    )

    fun updateSource(source: AdhanSource) {
        viewModelScope.launch {
            repository.updateSource(source)
        }
    }

    fun updateType(type: AdhanType) {
        viewModelScope.launch {
            repository.updateType(type)
        }
    }
}
