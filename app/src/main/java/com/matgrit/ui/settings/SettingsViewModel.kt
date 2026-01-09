package com.matgrit.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matgrit.data.UserPreferencesRepository
import com.matgrit.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = preferencesRepository.userSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    fun updateTestDuration(seconds: Int) {
        viewModelScope.launch {
            preferencesRepository.updateTestDuration(seconds)
        }
    }

    fun updateMatrixEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateMatrixEnabled(enabled)
        }
    }

    fun updateOperationPercents(
        add: Float,
        subtract: Float,
        multiply: Float,
        divide: Float,
        matrix: Float
    ) {
        viewModelScope.launch {
            // Normalize to ensure they sum to 1.0
            val total = add + subtract + multiply + divide + matrix
            if (total > 0) {
                preferencesRepository.updateOperationPercents(
                    add = add / total,
                    subtract = subtract / total,
                    multiply = multiply / total,
                    divide = divide / total,
                    matrix = matrix / total
                )
            }
        }
    }
}
