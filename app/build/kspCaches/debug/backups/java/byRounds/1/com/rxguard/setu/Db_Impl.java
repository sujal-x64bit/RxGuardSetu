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
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `Recall` (`batch` TEXT NOT NULL, `name` TEXT NOT NULL, `reason` TEXT NOT NULL, `source` TEXT NOT NULL, `updated` TEXT NOT NULL, PRIMARY KEY(`batch`, `name`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Recall_batch` ON `Recall` (`batch`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `Check` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `batch` TEXT NOT NULL, `expiry` TEXT NOT NULL, `outcome` TEXT NOT NULL, `time` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Check_time` ON `Check` (`time`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `Medicine` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `genericName` TEXT NOT NULL, `manufacturer` TEXT NOT NULL, `batch` TEXT NOT NULL, `strength` TEXT NOT NULL, `dosageForm` TEXT NOT NULL, `expiry` TEXT NOT NULL, `purchaseDate` TEXT NOT NULL, `quantity` INTEGER NOT NULL, `notes` TEXT NOT NULL, `ocrExtracted` INTEGER NOT NULL, `userConfirmed` INTEGER NOT NULL, `archived` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_name_batch` ON `Medicine` (`name`, `batch`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_archived` ON `Medicine` (`archived`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '6fe336f5da3cdeb339bed27d79be5257')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `Recall`");
        db.execSQL("DROP TABLE IF EXISTS `Check`");
        db.execSQL("DROP TABLE IF EXISTS `Medicine`");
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
        final HashMap<String, TableInfo.Column> _columnsRecall = new HashMap<String, TableInfo.Column>(5);
        _columnsRecall.put("batch", new TableInfo.Column("batch", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("name", new TableInfo.Column("name", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("reason", new TableInfo.Column("reason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("source", new TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecall.put("updated", new TableInfo.Column("updated", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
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
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "6fe336f5da3cdeb339bed27d79be5257", "66e75814e485855fbbd5a9e5bdb85dbe");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "Recall","Check","Medicine");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `Recall`");
      _db.execSQL("DELETE FROM `Check`");
      _db.execSQL("DELETE FROM `Medicine`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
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
