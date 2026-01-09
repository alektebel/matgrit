package com.matgrit.data.database;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TestSessionDao_Impl implements TestSessionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TestSession> __insertionAdapterOfTestSession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public TestSessionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTestSession = new EntityInsertionAdapter<TestSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `test_sessions` (`id`,`timestamp`,`durationSeconds`,`totalScore`,`correctCount`,`questionCount`,`intos`,`mode`,`operationMix`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TestSession entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindLong(3, entity.getDurationSeconds());
        statement.bindLong(4, entity.getTotalScore());
        statement.bindLong(5, entity.getCorrectCount());
        statement.bindLong(6, entity.getQuestionCount());
        statement.bindDouble(7, entity.getIntos());
        statement.bindString(8, entity.getMode());
        if (entity.getOperationMix() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getOperationMix());
        }
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM test_sessions";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final TestSession session, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTestSession.insert(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentTests(final int limit,
      final Continuation<? super List<TestSession>> $completion) {
    final String _sql = "SELECT * FROM test_sessions ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TestSession>>() {
      @Override
      @NonNull
      public List<TestSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfTotalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScore");
          final int _cursorIndexOfCorrectCount = CursorUtil.getColumnIndexOrThrow(_cursor, "correctCount");
          final int _cursorIndexOfQuestionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "questionCount");
          final int _cursorIndexOfIntos = CursorUtil.getColumnIndexOrThrow(_cursor, "intos");
          final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
          final int _cursorIndexOfOperationMix = CursorUtil.getColumnIndexOrThrow(_cursor, "operationMix");
          final List<TestSession> _result = new ArrayList<TestSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TestSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpTotalScore;
            _tmpTotalScore = _cursor.getInt(_cursorIndexOfTotalScore);
            final int _tmpCorrectCount;
            _tmpCorrectCount = _cursor.getInt(_cursorIndexOfCorrectCount);
            final int _tmpQuestionCount;
            _tmpQuestionCount = _cursor.getInt(_cursorIndexOfQuestionCount);
            final float _tmpIntos;
            _tmpIntos = _cursor.getFloat(_cursorIndexOfIntos);
            final String _tmpMode;
            _tmpMode = _cursor.getString(_cursorIndexOfMode);
            final String _tmpOperationMix;
            if (_cursor.isNull(_cursorIndexOfOperationMix)) {
              _tmpOperationMix = null;
            } else {
              _tmpOperationMix = _cursor.getString(_cursorIndexOfOperationMix);
            }
            _item = new TestSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpTotalScore,_tmpCorrectCount,_tmpQuestionCount,_tmpIntos,_tmpMode,_tmpOperationMix);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentAverageIntos(final int recentCount,
      final Continuation<? super Float> $completion) {
    final String _sql = "\n"
            + "        SELECT AVG(intos)\n"
            + "        FROM (\n"
            + "            SELECT intos\n"
            + "            FROM test_sessions\n"
            + "            ORDER BY timestamp DESC\n"
            + "            LIMIT ?\n"
            + "        )\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, recentCount);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TestSessionDao.DailyStat>> getDailyStats(final long fromTime) {
    final String _sql = "\n"
            + "        SELECT\n"
            + "            strftime('%Y-%m-%d', datetime(timestamp / 1000, 'unixepoch')) AS day,\n"
            + "            MAX(intos) AS bestIntos,\n"
            + "            AVG(intos) AS avgIntos,\n"
            + "            COUNT(*) AS testCount\n"
            + "        FROM test_sessions\n"
            + "        WHERE timestamp >= ?\n"
            + "        GROUP BY day\n"
            + "        ORDER BY day\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"test_sessions"}, new Callable<List<TestSessionDao.DailyStat>>() {
      @Override
      @NonNull
      public List<TestSessionDao.DailyStat> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDay = 0;
          final int _cursorIndexOfBestIntos = 1;
          final int _cursorIndexOfAvgIntos = 2;
          final int _cursorIndexOfTestCount = 3;
          final List<TestSessionDao.DailyStat> _result = new ArrayList<TestSessionDao.DailyStat>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TestSessionDao.DailyStat _item;
            final String _tmpDay;
            _tmpDay = _cursor.getString(_cursorIndexOfDay);
            final float _tmpBestIntos;
            _tmpBestIntos = _cursor.getFloat(_cursorIndexOfBestIntos);
            final float _tmpAvgIntos;
            _tmpAvgIntos = _cursor.getFloat(_cursorIndexOfAvgIntos);
            final int _tmpTestCount;
            _tmpTestCount = _cursor.getInt(_cursorIndexOfTestCount);
            _item = new TestSessionDao.DailyStat(_tmpDay,_tmpBestIntos,_tmpAvgIntos,_tmpTestCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTestCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM test_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllTimeBest(final Continuation<? super Float> $completion) {
    final String _sql = "SELECT MAX(intos) FROM test_sessions";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Float>() {
      @Override
      @Nullable
      public Float call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Float _result;
          if (_cursor.moveToFirst()) {
            final Float _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getFloat(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TestSession>> getTestsSince(final long fromTime) {
    final String _sql = "SELECT * FROM test_sessions WHERE timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fromTime);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"test_sessions"}, new Callable<List<TestSession>>() {
      @Override
      @NonNull
      public List<TestSession> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfDurationSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSeconds");
          final int _cursorIndexOfTotalScore = CursorUtil.getColumnIndexOrThrow(_cursor, "totalScore");
          final int _cursorIndexOfCorrectCount = CursorUtil.getColumnIndexOrThrow(_cursor, "correctCount");
          final int _cursorIndexOfQuestionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "questionCount");
          final int _cursorIndexOfIntos = CursorUtil.getColumnIndexOrThrow(_cursor, "intos");
          final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
          final int _cursorIndexOfOperationMix = CursorUtil.getColumnIndexOrThrow(_cursor, "operationMix");
          final List<TestSession> _result = new ArrayList<TestSession>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TestSession _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpDurationSeconds;
            _tmpDurationSeconds = _cursor.getInt(_cursorIndexOfDurationSeconds);
            final int _tmpTotalScore;
            _tmpTotalScore = _cursor.getInt(_cursorIndexOfTotalScore);
            final int _tmpCorrectCount;
            _tmpCorrectCount = _cursor.getInt(_cursorIndexOfCorrectCount);
            final int _tmpQuestionCount;
            _tmpQuestionCount = _cursor.getInt(_cursorIndexOfQuestionCount);
            final float _tmpIntos;
            _tmpIntos = _cursor.getFloat(_cursorIndexOfIntos);
            final String _tmpMode;
            _tmpMode = _cursor.getString(_cursorIndexOfMode);
            final String _tmpOperationMix;
            if (_cursor.isNull(_cursorIndexOfOperationMix)) {
              _tmpOperationMix = null;
            } else {
              _tmpOperationMix = _cursor.getString(_cursorIndexOfOperationMix);
            }
            _item = new TestSession(_tmpId,_tmpTimestamp,_tmpDurationSeconds,_tmpTotalScore,_tmpCorrectCount,_tmpQuestionCount,_tmpIntos,_tmpMode,_tmpOperationMix);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
