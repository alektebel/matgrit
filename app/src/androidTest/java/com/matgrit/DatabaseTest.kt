package com.matgrit

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.matgrit.data.database.AppDatabase
import com.matgrit.data.database.TestSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

/**
 * Integration tests for Room database operations
 */
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: com.matgrit.data.database.TestSessionDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.testSessionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndRetrieveTestSession() = runBlocking {
        val session = TestSession(
            timestamp = System.currentTimeMillis(),
            durationSeconds = 60,
            totalScore = 100,
            correctCount = 15,
            questionCount = 20,
            intos = 1.25f,
            mode = "normal"
        )

        dao.insert(session)

        val retrieved = dao.getRecentTests(1)
        assertThat(retrieved).hasSize(1)
        assertThat(retrieved[0].totalScore).isEqualTo(100)
        assertThat(retrieved[0].intos).isWithin(0.01f).of(1.25f)
    }

    @Test
    fun getRecentAverageIntos() = runBlocking {
        // Insert multiple sessions
        val sessions = listOf(
            TestSession(timestamp = 1L, durationSeconds = 60, totalScore = 100, correctCount = 10, questionCount = 10, intos = 1.0f, mode = "normal"),
            TestSession(timestamp = 2L, durationSeconds = 60, totalScore = 120, correctCount = 10, questionCount = 10, intos = 2.0f, mode = "normal"),
            TestSession(timestamp = 3L, durationSeconds = 60, totalScore = 180, correctCount = 10, questionCount = 10, intos = 3.0f, mode = "normal")
        )

        sessions.forEach { dao.insert(it) }

        val avgIntos = dao.getRecentAverageIntos(recentCount = 3)
        assertThat(avgIntos).isNotNull()
        assertThat(avgIntos!!).isWithin(0.01f).of(2.0f) // (1+2+3)/3 = 2
    }

    @Test
    fun getAllTimeBest() = runBlocking {
        val sessions = listOf(
            TestSession(timestamp = 1L, durationSeconds = 60, totalScore = 100, correctCount = 10, questionCount = 10, intos = 5.0f, mode = "normal"),
            TestSession(timestamp = 2L, durationSeconds = 60, totalScore = 120, correctCount = 10, questionCount = 10, intos = 10.0f, mode = "normal"),
            TestSession(timestamp = 3L, durationSeconds = 60, totalScore = 180, correctCount = 10, questionCount = 10, intos = 7.5f, mode = "normal")
        )

        sessions.forEach { dao.insert(it) }

        val best = dao.getAllTimeBest()
        assertThat(best).isNotNull()
        assertThat(best!!).isWithin(0.01f).of(10.0f)
    }

    @Test
    fun getDailyStatsFlow() = runBlocking {
        val now = System.currentTimeMillis()
        val session = TestSession(
            timestamp = now,
            durationSeconds = 60,
            totalScore = 100,
            correctCount = 10,
            questionCount = 10,
            intos = 5.0f,
            mode = "normal"
        )

        dao.insert(session)

        val stats = dao.getDailyStats(fromTime = now - 86400000).first() // Last 24h
        assertThat(stats).isNotEmpty()
        assertThat(stats[0].bestIntos).isWithin(0.01f).of(5.0f)
    }

    @Test
    fun deleteAll() = runBlocking {
        val session = TestSession(
            timestamp = System.currentTimeMillis(),
            durationSeconds = 60,
            totalScore = 100,
            correctCount = 10,
            questionCount = 10,
            intos = 1.0f,
            mode = "normal"
        )

        dao.insert(session)
        assertThat(dao.getTestCount()).isEqualTo(1)

        dao.deleteAll()
        assertThat(dao.getTestCount()).isEqualTo(0)
    }
}
