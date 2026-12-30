package com.rxguard.setu
import android.app.Application
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Application.prefs by preferencesDataStore("prefs")
private val LANG = intPreferencesKey("lang")
data class Verdict(val outcome: Outcome, val records: List<Recall>)

sealed interface Notice {
  data object None : Notice
  data class Imported(val count: Int) : Notice
  data object Rejected : Notice
  data object Unreadable : Notice
}

class Vm(private val app: Application) : AndroidViewModel(app) {
  private val dao = Db.get(app).dao()
  val recalls = dao.recalls().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val history = dao.history().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
  val lang = app.prefs.data.map { (it[LANG] ?: 0).coerceIn(0, 2) }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
  var label by mutableStateOf(Label("", "", ""))
  var verdict by mutableStateOf<Verdict?>(null)
  var notice by mutableStateOf<Notice>(Notice.None)
  init { viewModelScope.launch { dao.seed(samples) } }
  fun setLang(i: Int) = viewModelScope.launch { app.prefs.edit { it[LANG] = i.coerceIn(0, 2) } }
  fun import(uri: android.net.Uri) = viewModelScope.launch {
    notice = try {
      val text = withContext(Dispatchers.IO) { app.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() } }
      val rows = parseCsv(text)
      if (rows == null) Notice.Rejected
      else {
        dao.seed(rows.map { Recall(it[0], it[1], it[2], it[3], it[4]) })
        verdict = null
        Notice.Imported(rows.size)
      }
    } catch (e: Exception) {
      Notice.Unreadable
    }
  }
  fun edit(l: Label) { label = l; verdict = null }
  fun verify() {
    val l = label
    if (norm(l.batch).isEmpty() || recalls.value.isEmpty()) return
    val hits = recalls.value.map { it to compare(l.name, l.batch, it.name, it.batch) }.filter { it.second != Outcome.NOT_LISTED }
    val best = hits.minOfOrNull { it.second } ?: Outcome.NOT_LISTED
    verdict = Verdict(best, hits.filter { it.second == best }.map { it.first })
    viewModelScope.launch { dao.add(Check(name = l.name, batch = l.batch, expiry = l.expiry, outcome = best)) }
  }
}
