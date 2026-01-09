Here is a clean, practical Room database schema proposal for the Edge Mental Math Trainer app.
The design focuses on:

storing enough data to compute reliable INTOS estimates (via EMA or recent tests)
enabling progress graphs (day / week / month / year views)
keeping the schema very simple and lightweight
supporting future small extensions (e.g. per-operation stats, streaks)

Core Entities
1. TestSession (main table – one row per completed test)
Kotlin@Entity(tableName = "test_sessions")
data class TestSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // When the test was finished
    val timestamp: Long = System.currentTimeMillis(),   // millis since epoch

    // Core metrics
    val durationSeconds: Int,               // requested or actual time (usually requested)
    val totalScore: Int,                    // sum of decomposed operation scores of all questions
    val correctCount: Int,                  // number of correctly answered questions
    val questionCount: Int,                 // total questions presented

    // Computed at end of test – stored for fast querying
    val intos: Float,                       // totalScore / durationSeconds * (correctCount.toFloat() / questionCount)

    // Optional – helps debugging / future features
    val mode: String,                       // "normal" | "matrix" | "mixed"
    val operationMix: String? = null,       // JSON or comma-separated summary e.g. "add:12,sub:8,mult:5,div:3,matrix:2"

    // For possible future personalization
    val deviceModel: String? = null,        // optional – can help spot device performance differences
)
2. SkillEstimate (optional – single-row table for current state)
Many apps keep only one current skill estimate. This avoids recalculating EMA on every app open.
Kotlin@Entity(tableName = "skill_estimate", indices = [Index(value = ["key"], unique = true)])
data class SkillEstimate(
    @PrimaryKey
    val key: String = "current",            // fixed value – acts like singleton

    val estimatedIntos: Float,              // current EMA value used for next test target

    val lastUpdated: Long = System.currentTimeMillis(),

    // Optional smoothing parameters (can be constants in code instead)
    val emaAlpha: Float = 0.3f,             // weight of newest test (0.2–0.4 common)
)
Alternative (simpler – recommended for v1):
Just store estimatedIntos in DataStore (Preferences) instead of Room → fewer queries, less complexity.
Recommended minimal v1 schema (only one table)
Kotlin@Database(
    entities = [TestSession::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)   // if you add complex types later
abstract class AppDatabase : RoomDatabase() {
    abstract fun testSessionDao(): TestSessionDao
}
Kotlin@Entity(tableName = "test_sessions")
data class TestSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,                // millis
    val durationSeconds: Int,
    val totalScore: Int,
    val correctCount: Int,
    val questionCount: Int,
    val intos: Float,                   // precomputed
    val mode: String                    // "normal", "matrix"
)
DAO – most important queries
Kotlin@Dao
interface TestSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: TestSession)

    // For current skill estimate (used to generate next test)
    @Query("""
        SELECT AVG(intos) 
        FROM test_sessions 
        WHERE timestamp >= :fromTime 
        ORDER BY timestamp DESC 
        LIMIT :recentCount
    """)
    suspend fun getRecentAverageIntos(fromTime: Long, recentCount: Int = 7): Float?

    // Or EMA style – but usually computed in ViewModel from last 5–10 rows

    // Progress graphs

    @Query("""
        SELECT 
            strftime('%Y-%m-%d', datetime(timestamp / 1000, 'unixepoch')) AS day,
            MAX(intos) AS bestIntos,
            AVG(intos) AS avgIntos
        FROM test_sessions
        WHERE timestamp >= :fromTime
        GROUP BY day
        ORDER BY day
    """)
    fun getDailyStats(fromTime: Long): Flow<List<DailyStat>>

    data class DailyStat(
        val day: String,        // "2026-01-09"
        val bestIntos: Float,
        val avgIntos: Float
    )

    // Similar queries for week (strftime '%Y-%W'), month ('%Y-%m'), year ('%Y')

    @Query("SELECT COUNT(*) FROM test_sessions")
    suspend fun getTestCount(): Int

    @Query("SELECT MAX(intos) FROM test_sessions")
    suspend fun getAllTimeBest(): Float?
}
Data usage patterns & retention



































View / FeatureData neededSuggested query horizonNext test difficultyRecent 5–15 INTOS valueslast 30 days or last 20 testsDaily progress chartmax/avg INTOS per daylast 60–90 daysWeekly progressmax/avg per weeklast 52 weeksMonthly / yearlymax/avg per monthall timeAll-time bestsingle MAX(intos)whole table
→ No strong need to delete old data → table stays small (even 1000 tests = ~few MB)
Recommendations for v1 (January 2026)

Start with only TestSession table
Compute current INTOS in ViewModel:Kotlinsuspend fun getCurrentIntos(): Float {
    val recent = dao.getRecentTests(10)  // last 10 by timestamp DESC
    if (recent.isEmpty()) return 1.0f    // beginner default
    return recent.map { it.intos }.average().toFloat()
}
Later (v2) → add SkillEstimate table or DataStore if you want faster startup + tunable EMA
Add index on timestamp if queries slow down (unlikely with <10k rows)

Kotlin@Entity(
    tableName = "test_sessions",
    indices = [Index(value = ["timestamp"])]
)
