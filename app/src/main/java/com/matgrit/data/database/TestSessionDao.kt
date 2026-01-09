package com.matgrit.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TestSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TestSession)

    @Query("SELECT * FROM test_sessions ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentTests(limit: Int = 10): List<TestSession>

    @Query("""
        SELECT AVG(intos)
        FROM (
            SELECT intos
            FROM test_sessions
            ORDER BY timestamp DESC
            LIMIT :recentCount
        )
    """)
    suspend fun getRecentAverageIntos(recentCount: Int = 7): Float?

    @Query("""
        SELECT
            strftime('%Y-%m-%d', datetime(timestamp / 1000, 'unixepoch')) AS day,
            MAX(intos) AS bestIntos,
            AVG(intos) AS avgIntos,
            COUNT(*) AS testCount
        FROM test_sessions
        WHERE timestamp >= :fromTime
        GROUP BY day
        ORDER BY day
    """)
    fun getDailyStats(fromTime: Long): Flow<List<DailyStat>>

    data class DailyStat(
        val day: String,
        val bestIntos: Float,
        val avgIntos: Float,
        val testCount: Int
    )

    @Query("SELECT COUNT(*) FROM test_sessions")
    suspend fun getTestCount(): Int

    @Query("SELECT MAX(intos) FROM test_sessions")
    suspend fun getAllTimeBest(): Float?

    @Query("SELECT * FROM test_sessions WHERE timestamp >= :fromTime ORDER BY timestamp DESC")
    fun getTestsSince(fromTime: Long): Flow<List<TestSession>>

    @Query("DELETE FROM test_sessions")
    suspend fun deleteAll()
}
