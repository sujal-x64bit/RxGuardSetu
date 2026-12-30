package com.rxguard.setu
import android.app.Application
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Application.prefs by preferencesDataStore("prefs")
private val LANG = intPreferencesKey("lang")
private val WARN_DAYS = intPreferencesKey("warn_days")
data class Verdict(val outcome: Outcome, val records: List<Recall>)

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
    val result = withContext(Dispatchers.IO) { cabinetRepo.save(medicine, quantityText, allowDuplicate) }
    onResult(result)
  }
  fun updateMedicineQuantity(id: Long, newQuantity: Int) = viewModelScope.launch(Dispatchers.IO) {
    cabinetRepo.updateQuantity(id, newQuantity)
  }
  fun setMedicineArchived(id: Long, archived: Boolean) = viewModelScope.launch(Dispatchers.IO) {
    cabinetRepo.setArchived(id, archived)
  }
  fun deleteMedicine(id: Long) = viewModelScope.launch(Dispatchers.IO) {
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
        dao.seed(rows.map { Recall(it[0], it[1], it[2], it[3], it[4]) })
        verdict = null
        Notice.Imported(rows.size)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      Notice.Unreadable
    }
  }
  fun edit(l: Label) { label = l; verdict = null }
  fun verify() {
    val l = label
    val currentRecalls = recalls.value
    if (norm(l.batch).isEmpty() || currentRecalls.isEmpty()) return
    viewModelScope.launch {
      val (best, matchedRecords) = withContext(Dispatchers.Default) {
        val hits = currentRecalls.map { it to compare(l.name, l.batch, it.name, it.batch) }
          .filter { it.second != Outcome.NOT_LISTED }
        val outcome = hits.minOfOrNull { it.second } ?: Outcome.NOT_LISTED
        outcome to hits.filter { it.second == outcome }.map { it.first }
      }
      verdict = Verdict(best, matchedRecords)
      dao.add(Check(name = l.name, batch = l.batch, expiry = l.expiry, outcome = best))
    }
  }
}
