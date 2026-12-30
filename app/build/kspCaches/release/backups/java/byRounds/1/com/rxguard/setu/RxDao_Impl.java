package com.rxguard.setu;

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
import java.lang.IllegalArgumentException;
import java.lang.Long;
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

  private final EntityInsertionAdapter<Medicine> __insertionAdapterOfMedicine;

  private final EntityInsertionAdapter<ReminderEntity> __insertionAdapterOfReminderEntity;

  private final EntityInsertionAdapter<ReminderEventEntity> __insertionAdapterOfReminderEventEntity;

  private final EntityInsertionAdapter<RecallAlertEntity> __insertionAdapterOfRecallAlertEntity;

  private final EntityInsertionAdapter<RecallSyncEntity> __insertionAdapterOfRecallSyncEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateMedicineQuantity;

  private final SharedSQLiteStatement __preparedStmtOfSetMedicineArchived;

  private final SharedSQLiteStatement __preparedStmtOfDeleteMedicine;

  private final SharedSQLiteStatement __preparedStmtOfSetReminderEnabled;

  private final SharedSQLiteStatement __preparedStmtOfSetReminderPaused;

  private final SharedSQLiteStatement __preparedStmtOfDeleteReminder;

  private final SharedSQLiteStatement __preparedStmtOfUpdateReminderEventStatus;

  private final SharedSQLiteStatement __preparedStmtOfMarkRecallAlertReviewed;

  private final SharedSQLiteStatement __preparedStmtOfClearHistory;

  private final SharedSQLiteStatement __preparedStmtOfClearMedicines;

  private final SharedSQLiteStatement __preparedStmtOfClearReminders;

  private final SharedSQLiteStatement __preparedStmtOfClearRecallAlerts;

  public RxDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRecall = new EntityInsertionAdapter<Recall>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `Recall` (`batch`,`name`,`reason`,`source`,`updated`,`recallId`,`genericName`,`manufacturer`,`strength`,`dosageForm`,`recallStatus`,`sourceUrl`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Recall entity) {
        statement.bindString(1, entity.getBatch());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getReason());
        statement.bindString(4, entity.getSource());
        statement.bindString(5, entity.getUpdated());
        statement.bindString(6, entity.getRecallId());
        statement.bindString(7, entity.getGenericName());
        statement.bindString(8, entity.getManufacturer());
        statement.bindString(9, entity.getStrength());
        statement.bindString(10, entity.getDosageForm());
        statement.bindString(11, entity.getRecallStatus());
        statement.bindString(12, entity.getSourceUrl());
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
    this.__insertionAdapterOfMedicine = new EntityInsertionAdapter<Medicine>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `Medicine` (`id`,`name`,`genericName`,`manufacturer`,`batch`,`strength`,`dosageForm`,`expiry`,`purchaseDate`,`quantity`,`notes`,`ocrExtracted`,`userConfirmed`,`archived`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Medicine entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getGenericName());
        statement.bindString(4, entity.getManufacturer());
        statement.bindString(5, entity.getBatch());
        statement.bindString(6, entity.getStrength());
        statement.bindString(7, entity.getDosageForm());
        statement.bindString(8, entity.getExpiry());
        statement.bindString(9, entity.getPurchaseDate());
        statement.bindLong(10, entity.getQuantity());
        statement.bindString(11, entity.getNotes());
        final int _tmp = entity.getOcrExtracted() ? 1 : 0;
        statement.bindLong(12, _tmp);
        final int _tmp_1 = entity.getUserConfirmed() ? 1 : 0;
        statement.bindLong(13, _tmp_1);
        final int _tmp_2 = entity.getArchived() ? 1 : 0;
        statement.bindLong(14, _tmp_2);
        statement.bindLong(15, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfReminderEntity = new EntityInsertionAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ReminderEntity` (`id`,`medicineId`,`medicineName`,`timesCsv`,`daysMask`,`startDate`,`endDate`,`enabled`,`paused`,`updatedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getMedicineId());
        statement.bindString(3, entity.getMedicineName());
        statement.bindString(4, entity.getTimesCsv());
        statement.bindLong(5, entity.getDaysMask());
        statement.bindString(6, entity.getStartDate());
        statement.bindString(7, entity.getEndDate());
        final int _tmp = entity.getEnabled() ? 1 : 0;
        statement.bindLong(8, _tmp);
        final int _tmp_1 = entity.getPaused() ? 1 : 0;
        statement.bindLong(9, _tmp_1);
        statement.bindLong(10, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfReminderEventEntity = new EntityInsertionAdapter<ReminderEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `ReminderEventEntity` (`id`,`reminderId`,`medicineId`,`medicineName`,`scheduledTimeMillis`,`status`,`actionTimeMillis`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReminderEventEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getReminderId());
        statement.bindLong(3, entity.getMedicineId());
        statement.bindString(4, entity.getMedicineName());
        statement.bindLong(5, entity.getScheduledTimeMillis());
        statement.bindString(6, entity.getStatus());
        statement.bindLong(7, entity.getActionTimeMillis());
      }
    };
    this.__insertionAdapterOfRecallAlertEntity = new EntityInsertionAdapter<RecallAlertEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `RecallAlertEntity` (`id`,`medicineId`,`medicineName`,`recallBatch`,`recallName`,`outcome`,`matchingReasons`,`source`,`sourceUrl`,`reviewed`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RecallAlertEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getMedicineId());
        statement.bindString(3, entity.getMedicineName());
        statement.bindString(4, entity.getRecallBatch());
        statement.bindString(5, entity.getRecallName());
        statement.bindString(6, entity.getOutcome());
        statement.bindString(7, entity.getMatchingReasons());
        statement.bindString(8, entity.getSource());
        statement.bindString(9, entity.getSourceUrl());
        final int _tmp = entity.getReviewed() ? 1 : 0;
        statement.bindLong(10, _tmp);
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfRecallSyncEntity = new EntityInsertionAdapter<RecallSyncEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `RecallSyncEntity` (`id`,`datasetVersion`,`recordCount`,`lastSyncedAt`,`sourceSummary`) VALUES (?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RecallSyncEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getDatasetVersion());
        statement.bindLong(3, entity.getRecordCount());
        statement.bindLong(4, entity.getLastSyncedAt());
        statement.bindString(5, entity.getSourceSummary());
      }
    };
    this.__preparedStmtOfUpdateMedicineQuantity = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE Medicine SET quantity = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetMedicineArchived = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE Medicine SET archived = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteMedicine = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM Medicine WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetReminderEnabled = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE ReminderEntity SET enabled = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetReminderPaused = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE ReminderEntity SET paused = ?, updatedAt = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteReminder = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM ReminderEntity WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateReminderEventStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE ReminderEventEntity SET status = ?, actionTimeMillis = ? WHERE reminderId = ? AND scheduledTimeMillis = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkRecallAlertReviewed = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE RecallAlertEntity SET reviewed = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearHistory = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM `Check`";
        return _query;
      }
    };
    this.__preparedStmtOfClearMedicines = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM Medicine";
        return _query;
      }
    };
    this.__preparedStmtOfClearReminders = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM ReminderEntity";
        return _query;
      }
    };
    this.__preparedStmtOfClearRecallAlerts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM RecallAlertEntity";
        return _query;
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
  public Object upsertMedicine(final Medicine m, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMedicine.insertAndReturnId(m);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertReminder(final ReminderEntity r,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReminderEntity.insertAndReturnId(r);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertReminderEvent(final ReminderEventEntity e,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReminderEventEntity.insertAndReturnId(e);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertRecallAlert(final RecallAlertEntity alert,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfRecallAlertEntity.insertAndReturnId(alert);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertRecallSync(final RecallSyncEntity sync,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRecallSyncEntity.insert(sync);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateMedicineQuantity(final long id, final int quantity, final long updatedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateMedicineQuantity.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, quantity);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfUpdateMedicineQuantity.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setMedicineArchived(final long id, final boolean archived, final long updatedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetMedicineArchived.acquire();
        int _argIndex = 1;
        final int _tmp = archived ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetMedicineArchived.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteMedicine(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteMedicine.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteMedicine.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setReminderEnabled(final long id, final boolean enabled, final long updatedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetReminderEnabled.acquire();
        int _argIndex = 1;
        final int _tmp = enabled ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetReminderEnabled.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setReminderPaused(final long id, final boolean paused, final long updatedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetReminderPaused.acquire();
        int _argIndex = 1;
        final int _tmp = paused ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAt);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetReminderPaused.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteReminder(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteReminder.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteReminder.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateReminderEventStatus(final long reminderId, final long scheduledTimeMillis,
      final String status, final long actionTimeMillis,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateReminderEventStatus.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, actionTimeMillis);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, reminderId);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, scheduledTimeMillis);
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
          __preparedStmtOfUpdateReminderEventStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markRecallAlertReviewed(final long id,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkRecallAlertReviewed.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfMarkRecallAlertReviewed.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearHistory(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearHistory.acquire();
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
          __preparedStmtOfClearHistory.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearMedicines(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearMedicines.acquire();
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
          __preparedStmtOfClearMedicines.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearReminders(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearReminders.acquire();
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
          __preparedStmtOfClearReminders.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearRecallAlerts(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearRecallAlerts.acquire();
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
          __preparedStmtOfClearRecallAlerts.release(_stmt);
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
          final int _cursorIndexOfRecallId = CursorUtil.getColumnIndexOrThrow(_cursor, "recallId");
          final int _cursorIndexOfGenericName = CursorUtil.getColumnIndexOrThrow(_cursor, "genericName");
          final int _cursorIndexOfManufacturer = CursorUtil.getColumnIndexOrThrow(_cursor, "manufacturer");
          final int _cursorIndexOfStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "strength");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfRecallStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "recallStatus");
          final int _cursorIndexOfSourceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUrl");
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
            final String _tmpRecallId;
            _tmpRecallId = _cursor.getString(_cursorIndexOfRecallId);
            final String _tmpGenericName;
            _tmpGenericName = _cursor.getString(_cursorIndexOfGenericName);
            final String _tmpManufacturer;
            _tmpManufacturer = _cursor.getString(_cursorIndexOfManufacturer);
            final String _tmpStrength;
            _tmpStrength = _cursor.getString(_cursorIndexOfStrength);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpRecallStatus;
            _tmpRecallStatus = _cursor.getString(_cursorIndexOfRecallStatus);
            final String _tmpSourceUrl;
            _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl);
            _item = new Recall(_tmpBatch,_tmpName,_tmpReason,_tmpSource,_tmpUpdated,_tmpRecallId,_tmpGenericName,_tmpManufacturer,_tmpStrength,_tmpDosageForm,_tmpRecallStatus,_tmpSourceUrl);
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

  @Override
  public Flow<List<Medicine>> medicines() {
    final String _sql = "SELECT * FROM Medicine ORDER BY archived ASC, updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"Medicine"}, new Callable<List<Medicine>>() {
      @Override
      @NonNull
      public List<Medicine> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfGenericName = CursorUtil.getColumnIndexOrThrow(_cursor, "genericName");
          final int _cursorIndexOfManufacturer = CursorUtil.getColumnIndexOrThrow(_cursor, "manufacturer");
          final int _cursorIndexOfBatch = CursorUtil.getColumnIndexOrThrow(_cursor, "batch");
          final int _cursorIndexOfStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "strength");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfExpiry = CursorUtil.getColumnIndexOrThrow(_cursor, "expiry");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfOcrExtracted = CursorUtil.getColumnIndexOrThrow(_cursor, "ocrExtracted");
          final int _cursorIndexOfUserConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "userConfirmed");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Medicine> _result = new ArrayList<Medicine>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medicine _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpGenericName;
            _tmpGenericName = _cursor.getString(_cursorIndexOfGenericName);
            final String _tmpManufacturer;
            _tmpManufacturer = _cursor.getString(_cursorIndexOfManufacturer);
            final String _tmpBatch;
            _tmpBatch = _cursor.getString(_cursorIndexOfBatch);
            final String _tmpStrength;
            _tmpStrength = _cursor.getString(_cursorIndexOfStrength);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpExpiry;
            _tmpExpiry = _cursor.getString(_cursorIndexOfExpiry);
            final String _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getString(_cursorIndexOfPurchaseDate);
            final int _tmpQuantity;
            _tmpQuantity = _cursor.getInt(_cursorIndexOfQuantity);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpOcrExtracted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfOcrExtracted);
            _tmpOcrExtracted = _tmp != 0;
            final boolean _tmpUserConfirmed;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfUserConfirmed);
            _tmpUserConfirmed = _tmp_1 != 0;
            final boolean _tmpArchived;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfArchived);
            _tmpArchived = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Medicine(_tmpId,_tmpName,_tmpGenericName,_tmpManufacturer,_tmpBatch,_tmpStrength,_tmpDosageForm,_tmpExpiry,_tmpPurchaseDate,_tmpQuantity,_tmpNotes,_tmpOcrExtracted,_tmpUserConfirmed,_tmpArchived,_tmpUpdatedAt);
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
  public Object activeMedicines(final Continuation<? super List<Medicine>> $completion) {
    final String _sql = "SELECT * FROM Medicine WHERE archived = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Medicine>>() {
      @Override
      @NonNull
      public List<Medicine> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfGenericName = CursorUtil.getColumnIndexOrThrow(_cursor, "genericName");
          final int _cursorIndexOfManufacturer = CursorUtil.getColumnIndexOrThrow(_cursor, "manufacturer");
          final int _cursorIndexOfBatch = CursorUtil.getColumnIndexOrThrow(_cursor, "batch");
          final int _cursorIndexOfStrength = CursorUtil.getColumnIndexOrThrow(_cursor, "strength");
          final int _cursorIndexOfDosageForm = CursorUtil.getColumnIndexOrThrow(_cursor, "dosageForm");
          final int _cursorIndexOfExpiry = CursorUtil.getColumnIndexOrThrow(_cursor, "expiry");
          final int _cursorIndexOfPurchaseDate = CursorUtil.getColumnIndexOrThrow(_cursor, "purchaseDate");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfOcrExtracted = CursorUtil.getColumnIndexOrThrow(_cursor, "ocrExtracted");
          final int _cursorIndexOfUserConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "userConfirmed");
          final int _cursorIndexOfArchived = CursorUtil.getColumnIndexOrThrow(_cursor, "archived");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<Medicine> _result = new ArrayList<Medicine>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Medicine _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpGenericName;
            _tmpGenericName = _cursor.getString(_cursorIndexOfGenericName);
            final String _tmpManufacturer;
            _tmpManufacturer = _cursor.getString(_cursorIndexOfManufacturer);
            final String _tmpBatch;
            _tmpBatch = _cursor.getString(_cursorIndexOfBatch);
            final String _tmpStrength;
            _tmpStrength = _cursor.getString(_cursorIndexOfStrength);
            final String _tmpDosageForm;
            _tmpDosageForm = _cursor.getString(_cursorIndexOfDosageForm);
            final String _tmpExpiry;
            _tmpExpiry = _cursor.getString(_cursorIndexOfExpiry);
            final String _tmpPurchaseDate;
            _tmpPurchaseDate = _cursor.getString(_cursorIndexOfPurchaseDate);
            final int _tmpQuantity;
            _tmpQuantity = _cursor.getInt(_cursorIndexOfQuantity);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final boolean _tmpOcrExtracted;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfOcrExtracted);
            _tmpOcrExtracted = _tmp != 0;
            final boolean _tmpUserConfirmed;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfUserConfirmed);
            _tmpUserConfirmed = _tmp_1 != 0;
            final boolean _tmpArchived;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfArchived);
            _tmpArchived = _tmp_2 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Medicine(_tmpId,_tmpName,_tmpGenericName,_tmpManufacturer,_tmpBatch,_tmpStrength,_tmpDosageForm,_tmpExpiry,_tmpPurchaseDate,_tmpQuantity,_tmpNotes,_tmpOcrExtracted,_tmpUserConfirmed,_tmpArchived,_tmpUpdatedAt);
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
  public Flow<List<ReminderEntity>> reminders() {
    final String _sql = "SELECT * FROM ReminderEntity ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ReminderEntity"}, new Callable<List<ReminderEntity>>() {
      @Override
      @NonNull
      public List<ReminderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMedicineId = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineId");
          final int _cursorIndexOfMedicineName = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineName");
          final int _cursorIndexOfTimesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "timesCsv");
          final int _cursorIndexOfDaysMask = CursorUtil.getColumnIndexOrThrow(_cursor, "daysMask");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "endDate");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfPaused = CursorUtil.getColumnIndexOrThrow(_cursor, "paused");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMedicineId;
            _tmpMedicineId = _cursor.getLong(_cursorIndexOfMedicineId);
            final String _tmpMedicineName;
            _tmpMedicineName = _cursor.getString(_cursorIndexOfMedicineName);
            final String _tmpTimesCsv;
            _tmpTimesCsv = _cursor.getString(_cursorIndexOfTimesCsv);
            final int _tmpDaysMask;
            _tmpDaysMask = _cursor.getInt(_cursorIndexOfDaysMask);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpEndDate;
            _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            final boolean _tmpEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp != 0;
            final boolean _tmpPaused;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfPaused);
            _tmpPaused = _tmp_1 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ReminderEntity(_tmpId,_tmpMedicineId,_tmpMedicineName,_tmpTimesCsv,_tmpDaysMask,_tmpStartDate,_tmpEndDate,_tmpEnabled,_tmpPaused,_tmpUpdatedAt);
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
  public Object activeReminders(final Continuation<? super List<ReminderEntity>> $completion) {
    final String _sql = "SELECT * FROM ReminderEntity WHERE enabled = 1 AND paused = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReminderEntity>>() {
      @Override
      @NonNull
      public List<ReminderEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMedicineId = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineId");
          final int _cursorIndexOfMedicineName = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineName");
          final int _cursorIndexOfTimesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "timesCsv");
          final int _cursorIndexOfDaysMask = CursorUtil.getColumnIndexOrThrow(_cursor, "daysMask");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "endDate");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfPaused = CursorUtil.getColumnIndexOrThrow(_cursor, "paused");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMedicineId;
            _tmpMedicineId = _cursor.getLong(_cursorIndexOfMedicineId);
            final String _tmpMedicineName;
            _tmpMedicineName = _cursor.getString(_cursorIndexOfMedicineName);
            final String _tmpTimesCsv;
            _tmpTimesCsv = _cursor.getString(_cursorIndexOfTimesCsv);
            final int _tmpDaysMask;
            _tmpDaysMask = _cursor.getInt(_cursorIndexOfDaysMask);
            final String _tmpStartDate;
            _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
            final String _tmpEndDate;
            _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            final boolean _tmpEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp != 0;
            final boolean _tmpPaused;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfPaused);
            _tmpPaused = _tmp_1 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ReminderEntity(_tmpId,_tmpMedicineId,_tmpMedicineName,_tmpTimesCsv,_tmpDaysMask,_tmpStartDate,_tmpEndDate,_tmpEnabled,_tmpPaused,_tmpUpdatedAt);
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
  public Flow<List<ReminderEventEntity>> reminderEvents() {
    final String _sql = "SELECT * FROM ReminderEventEntity ORDER BY scheduledTimeMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ReminderEventEntity"}, new Callable<List<ReminderEventEntity>>() {
      @Override
      @NonNull
      public List<ReminderEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReminderId = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderId");
          final int _cursorIndexOfMedicineId = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineId");
          final int _cursorIndexOfMedicineName = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineName");
          final int _cursorIndexOfScheduledTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledTimeMillis");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfActionTimeMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "actionTimeMillis");
          final List<ReminderEventEntity> _result = new ArrayList<ReminderEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReminderEventEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpReminderId;
            _tmpReminderId = _cursor.getLong(_cursorIndexOfReminderId);
            final long _tmpMedicineId;
            _tmpMedicineId = _cursor.getLong(_cursorIndexOfMedicineId);
            final String _tmpMedicineName;
            _tmpMedicineName = _cursor.getString(_cursorIndexOfMedicineName);
            final long _tmpScheduledTimeMillis;
            _tmpScheduledTimeMillis = _cursor.getLong(_cursorIndexOfScheduledTimeMillis);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final long _tmpActionTimeMillis;
            _tmpActionTimeMillis = _cursor.getLong(_cursorIndexOfActionTimeMillis);
            _item = new ReminderEventEntity(_tmpId,_tmpReminderId,_tmpMedicineId,_tmpMedicineName,_tmpScheduledTimeMillis,_tmpStatus,_tmpActionTimeMillis);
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
  public Flow<List<RecallAlertEntity>> recallAlerts() {
    final String _sql = "SELECT * FROM RecallAlertEntity ORDER BY reviewed ASC, createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"RecallAlertEntity"}, new Callable<List<RecallAlertEntity>>() {
      @Override
      @NonNull
      public List<RecallAlertEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMedicineId = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineId");
          final int _cursorIndexOfMedicineName = CursorUtil.getColumnIndexOrThrow(_cursor, "medicineName");
          final int _cursorIndexOfRecallBatch = CursorUtil.getColumnIndexOrThrow(_cursor, "recallBatch");
          final int _cursorIndexOfRecallName = CursorUtil.getColumnIndexOrThrow(_cursor, "recallName");
          final int _cursorIndexOfOutcome = CursorUtil.getColumnIndexOrThrow(_cursor, "outcome");
          final int _cursorIndexOfMatchingReasons = CursorUtil.getColumnIndexOrThrow(_cursor, "matchingReasons");
          final int _cursorIndexOfSource = CursorUtil.getColumnIndexOrThrow(_cursor, "source");
          final int _cursorIndexOfSourceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUrl");
          final int _cursorIndexOfReviewed = CursorUtil.getColumnIndexOrThrow(_cursor, "reviewed");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<RecallAlertEntity> _result = new ArrayList<RecallAlertEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RecallAlertEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpMedicineId;
            _tmpMedicineId = _cursor.getLong(_cursorIndexOfMedicineId);
            final String _tmpMedicineName;
            _tmpMedicineName = _cursor.getString(_cursorIndexOfMedicineName);
            final String _tmpRecallBatch;
            _tmpRecallBatch = _cursor.getString(_cursorIndexOfRecallBatch);
            final String _tmpRecallName;
            _tmpRecallName = _cursor.getString(_cursorIndexOfRecallName);
            final String _tmpOutcome;
            _tmpOutcome = _cursor.getString(_cursorIndexOfOutcome);
            final String _tmpMatchingReasons;
            _tmpMatchingReasons = _cursor.getString(_cursorIndexOfMatchingReasons);
            final String _tmpSource;
            _tmpSource = _cursor.getString(_cursorIndexOfSource);
            final String _tmpSourceUrl;
            _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl);
            final boolean _tmpReviewed;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfReviewed);
            _tmpReviewed = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new RecallAlertEntity(_tmpId,_tmpMedicineId,_tmpMedicineName,_tmpRecallBatch,_tmpRecallName,_tmpOutcome,_tmpMatchingReasons,_tmpSource,_tmpSourceUrl,_tmpReviewed,_tmpCreatedAt);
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
  public Flow<RecallSyncEntity> recallSync() {
    final String _sql = "SELECT * FROM RecallSyncEntity WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"RecallSyncEntity"}, new Callable<RecallSyncEntity>() {
      @Override
      @Nullable
      public RecallSyncEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDatasetVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "datasetVersion");
          final int _cursorIndexOfRecordCount = CursorUtil.getColumnIndexOrThrow(_cursor, "recordCount");
          final int _cursorIndexOfLastSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSyncedAt");
          final int _cursorIndexOfSourceSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceSummary");
          final RecallSyncEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpDatasetVersion;
            _tmpDatasetVersion = _cursor.getInt(_cursorIndexOfDatasetVersion);
            final int _tmpRecordCount;
            _tmpRecordCount = _cursor.getInt(_cursorIndexOfRecordCount);
            final long _tmpLastSyncedAt;
            _tmpLastSyncedAt = _cursor.getLong(_cursorIndexOfLastSyncedAt);
            final String _tmpSourceSummary;
            _tmpSourceSummary = _cursor.getString(_cursorIndexOfSourceSummary);
            _result = new RecallSyncEntity(_tmpId,_tmpDatasetVersion,_tmpRecordCount,_tmpLastSyncedAt,_tmpSourceSummary);
          } else {
            _result = null;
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
  public Object getRecallSyncOnce(final Continuation<? super RecallSyncEntity> $completion) {
    final String _sql = "SELECT * FROM RecallSyncEntity WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RecallSyncEntity>() {
      @Override
      @Nullable
      public RecallSyncEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDatasetVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "datasetVersion");
          final int _cursorIndexOfRecordCount = CursorUtil.getColumnIndexOrThrow(_cursor, "recordCount");
          final int _cursorIndexOfLastSyncedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSyncedAt");
          final int _cursorIndexOfSourceSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceSummary");
          final RecallSyncEntity _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final int _tmpDatasetVersion;
            _tmpDatasetVersion = _cursor.getInt(_cursorIndexOfDatasetVersion);
            final int _tmpRecordCount;
            _tmpRecordCount = _cursor.getInt(_cursorIndexOfRecordCount);
            final long _tmpLastSyncedAt;
            _tmpLastSyncedAt = _cursor.getLong(_cursorIndexOfLastSyncedAt);
            final String _tmpSourceSummary;
            _tmpSourceSummary = _cursor.getString(_cursorIndexOfSourceSummary);
            _result = new RecallSyncEntity(_tmpId,_tmpDatasetVersion,_tmpRecordCount,_tmpLastSyncedAt,_tmpSourceSummary);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private String __Outcome_enumToString(@NonNull final Outcome _value) {
    switch (_value) {
      case MATCH: return "MATCH";
      case NEAR_MATCH: return "NEAR_MATCH";
      case NOT_LISTED: return "NOT_LISTED";
      case INSUFFICIENT_DATA: return "INSUFFICIENT_DATA";
      default: throw new IllegalArgumentException("Can't convert enum to string, unknown enum value: " + _value);
    }
  }

  private Outcome __Outcome_stringToEnum(@NonNull final String _value) {
    switch (_value) {
      case "MATCH": return Outcome.MATCH;
      case "NEAR_MATCH": return Outcome.NEAR_MATCH;
      case "NOT_LISTED": return Outcome.NOT_LISTED;
      case "INSUFFICIENT_DATA": return Outcome.INSUFFICIENT_DATA;
      default: throw new IllegalArgumentException("Can't convert value to enum, unknown value: " + _value);
    }
  }
}
