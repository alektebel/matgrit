package com.matgrit.data.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "test_sessions",
    indices = [Index(value = ["timestamp"])]
)
data class TestSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // When the test was finished (millis since epoch)
    val timestamp: Long = System.currentTimeMillis(),

    // Core metrics
    val durationSeconds: Int,
    val totalScore: Int,
    val correctCount: Int,
    val questionCount: Int,

    // Computed INTOS
    val intos: Float,

    // Test mode
    val mode: String, // "normal" | "matrix" | "mixed"

    // Optional: operation mix summary (e.g., "add:12,sub:8,mult:5,div:3,matrix:2")
    val operationMix: String? = null
)
