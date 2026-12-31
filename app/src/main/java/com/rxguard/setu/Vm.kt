package com.rxguard.setu
import android.app.Application
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.*
import com.rxguard.setu.data.*
import com.rxguard.setu.features.cabinet.*
import com.rxguard.setu.features.recall.*
import com.rxguard.setu.features.reminders.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Application.prefs by preferencesDataStore("prefs")
private val LANG = intPreferencesKey("lang")
private val WARN_DAYS = intPreferencesKey("warn_days")
data class Verdict(
  val outcome: Outcome,
  val records: List<Recall>,
  val evaluations: List<MatchEvaluation> = emptyList(),
)

sealed interface Notice {
  data object None : Notice
  data class Imported(val count: Int) : Notice
  data object Rejected : Notice
  data object Unreadable : Notice
}

class Vm(private val app: Application) : AndroidViewModel(app) {
  private val dao = Db.get(app).dao()
  private val cabinetRepo = CabinetRepository(dao)
  private val reminderRepo = ReminderRepository(dao, AndroidReminderScheduler(app))
  val recalls = dao.recalls().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val history = dao.history().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val medicines = cabinetRepo.medicines.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val reminders = reminderRepo.reminders.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val reminderEvents = reminderRepo.events.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val recallAlerts = dao.recallAlerts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val recallSync = dao.recallSync().stateIn(viewModelScope, SharingStarted.Eagerly, null)
  val lang = app.prefs.data.map { (it[LANG] ?: 0).coerceIn(0, 2) }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
  val warningDays = app.prefs.data.map { (it[WARN_DAYS] ?: 30).coerceIn(7, 180) }.stateIn(viewModelScope, SharingStarted.Eagerly, 30)
  var label by mutableStateOf(Label("", "", ""))
  var verdict by mutableStateOf<Verdict?>(null)
  var notice by mutableStateOf<Notice>(Notice.None)
  init { viewModelScope.launch { dao.seed(samples) } }
  fun setLang(i: Int) = viewModelScope.launch { app.prefs.edit { it[LANG] = i.coerceIn(0, 2) } }
  fun setWarningDays(days: Int) = viewModelScope.launch { app.prefs.edit { it[WARN_DAYS] = days.coerceIn(7, 180) } }
  fun saveMedicine(
    medicine: Medicine,
    quantityText: String,
    allowDuplicate: Boolean = false,
    onResult: (SaveMedicineResult) -> Unit,
  ) = viewModelScope.launch {
    val result = withContext(Dispatchers.IO) {
      val res = cabinetRepo.save(medicine, quantityText, allowDuplicate)
      if (res is SaveMedicineResult.Saved && !medicine.archived) {
        checkMedicineAgainstRecalls(medicine.copy(id = res.id), recalls.value)
      }
      res
    }
    onResult(result)
  }
  fun updateMedicineQuantity(id: Long, newQuantity: Int) = viewModelScope.launch(Dispatchers.IO) {
    cabinetRepo.updateQuantity(id, newQuantity)
  }
  fun setMedicineArchived(id: Long, archived: Boolean) = viewModelScope.launch(Dispatchers.IO) {
    cabinetRepo.setArchived(id, archived)
  }
  fun deleteMedicine(id: Long) = viewModelScope.launch(Dispatchers.IO) {
    reminderRepo.cancelForMedicine(id)
    cabinetRepo.delete(id)
  }
  fun saveReminder(reminder: ReminderEntity, onSaved: () -> Unit) = viewModelScope.launch {
    withContext(Dispatchers.IO) { reminderRepo.save(reminder) }
    onSaved()
  }
  fun setReminderEnabled(reminder: ReminderEntity, enabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
    reminderRepo.setEnabled(reminder, enabled)
  }
  fun setReminderPaused(reminder: ReminderEntity, paused: Boolean) = viewModelScope.launch(Dispatchers.IO) {
    reminderRepo.setPaused(reminder, paused)
  }
  fun deleteReminder(id: Long) = viewModelScope.launch(Dispatchers.IO) {
    reminderRepo.delete(id)
  }
  fun recordReminderAction(
    reminderId: Long,
    medicineId: Long,
    medicineName: String,
    scheduledTimeMillis: Long,
    status: ReminderStatus,
  ) = viewModelScope.launch(Dispatchers.IO) {
    reminderRepo.recordEvent(reminderId, medicineId, medicineName, scheduledTimeMillis, status)
  }
  fun import(uri: android.net.Uri) = viewModelScope.launch {
    notice = try {
      val rows = withContext(Dispatchers.IO) {
        val stream = app.contentResolver.openInputStream(uri) ?: return@withContext null
        val text = stream.bufferedReader().use { it.readText() }
        parseCsv(text)
      }
      if (rows == null) {
        Notice.Rejected
      } else {
        val importedRecalls = rows.map { r ->
          Recall(
            batch = r[0],
            name = r[1],
            reason = r[2],
            source = r[3],
            updated = r[4],
            recallId = r.getOrElse(5) { "" },
            genericName = r.getOrElse(6) { "" },
            manufacturer = r.getOrElse(7) { "" },
            strength = r.getOrElse(8) { "" },
            dosageForm = r.getOrElse(9) { "" },
            recallStatus = r.getOrElse(10) { "ACTIVE" },
            sourceUrl = r.getOrElse(11) { "" },
          )
        }
        withContext(Dispatchers.IO) {
          dao.seed(importedRecalls)
          val prevSync = dao.getRecallSyncOnce()
          dao.upsertRecallSync(
            RecallSyncEntity(
              datasetVersion = (prevSync?.datasetVersion ?: 0) + 1,
              recordCount = importedRecalls.size,
              lastSyncedAt = System.currentTimeMillis(),
              sourceSummary = importedRecalls.firstOrNull()?.source ?: "CSV",
            ),
          )
          val activeMeds = dao.activeMedicines()
          for (med in activeMeds) {
            checkMedicineAgainstRecalls(med, importedRecalls)
          }
        }
        verdict = null
        Notice.Imported(rows.size)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      Notice.Unreadable
    }
  }
  fun markRecallAlertReviewed(id: Long) = viewModelScope.launch(Dispatchers.IO) {
    dao.markRecallAlertReviewed(id)
  }
  fun exportCabinetCsv(uri: android.net.Uri, onDone: (Boolean) -> Unit) = viewModelScope.launch {
    val ok = withContext(Dispatchers.IO) {
      runCatching {
        val meds = medicines.value
        val csv = buildString {
          appendLine("name,genericName,manufacturer,batch,strength,dosageForm,expiry,purchaseDate,quantity,notes,archived")
          for (m in meds) {
            fun esc(s: String) = "\"${s.replace("\"", "\"\"")}\""
            appendLine("${esc(m.name)},${esc(m.genericName)},${esc(m.manufacturer)},${esc(m.batch)},${esc(m.strength)},${esc(m.dosageForm)},${esc(m.expiry)},${esc(m.purchaseDate)},${m.quantity},${esc(m.notes)},${m.archived}")
          }
        }
        app.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(csv) } ?: return@runCatching false
        true
      }.getOrDefault(false)
    }
    onDone(ok)
  }
  private suspend fun checkMedicineAgainstRecalls(med: Medicine, recallList: List<Recall>) {
    val medLabel = Label(
      name = med.name,
      batch = med.batch,
      expiry = med.expiry,
      genericName = med.genericName,
      manufacturer = med.manufacturer,
      strength = med.strength,
      dosageForm = med.dosageForm,
    )
    for (rec in recallList) {
      val eval = evaluateRecall(medLabel, rec)
      if (eval.outcome == Outcome.MATCH || eval.outcome == Outcome.NEAR_MATCH) {
        dao.insertRecallAlert(
          RecallAlertEntity(
            medicineId = med.id,
            medicineName = med.name,
            recallBatch = rec.batch,
            recallName = rec.name,
            outcome = eval.outcome.name,
            matchingReasons = eval.explanation,
            source = rec.source,
            sourceUrl = rec.sourceUrl,
          ),
        )
      }
    }
  }
  fun clearAllUserData(onDone: () -> Unit) = viewModelScope.launch {
    withContext(Dispatchers.IO) {
      reminderRepo.cancelAll()
      dao.clearRecallAlerts()
      dao.clearReminders()
      dao.clearMedicines()
      dao.clearHistory()
    }
    verdict = null
    onDone()
  }
  fun edit(l: Label) { label = l; verdict = null }
  fun verify() {
    val l = label
    val currentRecalls = recalls.value
    if (norm(l.batch).isEmpty()) {
      verdict = Verdict(Outcome.INSUFFICIENT_DATA, emptyList(), listOf(evaluateRecall(l, Recall("", "", ""))))
      return
    }
    if (currentRecalls.isEmpty()) return
    viewModelScope.launch {
      val (best, matchedRecords, evals) = withContext(Dispatchers.Default) {
        val evaluated = currentRecalls.map { it to evaluateRecall(l, it) }
        val hits = evaluated.filter { it.second.outcome == Outcome.MATCH || it.second.outcome == Outcome.NEAR_MATCH }
        val outcome = hits.minOfOrNull { it.second.outcome } ?: Outcome.NOT_LISTED
        val topHits = hits.filter { it.second.outcome == outcome }
        Triple(outcome, topHits.map { it.first }, topHits.map { it.second })
      }
      verdict = Verdict(best, matchedRecords, evals)
      dao.add(Check(name = l.name, batch = l.batch, expiry = l.expiry, outcome = best))
    }
  }
}
