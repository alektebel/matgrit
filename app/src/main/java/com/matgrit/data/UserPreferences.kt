package com.matgrit.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserSettings(
    val testDurationSeconds: Int = 60, // Default 60 seconds
    val matrixEnabled: Boolean = true,
    val addPercent: Float = 0.40f,
    val subtractPercent: Float = 0.20f,
    val multiplyPercent: Float = 0.20f,
    val dividePercent: Float = 0.10f,
    val matrixPercent: Float = 0.10f
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val TEST_DURATION = intPreferencesKey("test_duration_seconds")
        val MATRIX_ENABLED = booleanPreferencesKey("matrix_enabled")
        val ADD_PERCENT = floatPreferencesKey("add_percent")
        val SUBTRACT_PERCENT = floatPreferencesKey("subtract_percent")
        val MULTIPLY_PERCENT = floatPreferencesKey("multiply_percent")
        val DIVIDE_PERCENT = floatPreferencesKey("divide_percent")
        val MATRIX_PERCENT = floatPreferencesKey("matrix_percent")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data
        .map { preferences ->
            UserSettings(
                testDurationSeconds = preferences[PreferencesKeys.TEST_DURATION] ?: 60,
                matrixEnabled = preferences[PreferencesKeys.MATRIX_ENABLED] ?: true,
                addPercent = preferences[PreferencesKeys.ADD_PERCENT] ?: 0.40f,
                subtractPercent = preferences[PreferencesKeys.SUBTRACT_PERCENT] ?: 0.20f,
                multiplyPercent = preferences[PreferencesKeys.MULTIPLY_PERCENT] ?: 0.20f,
                dividePercent = preferences[PreferencesKeys.DIVIDE_PERCENT] ?: 0.10f,
                matrixPercent = preferences[PreferencesKeys.MATRIX_PERCENT] ?: 0.10f
            )
        }

    suspend fun updateTestDuration(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEST_DURATION] = seconds.coerceIn(30, 300)
        }
    }

    suspend fun updateMatrixEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MATRIX_ENABLED] = enabled
        }
    }

    suspend fun updateOperationPercents(
        add: Float,
        subtract: Float,
        multiply: Float,
        divide: Float,
        matrix: Float
    ) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ADD_PERCENT] = add
            preferences[PreferencesKeys.SUBTRACT_PERCENT] = subtract
            preferences[PreferencesKeys.MULTIPLY_PERCENT] = multiply
            preferences[PreferencesKeys.DIVIDE_PERCENT] = divide
            preferences[PreferencesKeys.MATRIX_PERCENT] = matrix
        }
    }
}
