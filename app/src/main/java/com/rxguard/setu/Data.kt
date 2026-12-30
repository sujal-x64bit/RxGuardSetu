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
@Dao interface RxDao {
  @Query("SELECT * FROM Recall") fun recalls(): Flow<List<Recall>>
  @Query("SELECT * FROM `Check` ORDER BY time DESC") fun history(): Flow<List<Check>>
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun seed(r: List<Recall>)
  @Insert suspend fun add(c: Check)
}
@Database(entities = [Recall::class, Check::class], version = 3, exportSchema = false)
abstract class Db : RoomDatabase() {
  abstract fun dao(): RxDao
  companion object {
    @Volatile private var i: Db? = null
    fun get(c: Context) = i ?: synchronized(this) { i ?: Room.databaseBuilder(c.applicationContext, Db::class.java, "rx.db").addMigrations(upgrade, addIndices).build().also { i = it } }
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
val samples = listOf(
  Recall("DEMO-A1023", "Samplecet 500 mg Tablet", "Demo: failed dissolution test"),
  Recall("DEMO-B5580", "Testomox 250 mg Capsule", "Demo: failed assay"),
  Recall("DEMO-S0917", "Mockcough Syrup 100 ml", "Demo: contamination"))
