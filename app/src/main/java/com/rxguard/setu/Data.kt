package com.rxguard.setu
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(
  primaryKeys = ["batch", "name"],
  indices = [Index(value = ["batch"])],
) data class Recall(val batch: String, val name: String, val reason: String,
  val source: String = "SAMPLE DATA (fictional)", val updated: String = "2026-12-28")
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
}
@Database(entities = [Recall::class, Check::class, Medicine::class], version = 4, exportSchema = false)
abstract class Db : RoomDatabase() {
  abstract fun dao(): RxDao
  companion object {
    @Volatile private var i: Db? = null
    fun get(c: Context) = i ?: synchronized(this) { i ?: Room.databaseBuilder(c.applicationContext, Db::class.java, "rx.db").addMigrations(upgrade, addIndices, addMedicineTable).build().also { i = it } }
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
val samples = listOf(
  Recall("DEMO-A1023", "Samplecet 500 mg Tablet", "Demo: failed dissolution test"),
  Recall("DEMO-B5580", "Testomox 250 mg Capsule", "Demo: failed assay"),
  Recall("DEMO-S0917", "Mockcough Syrup 100 ml", "Demo: contamination"))
