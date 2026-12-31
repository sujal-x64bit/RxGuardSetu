package com.rxguard.setu

import com.rxguard.setu.core.localization.noticeText
import com.rxguard.setu.core.localization.tr
import com.rxguard.setu.core.theme.RxTheme
import com.rxguard.setu.core.ui.LanguagePicker
import com.rxguard.setu.data.Medicine
import com.rxguard.setu.data.ReminderEntity
import com.rxguard.setu.features.cabinet.AddEditMedicineScreen
import com.rxguard.setu.features.cabinet.CabinetScreen
import com.rxguard.setu.features.cabinet.MedicineDetailScreen
import com.rxguard.setu.features.dashboard.HistoryScreen
import com.rxguard.setu.features.dashboard.HomeScreen
import com.rxguard.setu.features.dashboard.RecallScreen
import com.rxguard.setu.features.dashboard.ScanScreen
import com.rxguard.setu.features.recall.expiryKey
import com.rxguard.setu.features.recall.parseLabel
import com.rxguard.setu.features.reminders.AddEditReminderScreen
import com.rxguard.setu.features.reminders.ReminderDashboardScreen
import com.rxguard.setu.features.reminders.ReminderDetailScreen
import com.rxguard.setu.features.reminders.ReminderNotificationHelper

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { RxTheme { App() } }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(vm: Vm = viewModel()) {
  val context = LocalContext.current
  val recalls by vm.recalls.collectAsStateWithLifecycle()
  val history by vm.history.collectAsStateWithLifecycle()
  val medicines by vm.medicines.collectAsStateWithLifecycle()
  val reminders by vm.reminders.collectAsStateWithLifecycle()
  val reminderEvents by vm.reminderEvents.collectAsStateWithLifecycle()
  val warningDays by vm.warningDays.collectAsStateWithLifecycle()
  val lang by vm.lang.collectAsStateWithLifecycle()
  fun t(key: String) = tr(lang, key)

  var tab by rememberSaveable { mutableStateOf("home") }
  var selectedMedicineId by rememberSaveable { mutableStateOf<Long?>(null) }
  var editingMedicine by remember { mutableStateOf<Medicine?>(null) }
  var selectedReminderId by rememberSaveable { mutableStateOf<Long?>(null) }
  var addingOrEditingReminder by rememberSaveable { mutableStateOf(false) }
  var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
  var hasNotifPerm by remember { mutableStateOf(ReminderNotificationHelper.hasPermission(context)) }
  val notifPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    hasNotifPerm = granted
  }
  var query by rememberSaveable { mutableStateOf("") }
  var camera by rememberSaveable { mutableStateOf(false) }
  var cameraDenied by rememberSaveable { mutableStateOf(false) }
  var raw by rememberSaveable { mutableStateOf("") }
  var voiceMissing by rememberSaveable { mutableStateOf(false) }
  var voiceReady by remember { mutableStateOf(false) }
  var voiceFailed by remember { mutableStateOf(false) }

  val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    camera = granted
    cameraDenied = !granted
  }
  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null) vm.import(uri)
  }
  val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
    if (uri != null) vm.exportCabinetCsv(uri) {}
  }
  var showDeleteDataDialog by remember { mutableStateOf(false) }
  val tts = remember {
    TextToSpeech(context.applicationContext) { status ->
      voiceReady = status == TextToSpeech.SUCCESS
      voiceFailed = status != TextToSpeech.SUCCESS
    }
  }
  DisposableEffect(Unit) { onDispose { tts.shutdown() } }

  val cameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
  val activity = context as? android.app.Activity
  val permanentlyDenied = (cameraDenied || (camera && !cameraGranted)) &&
    activity != null &&
    !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
  val imported = recalls.any { !it.source.startsWith("SAMPLE") }
  val latest = recalls.maxOfOrNull { it.updated } ?: "-"
  val notice = noticeText(lang, vm.notice)
  val tabs = listOf(
    "home" to Icons.Filled.Home,
    "cabinet" to Icons.Filled.Medication,
    "reminders" to Icons.Filled.Notifications,
    "scan" to Icons.Filled.PhotoCamera,
    "db" to Icons.Filled.Search,
    "log" to Icons.Filled.History,
  )

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      Column(Modifier.background(MaterialTheme.colorScheme.background)) {
        CenterAlignedTopAppBar(
          title = { Text("RxGuard Setu", fontWeight = FontWeight.SemiBold) },
          colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          LanguagePicker(lang, vm::setLang, Modifier.widthIn(max = 720.dp).fillMaxWidth())
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f))
      }
    },
    bottomBar = {
      NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
        tabs.forEach { (key, icon) ->
          NavigationBarItem(
            selected = tab == key,
            onClick = { tab = key },
            icon = { Icon(icon, contentDescription = null) },
            label = { Text(t(key), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            alwaysShowLabel = true,
          )
        }
      }
    },
  ) { padding ->
    Box(
      Modifier.padding(padding).fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Box(Modifier.widthIn(max = 720.dp).fillMaxHeight()) {
        Crossfade(targetState = tab, animationSpec = tween(180), label = "tab_crossfade") { activeTab ->
          when (activeTab) {
          "home" -> HomeScreen(
            t = ::t,
            recalls = recalls,
            history = history,
            imported = imported,
            latest = latest,
            notice = notice,
            noticeIsError = vm.notice is Notice.Rejected || vm.notice is Notice.Unreadable,
            onScan = { tab = "scan" },
            onHistory = { tab = "log" },
            onImport = { picker.launch(arrayOf("text/*", "application/csv", "application/vnd.ms-excel")) },
            onExportCabinet = { exportLauncher.launch("rxguard_cabinet.csv") },
            onDeleteUserData = { showDeleteDataDialog = true },
          )
          "scan" -> ScanScreen(
            t = ::t,
            label = vm.label,
            verdict = vm.verdict,
            recalls = recalls,
            latest = latest,
            showCamera = camera && cameraGranted,
            showDenied = cameraDenied || (camera && !cameraGranted),
            showSettings = permanentlyDenied,
            raw = raw,
            voiceReady = voiceReady,
            voiceFailed = voiceFailed,
            voiceMissing = voiceMissing,
            onCapture = { permission.launch(Manifest.permission.CAMERA) },
            onOpenSettings = {
              context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri()),
              )
            },
            onRecognized = { text ->
              raw = text
              camera = false
              vm.edit(parseLabel(text))
            },
            onEdit = { vm.edit(it) },
            onVerify = { vm.verify() },
            onSpeak = {
              val verdict = vm.verdict ?: return@ScanScreen
              voiceMissing = false
              val languageOk = tts.setLanguage(Locale(listOf("en", "hi", "mr")[lang.coerceIn(0, 2)], "IN")) >= TextToSpeech.LANG_AVAILABLE
              if (languageOk) {
                val warning = expiryKey(vm.label.expiry)?.let { t(it) }
                tts.speak(listOfNotNull(warning, t(verdict.outcome.name)).joinToString(" "), TextToSpeech.QUEUE_FLUSH, null, "v")
              } else {
                voiceMissing = true
              }
            },
            onSaveToCabinet = {
              editingMedicine = Medicine(
                name = vm.label.name,
                manufacturer = "",
                batch = vm.label.batch,
                expiry = vm.label.expiry,
                quantity = 1,
                ocrExtracted = raw.isNotEmpty(),
                userConfirmed = raw.isEmpty(),
              )
              selectedMedicineId = null
              tab = "cabinet"
            },
          )
          "cabinet" -> {
            val editing = editingMedicine
            val selected = medicines.firstOrNull { it.id == selectedMedicineId }
            when {
              editing != null -> AddEditMedicineScreen(
                t = ::t,
                initial = editing,
                onSave = { med, qty, allowDup, onResult -> vm.saveMedicine(med, qty, allowDup, onResult) },
                onDone = { editingMedicine = null },
                onCancel = { editingMedicine = null },
              )
              selected != null -> MedicineDetailScreen(
                t = ::t,
                medicine = selected,
                warningDays = warningDays,
                onBack = { selectedMedicineId = null },
                onEdit = { editingMedicine = selected },
                onQuantityChange = { newQty -> vm.updateMedicineQuantity(selected.id, newQty) },
                onToggleArchive = { vm.setMedicineArchived(selected.id, !selected.archived) },
                onDelete = {
                  vm.deleteMedicine(selected.id)
                  selectedMedicineId = null
                },
              )
              else -> CabinetScreen(
                t = ::t,
                medicines = medicines,
                warningDays = warningDays,
                onWarningDaysChange = { vm.setWarningDays(it) },
                onAdd = {
                  editingMedicine = Medicine(name = "", manufacturer = "", expiry = "", quantity = 1)
                },
                onSelect = { med -> selectedMedicineId = med.id },
              )
            }
          }
          "reminders" -> {
            val selectedRem = reminders.firstOrNull { it.id == selectedReminderId }
            when {
              addingOrEditingReminder -> AddEditReminderScreen(
                t = ::t,
                medicines = medicines,
                initial = editingReminder,
                onSave = { rem ->
                  vm.saveReminder(rem) {
                    addingOrEditingReminder = false
                    editingReminder = null
                  }
                },
                onCancel = {
                  addingOrEditingReminder = false
                  editingReminder = null
                },
              )
              selectedRem != null -> ReminderDetailScreen(
                t = ::t,
                reminder = selectedRem,
                onBack = { selectedReminderId = null },
                onEdit = {
                  editingReminder = selectedRem
                  addingOrEditingReminder = true
                },
                onTogglePause = { vm.setReminderPaused(selectedRem, !selectedRem.paused) },
                onDelete = {
                  vm.deleteReminder(selectedRem.id)
                  selectedReminderId = null
                },
              )
              else -> ReminderDashboardScreen(
                t = ::t,
                reminders = reminders,
                events = reminderEvents,
                hasNotifPermission = hasNotifPerm,
                onRequestNotifPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onAdd = {
                  editingReminder = null
                  addingOrEditingReminder = true
                },
                onSelectReminder = { rem -> selectedReminderId = rem.id },
                onRecordAction = { rId, mId, mName, ts, status ->
                  vm.recordReminderAction(rId, mId, mName, ts, status)
                },
              )
            }
          }
          "db" -> RecallScreen(t = ::t, recalls = recalls, query = query, onQuery = { query = it })
          else -> HistoryScreen(t = ::t, history = history)
          }
        }
      }
      if (showDeleteDataDialog) {
        androidx.compose.material3.AlertDialog(
          onDismissRequest = { showDeleteDataDialog = false },
          title = { Text(t("delete_my_data")) },
          text = { Text(t("delete_data_confirm")) },
          confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
              showDeleteDataDialog = false
              vm.clearAllUserData {}
            }) { Text(t("delete")) }
          },
          dismissButton = {
            androidx.compose.material3.TextButton(onClick = { showDeleteDataDialog = false }) { Text(t("cancel")) }
          },
        )
      }
    }
  }
}
