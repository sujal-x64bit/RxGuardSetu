package com.rxguard.setu;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class Db_Impl extends Db {
  private volatile RxDao _rxDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(6) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `Recall` (`batch` TEXT NOT NULL, `name` TEXT NOT NULL, `reason` TEXT NOT NULL, `source` TEXT NOT NULL, `updated` TEXT NOT NULL, `recallId` TEXT NOT NULL, `genericName` TEXT NOT NULL, `manufacturer` TEXT NOT NULL, `strength` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `recallStatus` TEXT NOT NULL, `sourceUrl` TEXT NOT NULL, PRIMARY KEY(`batch`, `name`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Recall_batch` ON `Recall` (`batch`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `Check` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `batch` TEXT NOT NULL, `expiry` TEXT NOT NULL, `outcome` TEXT NOT NULL, `time` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Check_time` ON `Check` (`time`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `Medicine` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `genericName` TEXT NOT NULL, `manufacturer` TEXT NOT NULL, `batch` TEXT NOT NULL, `strength` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `expiry` TEXT NOT NULL, `purchaseDate` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `notes` TEXT NOT NULL, `ocrExtracted` INTEGER NOT NULL, `userConfirmed` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_name_batch` ON `Medicine` (`name`, `batch`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_archived` ON `Medicine` (`archived`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ReminderEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `medicineName` TEXT NOT NULL, `timesCsv` TEXT NOT NULL, `daysMask` INTEGER NOT NULL, `startDate` TEXT NOT NULL, `endDate` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `paused` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`medicineId`) REFERENCES `Medicine`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ReminderEntity_medicineId` ON `ReminderEntity` (`medicineId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ReminderEventEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `reminderId` INTEGER NOT NULL, `medicineId` INTEGER NOT NULL, `medicineName` TEXT NOT NULL, `scheduledTimeMillis` INTEGER NOT NULL, `status` TEXT NOT NULL, `actionTimeMillis` INTEGER NOT NULL, FOREIGN KEY(`reminderId`) REFERENCES `ReminderEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ReminderEventEntity_reminderId_scheduledTimeMillis` ON `ReminderEventEntity` (`reminderId`, `scheduledTimeMillis`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ReminderEventEntity_medicineId` ON `ReminderEventEntity` (`medicineId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `RecallAlertEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medicineId` INTEGER NOT NULL, `medicineName` TEXT NOT NULL, `recallBatch` TEXT NOT NULL, `recallName` TEXT NOT NULL, `outcome` TEXT NOT NULL, `matchingReasons` TEXT NOT NULL, `source` TEXT NOT NULL, `sourceUrl` TEXT NOT NULL, `reviewed` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_RecallAlertEntity_medicineId_recallBatch_recallName` ON `RecallAlertEntity` (`medicineId`, `recallBatch`, `recallName`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `RecallSyncEntity` (`id` INTEGER NOT NULL, `datasetVersion` INTEGER NOT NULL, `recordCount` INTEGER NOT NULL, `lastSyncedAt` INTEGER NOT NULL, `sourceSummary` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4277a52019c2e8bb387a702117eb795e')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `Recall`");
        db.execSQL("DROP TABLE IF EXISTS `Check`");
        db.execSQL("DROP TABLE IF EXISTS `Medicine`");
        db.execSQL("DROP TABLE IF EXISTS `ReminderEntity`");
        db.execSQL("DROP TABLE IF EXISTS `ReminderEventEntity`");
        db.execSQL("DROP TABLE IF EXISTS `RecallAlertEntity`");
        db.execSQL("DROP TABLE IF EXISTS `RecallSyncEntity`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsRecall = new HashMap<String, TableInfo.Column>(12);
        _columnsRecall.put("batch", new TableInfo.Column("batch", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("name", new TableInfo.Column("name", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("reason", new TableInfo.Column("reason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("updated", new TableInfo.Column("updated", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("recallId", new TableInfo.Column("recallId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("genericName", new TableInfo.Column("genericName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("manufacturer", new TableInfo.Column("manufacturer", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("strength", new TableInfo.Column("strength", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("dosageForm", new TableInfo.Column("dosageForm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("recallStatus", new TableInfo.Column("recallStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("sourceUrl", new TableInfo.Column("sourceUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecall = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecall = new HashSet<TableInfo.Index>(1);
        _indicesRecall.add(new TableInfo.Index("index_Recall_batch", false, Arrays.asList("batch"), Arrays.asList("ASC")));
        final TableInfo _infoRecall = new TableInfo("Recall", _columnsRecall, _foreignKeysRecall, _indicesRecall);
        final TableInfo _existingRecall = TableInfo.read(db, "Recall");
        if (!_infoRecall.equals(_existingRecall)) {
          return new RoomOpenHelper.ValidationResult(false, "Recall(com.rxguard.setu.Recall).\n"
                  + " Expected:\n" + _infoRecall + "\n"
                  + " Found:\n" + _existingRecall);
        }
        final HashMap<String, TableInfo.Column> _columnsCheck = new HashMap<String, TableInfo.Column>(6);
        _columnsCheck.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCheck.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCheck.put("batch", new TableInfo.Column("batch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCheck.put("expiry", new TableInfo.Column("expiry", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCheck.put("outcome", new TableInfo.Column("outcome", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCheck.put("time", new TableInfo.Column("time", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCheck = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCheck = new HashSet<TableInfo.Index>(1);
        _indicesCheck.add(new TableInfo.Index("index_Check_time", false, Arrays.asList("time"), Arrays.asList("ASC")));
        final TableInfo _infoCheck = new TableInfo("Check", _columnsCheck, _foreignKeysCheck, _indicesCheck);
        final TableInfo _existingCheck = TableInfo.read(db, "Check");
        if (!_infoCheck.equals(_existingCheck)) {
          return new RoomOpenHelper.ValidationResult(false, "Check(com.rxguard.setu.Check).\n"
                  + " Expected:\n" + _infoCheck + "\n"
                  + " Found:\n" + _existingCheck);
        }
        final HashMap<String, TableInfo.Column> _columnsMedicine = new HashMap<String, TableInfo.Column>(15);
        _columnsMedicine.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("genericName", new TableInfo.Column("genericName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("manufacturer", new TableInfo.Column("manufacturer", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("batch", new TableInfo.Column("batch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("strength", new TableInfo.Column("strength", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("dosageForm", new TableInfo.Column("dosageForm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("expiry", new TableInfo.Column("expiry", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("purchaseDate", new TableInfo.Column("purchaseDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("quantity", new TableInfo.Column("quantity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("notes", new TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("ocrExtracted", new TableInfo.Column("ocrExtracted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("userConfirmed", new TableInfo.Column("userConfirmed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("archived", new TableInfo.Column("archived", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedicine.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedicine = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedicine = new HashSet<TableInfo.Index>(2);
        _indicesMedicine.add(new TableInfo.Index("index_Medicine_name_batch", false, Arrays.asList("name", "batch"), Arrays.asList("ASC", "ASC")));
        _indicesMedicine.add(new TableInfo.Index("index_Medicine_archived", false, Arrays.asList("archived"), Arrays.asList("ASC")));
        final TableInfo _infoMedicine = new TableInfo("Medicine", _columnsMedicine, _foreignKeysMedicine, _indicesMedicine);
        final TableInfo _existingMedicine = TableInfo.read(db, "Medicine");
        if (!_infoMedicine.equals(_existingMedicine)) {
          return new RoomOpenHelper.ValidationResult(false, "Medicine(com.rxguard.setu.Medicine).\n"
                  + " Expected:\n" + _infoMedicine + "\n"
                  + " Found:\n" + _existingMedicine);
        }
        final HashMap<String, TableInfo.Column> _columnsReminderEntity = new HashMap<String, TableInfo.Column>(10);
        _columnsReminderEntity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("medicineId", new TableInfo.Column("medicineId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("medicineName", new TableInfo.Column("medicineName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("timesCsv", new TableInfo.Column("timesCsv", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("daysMask", new TableInfo.Column("daysMask", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("startDate", new TableInfo.Column("startDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("endDate", new TableInfo.Column("endDate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("enabled", new TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("paused", new TableInfo.Column("paused", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEntity.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReminderEntity = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysReminderEntity.add(new TableInfo.ForeignKey("Medicine", "CASCADE", "NO ACTION", Arrays.asList("medicineId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesReminderEntity = new HashSet<TableInfo.Index>(1);
        _indicesReminderEntity.add(new TableInfo.Index("index_ReminderEntity_medicineId", false, Arrays.asList("medicineId"), Arrays.asList("ASC")));
        final TableInfo _infoReminderEntity = new TableInfo("ReminderEntity", _columnsReminderEntity, _foreignKeysReminderEntity, _indicesReminderEntity);
        final TableInfo _existingReminderEntity = TableInfo.read(db, "ReminderEntity");
        if (!_infoReminderEntity.equals(_existingReminderEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "ReminderEntity(com.rxguard.setu.ReminderEntity).\n"
                  + " Expected:\n" + _infoReminderEntity + "\n"
                  + " Found:\n" + _existingReminderEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsReminderEventEntity = new HashMap<String, TableInfo.Column>(7);
        _columnsReminderEventEntity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("reminderId", new TableInfo.Column("reminderId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("medicineId", new TableInfo.Column("medicineId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("medicineName", new TableInfo.Column("medicineName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("scheduledTimeMillis", new TableInfo.Column("scheduledTimeMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminderEventEntity.put("actionTimeMillis", new TableInfo.Column("actionTimeMillis", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReminderEventEntity = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysReminderEventEntity.add(new TableInfo.ForeignKey("ReminderEntity", "CASCADE", "NO ACTION", Arrays.asList("reminderId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesReminderEventEntity = new HashSet<TableInfo.Index>(2);
        _indicesReminderEventEntity.add(new TableInfo.Index("index_ReminderEventEntity_reminderId_scheduledTimeMillis", true, Arrays.asList("reminderId", "scheduledTimeMillis"), Arrays.asList("ASC", "ASC")));
        _indicesReminderEventEntity.add(new TableInfo.Index("index_ReminderEventEntity_medicineId", false, Arrays.asList("medicineId"), Arrays.asList("ASC")));
        final TableInfo _infoReminderEventEntity = new TableInfo("ReminderEventEntity", _columnsReminderEventEntity, _foreignKeysReminderEventEntity, _indicesReminderEventEntity);
        final TableInfo _existingReminderEventEntity = TableInfo.read(db, "ReminderEventEntity");
        if (!_infoReminderEventEntity.equals(_existingReminderEventEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "ReminderEventEntity(com.rxguard.setu.ReminderEventEntity).\n"
                  + " Expected:\n" + _infoReminderEventEntity + "\n"
                  + " Found:\n" + _existingReminderEventEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsRecallAlertEntity = new HashMap<String, TableInfo.Column>(11);
        _columnsRecallAlertEntity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("medicineId", new TableInfo.Column("medicineId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("medicineName", new TableInfo.Column("medicineName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("recallBatch", new TableInfo.Column("recallBatch", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("recallName", new TableInfo.Column("recallName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("outcome", new TableInfo.Column("outcome", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("matchingReasons", new TableInfo.Column("matchingReasons", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("sourceUrl", new TableInfo.Column("sourceUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("reviewed", new TableInfo.Column("reviewed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallAlertEntity.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecallAlertEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecallAlertEntity = new HashSet<TableInfo.Index>(1);
        _indicesRecallAlertEntity.add(new TableInfo.Index("index_RecallAlertEntity_medicineId_recallBatch_recallName", true, Arrays.asList("medicineId", "recallBatch", "recallName"), Arrays.asList("ASC", "ASC", "ASC")));
        final TableInfo _infoRecallAlertEntity = new TableInfo("RecallAlertEntity", _columnsRecallAlertEntity, _foreignKeysRecallAlertEntity, _indicesRecallAlertEntity);
        final TableInfo _existingRecallAlertEntity = TableInfo.read(db, "RecallAlertEntity");
        if (!_infoRecallAlertEntity.equals(_existingRecallAlertEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "RecallAlertEntity(com.rxguard.setu.RecallAlertEntity).\n"
                  + " Expected:\n" + _infoRecallAlertEntity + "\n"
                  + " Found:\n" + _existingRecallAlertEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsRecallSyncEntity = new HashMap<String, TableInfo.Column>(5);
        _columnsRecallSyncEntity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallSyncEntity.put("datasetVersion", new TableInfo.Column("datasetVersion", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallSyncEntity.put("recordCount", new TableInfo.Column("recordCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallSyncEntity.put("lastSyncedAt", new TableInfo.Column("lastSyncedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecallSyncEntity.put("sourceSummary", new TableInfo.Column("sourceSummary", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecallSyncEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecallSyncEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRecallSyncEntity = new TableInfo("RecallSyncEntity", _columnsRecallSyncEntity, _foreignKeysRecallSyncEntity, _indicesRecallSyncEntity);
        final TableInfo _existingRecallSyncEntity = TableInfo.read(db, "RecallSyncEntity");
        if (!_infoRecallSyncEntity.equals(_existingRecallSyncEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "RecallSyncEntity(com.rxguard.setu.RecallSyncEntity).\n"
                  + " Expected:\n" + _infoRecallSyncEntity + "\n"
                  + " Found:\n" + _existingRecallSyncEntity);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "4277a52019c2e8bb387a702117eb795e", "8d2b39875f9b2cd3f60c083dfd13f3ac");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "Recall","Check","Medicine","ReminderEntity","ReminderEventEntity","RecallAlertEntity","RecallSyncEntity");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `Recall`");
      _db.execSQL("DELETE FROM `Check`");
      _db.execSQL("DELETE FROM `Medicine`");
      _db.execSQL("DELETE FROM `ReminderEntity`");
      _db.execSQL("DELETE FROM `ReminderEventEntity`");
      _db.execSQL("DELETE FROM `RecallAlertEntity`");
      _db.execSQL("DELETE FROM `RecallSyncEntity`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(RxDao.class, RxDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public RxDao dao() {
    if (_rxDao != null) {
      return _rxDao;
    } else {
      synchronized(this) {
        if(_rxDao == null) {
          _rxDao = new RxDao_Impl(this);
        }
        return _rxDao;
      }
    }
  }
}
