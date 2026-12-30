package com.rxguard.setu;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalArgumentException;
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
public final class RxDao_Impl implements RxDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Recall> __insertionAdapterOfRecall;

  private final EntityInsertionAdapter<Check> __insertionAdapterOfCheck;

  public RxDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRecall = new EntityInsertionAdapter<Recall>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `Recall` (`batch`,`name`,`reason`,`source`,`updated`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Recall entity) {
        statement.bindString(1, entity.getBatch());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getReason());
        statement.bindString(4, entity.getSource());
        statement.bindString(5, entity.getUpdated());
      }
    };
    this.__insertionAdapterOfCheck = new EntityInsertionAdapter<Check>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `Check` (`id`,`name`,`batch`,`expiry`,`outcome`,`time`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Check entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getBatch());
        statement.bindString(4, entity.getExpiry());
        statement.bindString(5, __Outcome_enumToString(entity.getOutcome()));
        statement.bindLong(6, entity.getTime());
      }
    };
  }

  @Override
  public Object seed(final List<Recall> r, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRecall.insert(r);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object add(final Check c, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCheck.insert(c);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Recall>> recalls() {
    final String _sql = "SELECT * FROM Recall";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"Recall"}, new Callable<List<Recall>>() {
      @Override
      @NonNull
      public List<Recall> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfBatch = CursorUtil.getColumnIndexOrThrow(_cursor, "batch");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfReason = CursorUtil.getColumnIndexOrThrow(_cursor, "reason");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfUpdated = CursorUtil.getColumnIndexOrThrow(_cursor, "updated");
          final List<Recall> _result = new ArrayList<Recall>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Recall _item;
            final String _tmpBatch;
            _tmpBatch = _cursor.getString(_cursorIndexOfBatch);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpReason;
            _tmpReason = _cursor.getString(_cursorIndexOfReason);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpUpdated;
            _tmpUpdated = _cursor.getString(_cursorIndexOfUpdated);
            _item = new Recall(_tmpBatch,_tmpName,_tmpReason,_tmpSource,_tmpUpdated);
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
  public Flow<List<Check>> history() {
    final String _sql = "SELECT * FROM `Check` ORDER BY time DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"Check"}, new Callable<List<Check>>() {
      @Override
      @NonNull
      public List<Check> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfBatch = CursorUtil.getColumnIndexOrThrow(_cursor, "batch");
          final int _cursorIndexOfExpiry = CursorUtil.getColumnIndexOrThrow(_cursor, "expiry");
          final int _cursorIndexOfOutcome = CursorUtil.getColumnIndexOrThrow(_cursor, "outcome");
          final int _cursorIndexOfTime = CursorUtil.getColumnIndexOrThrow(_cursor, "time");
          final List<Check> _result = new ArrayList<Check>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Check _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpBatch;
            _tmpBatch = _cursor.getString(_cursorIndexOfBatch);
            final String _tmpExpiry;
            _tmpExpiry = _cursor.getString(_cursorIndexOfExpiry);
            final Outcome _tmpOutcome;
            _tmpOutcome = __Outcome_stringToEnum(_cursor.getString(_cursorIndexOfOutcome));
            final long _tmpTime;
            _tmpTime = _cursor.getLong(_cursorIndexOfTime);
            _item = new Check(_tmpId,_tmpName,_tmpBatch,_tmpExpiry,_tmpOutcome,_tmpTime);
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

  private String __Outcome_enumToString(@NonNull final Outcome _value) {
    switch (_value) {
      case MATCH: return "MATCH";
      case NEAR_MATCH: return "NEAR_MATCH";
      case NOT_LISTED: return "NOT_LISTED";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private Outcome __Outcome_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MATCH": return Outcome.MATCH;
      case "NEAR_MATCH": return Outcome.NEAR_MATCH;
      case "NOT_LISTED": return Outcome.NOT_LISTED;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
