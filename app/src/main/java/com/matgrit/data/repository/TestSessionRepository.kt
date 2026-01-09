package com.matgrit.data.repository

import com.matgrit.data.database.TestSession
import com.matgrit.data.database.TestSessionDao
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class TestSessionRepository(private val dao: TestSessionDao) {

    suspend fun insertTestSession(session: TestSession) {
        dao.insert(session)
    }

    suspend fun getRecentTests(limit: Int = 10): List<TestSession> {
        return dao.getRecentTests(limit)
    }

    suspend fun getCurrentIntos(): Float {
        val recent = dao.getRecentTests(10)
        if (recent.isEmpty()) return 1.0f // Beginner default
        return recent.map { it.intos }.average().toFloat()
    }

    suspend fun getAllTimeBest(): Float {
        return dao.getAllTimeBest() ?: 0f
    }

    suspend fun getTestCount(): Int {
        return dao.getTestCount()
    }

    // Time range helpers
    fun getDailyStats(days: Int = 7): Flow<List<TestSessionDao.DailyStat>> {
        val fromTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        return dao.getDailyStats(fromTime)
    }

    fun getTestsSince(days: Int): Flow<List<TestSession>> {
        val fromTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        return dao.getTestsSince(fromTime)
    }

    fun getTodayStats(): Flow<List<TestSessionDao.DailyStat>> = getDailyStats(1)
    fun getWeekStats(): Flow<List<TestSessionDao.DailyStat>> = getDailyStats(7)
    fun getMonthStats(): Flow<List<TestSessionDao.DailyStat>> = getDailyStats(30)
    fun getAllTimeStats(): Flow<List<TestSessionDao.DailyStat>> {
        return dao.getDailyStats(0) // 0 means all time
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}
