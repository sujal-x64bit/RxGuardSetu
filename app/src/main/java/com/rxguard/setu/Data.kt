package com.rxguard.setu
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(
  primaryKeys = ["batch", "name"],
  indices = [Index(value = ["batch"])],
)
data class Recall(
  val batch: String,
  val name: String,
  val reason: String,
  val source: String = "SAMPLE DATA (fictional)",
  val updated: String = "2026-12-28",
  val recallId: String = "",
  val genericName: String = "",
  val manufacturer: String = "",
  val strength: String = "",
  val dosageForm: String = "",
  val recallStatus: String = "ACTIVE",
  val sourceUrl: String = "",
)

@Entity(
  indices = [Index(value = ["medicineId", "recallBatch", "recallName"], unique = true)],
)
data class RecallAlertEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val medicineId: Long,
  val medicineName: String,
  val recallBatch: String,
  val recallName: String,
  val outcome: String,
  val matchingReasons: String,
  val source: String,
  val sourceUrl: String = "",
  val reviewed: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity
data class RecallSyncEntity(
  @PrimaryKey val id: Int = 1,
  val datasetVersion: Int = 1,
  val recordCount: Int = 0,
  val lastSyncedAt: Long = System.currentTimeMillis(),
  val sourceSummary: String = "",
)
@Entity(indices = [Index(value = ["time"])]) data class Check(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val batch: String,
  val expiry: String, val outcome: Outcome, val time: Long = System.currentTimeMillis())
@Entity(
  indices = [Index(value = ["name", "batch"]), Index(value = ["archived"])],
)
data class Medicine(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val genericName: String = "",
  val manufacturer: String,
  val batch: String = "",
  val strength: String = "",
  val dosageForm: String = "",
  val expiry: String,
  val purchaseDate: String = "",
  val quantity: Int,
  val notes: String = "",
  val ocrExtracted: Boolean = false,
  val userConfirmed: Boolean = true,
  val archived: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)
@Entity(
  foreignKeys = [
    ForeignKey(
      entity = Medicine::class,
      parentColumns = ["id"],
      childColumns = ["medicineId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["medicineId"])],
)
data class ReminderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val medicineId: Long,
  val medicineName: String,
  val timesCsv: String,
  val daysMask: Int = 127,
  val startDate: String,
  val endDate: String = "",
  val enabled: Boolean = true,
  val paused: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
  foreignKeys = [
    ForeignKey(
      entity = ReminderEntity::class,
      parentColumns = ["id"],
      childColumns = ["reminderId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["reminderId", "scheduledTimeMillis"], unique = true), Index(value = ["medicineId"])],
)
data class ReminderEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val reminderId: Long,
  val medicineId: Long,
  val medicineName: String,
  val scheduledTimeMillis: Long,
  val status: String,
  val actionTimeMillis: Long = System.currentTimeMillis(),
)

@Dao interface RxDao {
  @Query("SELECT * FROM Recall") fun recalls(): Flow<List<Recall>>
  @Query("SELECT * FROM `Check` ORDER BY time DESC") fun history(): Flow<List<Check>>
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun seed(r: List<Recall>)
  @Insert suspend fun add(c: Check)
  @Query("SELECT * FROM Medicine ORDER BY archived ASC, updatedAt DESC") fun medicines(): Flow<List<Medicine>>
  @Query("SELECT * FROM Medicine WHERE archived = 0") suspend fun activeMedicines(): List<Medicine>
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertMedicine(m: Medicine): Long
  @Query("UPDATE Medicine SET quantity = :quantity, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateMedicineQuantity(id: Long, quantity: Int, updatedAt: Long = System.currentTimeMillis())
  @Query("UPDATE Medicine SET archived = :archived, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setMedicineArchived(id: Long, archived: Boolean, updatedAt: Long = System.currentTimeMillis())
  @Query("DELETE FROM Medicine WHERE id = :id") suspend fun deleteMedicine(id: Long)
  @Query("SELECT * FROM ReminderEntity ORDER BY updatedAt DESC") fun reminders(): Flow<List<ReminderEntity>>
  @Query("SELECT * FROM ReminderEntity WHERE enabled = 1 AND paused = 0") suspend fun activeReminders(): List<ReminderEntity>
  @Query("SELECT id FROM ReminderEntity WHERE medicineId = :medicineId") suspend fun reminderIdsForMedicine(medicineId: Long): List<Long>
  @Query("SELECT id FROM ReminderEntity") suspend fun allReminderIds(): List<Long>
  @Query("SELECT EXISTS(SELECT 1 FROM ReminderEntity WHERE id = :id)") suspend fun reminderExists(id: Long): Boolean
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertReminder(r: ReminderEntity): Long
  @Query("UPDATE ReminderEntity SET enabled = :enabled, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setReminderEnabled(id: Long, enabled: Boolean, updatedAt: Long = System.currentTimeMillis())
  @Query("UPDATE ReminderEntity SET paused = :paused, updatedAt = :updatedAt WHERE id = :id")
  suspend fun setReminderPaused(id: Long, paused: Boolean, updatedAt: Long = System.currentTimeMillis())
  @Query("DELETE FROM ReminderEntity WHERE id = :id") suspend fun deleteReminder(id: Long)
  @Query("SELECT * FROM ReminderEventEntity ORDER BY scheduledTimeMillis DESC") fun reminderEvents(): Flow<List<ReminderEventEntity>>
  @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertReminderEvent(e: ReminderEventEntity): Long
  @Query("UPDATE ReminderEventEntity SET status = :status, actionTimeMillis = :actionTimeMillis WHERE reminderId = :reminderId AND scheduledTimeMillis = :scheduledTimeMillis")
  suspend fun updateReminderEventStatus(reminderId: Long, scheduledTimeMillis: Long, status: String, actionTimeMillis: Long = System.currentTimeMillis())
  @Query("SELECT * FROM RecallAlertEntity ORDER BY reviewed ASC, createdAt DESC") fun recallAlerts(): Flow<List<RecallAlertEntity>>
  @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertRecallAlert(alert: RecallAlertEntity): Long
  @Query("UPDATE RecallAlertEntity SET reviewed = 1 WHERE id = :id") suspend fun markRecallAlertReviewed(id: Long)
  @Query("SELECT * FROM RecallSyncEntity WHERE id = 1") fun recallSync(): Flow<RecallSyncEntity?>
  @Query("SELECT * FROM RecallSyncEntity WHERE id = 1") suspend fun getRecallSyncOnce(): RecallSyncEntity?
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertRecallSync(sync: RecallSyncEntity)
  @Query("DELETE FROM `Check`") suspend fun clearHistory()
  @Query("DELETE FROM Medicine") suspend fun clearMedicines()
  @Query("DELETE FROM ReminderEntity") suspend fun clearReminders()
  @Query("DELETE FROM RecallAlertEntity") suspend fun clearRecallAlerts()
}
@Database(entities = [Recall::class, Check::class, Medicine::class, ReminderEntity::class, ReminderEventEntity::class, RecallAlertEntity::class, RecallSyncEntity::class], version = 6, exportSchema = false)
abstract class Db : RoomDatabase() {
  abstract fun dao(): RxDao
  companion object {
    @Volatile private var i: Db? = null
    fun get(c: Context) = i ?: synchronized(this) { i ?: Room.databaseBuilder(c.applicationContext, Db::class.java, "rx.db").addMigrations(upgrade, addIndices, addMedicineTable, addReminderTables, addRecallMonitoring).build().also { i = it } }
  }
}
// Rebuilds the recall table (samples are re-seeded); history is kept.
private val upgrade = object : androidx.room.migration.Migration(1, 2) {
  override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
    db.execSQL("DROP TABLE Recall")
    db.execSQL("CREATE TABLE Recall (`batch` TEXT NOT NULL, `name` TEXT NOT NULL, `reason` TEXT NOT NULL, `source` TEXT NOT NULL, `updated` TEXT NOT NULL, PRIMARY KEY(`batch`, `name`))")
  }
}
private val addIndices = object : androidx.room.migration.Migration(2, 3) {
  override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_Recall_batch` ON `Recall` (`batch`)")
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_Check_time` ON `Check` (`time`)")
  }
}
private val addMedicineTable = object : androidx.room.migration.Migration(3, 4) {
  override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `Medicine` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `name` TEXT NOT NULL,
        `genericName` TEXT NOT NULL,
        `manufacturer` TEXT NOT NULL,
        `batch` TEXT NOT NULL,
        `strength` TEXT NOT NULL,
        `dosageForm` TEXT NOT NULL,
        `expiry` TEXT NOT NULL,
        `purchaseDate` TEXT NOT NULL,
        `quantity` INTEGER NOT NULL,
        `notes` TEXT NOT NULL,
        `ocrExtracted` INTEGER NOT NULL,
        `userConfirmed` INTEGER NOT NULL,
        `archived` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL
      )
      """.trimIndent(),
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_name_batch` ON `Medicine` (`name`, `batch`)")
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_Medicine_archived` ON `Medicine` (`archived`)")
  }
}
private val addReminderTables = object : androidx.room.migration.Migration(4, 5) {
  override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `ReminderEntity` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `medicineId` INTEGER NOT NULL,
        `medicineName` TEXT NOT NULL,
        `timesCsv` TEXT NOT NULL,
        `daysMask` INTEGER NOT NULL,
        `startDate` TEXT NOT NULL,
        `endDate` TEXT NOT NULL,
        `enabled` INTEGER NOT NULL,
        `paused` INTEGER NOT NULL,
        `updatedAt` INTEGER NOT NULL,
        FOREIGN KEY(`medicineId`) REFERENCES `Medicine`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
      )
      """.trimIndent(),
    )
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_ReminderEntity_medicineId` ON `ReminderEntity` (`medicineId`)")
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `ReminderEventEntity` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `reminderId` INTEGER NOT NULL,
        `medicineId` INTEGER NOT NULL,
        `medicineName` TEXT NOT NULL,
        `scheduledTimeMillis` INTEGER NOT NULL,
        `status` TEXT NOT NULL,
        `actionTimeMillis` INTEGER NOT NULL,
        FOREIGN KEY(`reminderId`) REFERENCES `ReminderEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
      )
      """.trimIndent(),
    )
    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_ReminderEventEntity_reminderId_scheduledTimeMillis` ON `ReminderEventEntity` (`reminderId`, `scheduledTimeMillis`)")
    db.execSQL("CREATE INDEX IF NOT EXISTS `index_ReminderEventEntity_medicineId` ON `ReminderEventEntity` (`medicineId`)")
  }
}
private val addRecallMonitoring = object : androidx.room.migration.Migration(5, 6) {
  override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `recallId` TEXT NOT NULL DEFAULT ''")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `genericName` TEXT NOT NULL DEFAULT ''")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `manufacturer` TEXT NOT NULL DEFAULT ''")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `strength` TEXT NOT NULL DEFAULT ''")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `dosageForm` TEXT NOT NULL DEFAULT ''")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `recallStatus` TEXT NOT NULL DEFAULT 'ACTIVE'")
    db.execSQL("ALTER TABLE `Recall` ADD COLUMN `sourceUrl` TEXT NOT NULL DEFAULT ''")
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `RecallAlertEntity` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `medicineId` INTEGER NOT NULL,
        `medicineName` TEXT NOT NULL,
        `recallBatch` TEXT NOT NULL,
        `recallName` TEXT NOT NULL,
        `outcome` TEXT NOT NULL,
        `matchingReasons` TEXT NOT NULL,
        `source` TEXT NOT NULL,
        `sourceUrl` TEXT NOT NULL,
        `reviewed` INTEGER NOT NULL,
        `createdAt` INTEGER NOT NULL
      )
      """.trimIndent(),
    )
    db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_RecallAlertEntity_medicineId_recallBatch_recallName` ON `RecallAlertEntity` (`medicineId`, `recallBatch`, `recallName`)")
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `RecallSyncEntity` (
        `id` INTEGER NOT NULL PRIMARY KEY,
        `datasetVersion` INTEGER NOT NULL,
        `recordCount` INTEGER NOT NULL,
        `lastSyncedAt` INTEGER NOT NULL,
        `sourceSummary` TEXT NOT NULL
      )
      """.trimIndent(),
    )
  }
}
val samples = listOf(
  Recall("DEMO-A1023", "Samplecet 500 mg Tablet", "Demo: failed dissolution test"),
  Recall("DEMO-B5580", "Testomox 250 mg Capsule", "Demo: failed assay"),
  Recall("DEMO-S0917", "Mockcough Syrup 100 ml", "Demo: contamination"))
