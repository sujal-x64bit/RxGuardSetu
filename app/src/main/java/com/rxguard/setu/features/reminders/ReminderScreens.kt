package com.rxguard.setu.features.reminders

import com.rxguard.setu.core.theme.RxNearBg
import com.rxguard.setu.core.theme.RxNearFg
import com.rxguard.setu.core.ui.ActionButton
import com.rxguard.setu.core.ui.EmptyNote
import com.rxguard.setu.core.ui.SectionTitle
import com.rxguard.setu.core.ui.StatCard
import com.rxguard.setu.core.ui.SurfaceCard
import com.rxguard.setu.data.Medicine
import com.rxguard.setu.data.ReminderEntity
import com.rxguard.setu.data.ReminderEventEntity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReminderDashboardScreen(
  t: (String) -> String,
  reminders: List<ReminderEntity>,
  events: List<ReminderEventEntity>,
  hasNotifPermission: Boolean,
  onRequestNotifPermission: () -> Unit,
  onAdd: () -> Unit,
  onSelectReminder: (ReminderEntity) -> Unit,
  onRecordAction: (Long, Long, String, Long, ReminderStatus) -> Unit,
) {
  val summary = remember(events) { adherenceSummary(events) }
  var selectedMedFilter by rememberSaveable { mutableStateOf<Long?>(null) }
  val now = System.currentTimeMillis()
  val todayList = remember(reminders, now) {
    reminders.flatMap { rem ->
      todayOccurrences(rem, now).map { ts -> rem to ts }
    }.sortedBy { it.second }
  }
  val filteredEvents = remember(events, selectedMedFilter) {
    if (selectedMedFilter == null) events else events.filter { it.medicineId == selectedMedFilter }
  }
  val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

  LazyColumn(
    modifier = Modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(t("reminders_title"))
        if (!hasNotifPermission) {
          SurfaceCard(container = RxNearBg, border = RxNearFg.copy(alpha = 0.35f)) {
            Text(t("notif_perm_needed"), style = MaterialTheme.typography.bodyMedium, color = RxNearFg)
            ActionButton(t("grant_perm"), Icons.Filled.Notifications, onRequestNotifPermission, filled = false)
          }
        }
        SectionTitle(t("adherence_overview"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          StatCard("${summary.confirmedPercent}%", t("confirmed_taken"), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
          StatCard(summary.taken.toString(), t("rem_TAKEN"), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
          StatCard((summary.skipped + summary.missed).toString(), "${t("rem_SKIPPED")}/${t("rem_MISSED")}", RxNearFg, Modifier.weight(1f))
        }
        ActionButton(t("add_reminder"), Icons.Filled.Add, onAdd)
      }
    }

    item { SectionTitle(t("today_schedule")) }
    if (todayList.isEmpty()) {
      item { EmptyNote(t("no_reminders")) }
    } else {
      items(todayList, key = { "${it.first.id}_${it.second}" }) { (rem, ts) ->
        val existingEvent = events.firstOrNull { it.reminderId == rem.id && it.scheduledTimeMillis == ts }
        SurfaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(Modifier.weight(1f)) {
              Text(rem.medicineName, style = MaterialTheme.typography.titleMedium)
              Text(timeFmt.format(Date(ts)), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            if (existingEvent != null && existingEvent.status != ReminderStatus.PENDING.name) {
              Text(t("rem_${existingEvent.status}"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            } else {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onRecordAction(rem.id, rem.medicineId, rem.medicineName, ts, ReminderStatus.TAKEN) }) {
                  Text(t("rem_TAKEN"))
                }
                TextButton(onClick = { onRecordAction(rem.id, rem.medicineId, rem.medicineName, ts, ReminderStatus.SKIPPED) }) {
                  Text(t("rem_SKIPPED"))
                }
              }
            }
          }
        }
      }
    }

    item { SectionTitle(t("upcoming_reminders")) }
    if (reminders.isEmpty()) {
      item { EmptyNote(t("no_reminders")) }
    } else {
      items(reminders, key = { it.id }) { rem ->
        SurfaceCard(modifier = Modifier.clickable { onSelectReminder(rem) }) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(rem.medicineName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
              t(if (rem.paused || !rem.enabled) "paused" else "active"),
              style = MaterialTheme.typography.labelMedium,
              color = if (rem.paused || !rem.enabled) RxNearFg else MaterialTheme.colorScheme.secondary,
            )
          }
          Text(rem.timesCsv, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
          Text(
            if (rem.endDate.isBlank()) rem.startDate else "${rem.startDate} → ${rem.endDate}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(t("rem_history"))
        if (reminders.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = selectedMedFilter == null,
              onClick = { selectedMedFilter = null },
              label = { Text(t("filter_ALL")) },
            )
            reminders.distinctBy { it.medicineId }.forEach { rem ->
              FilterChip(
                selected = selectedMedFilter == rem.medicineId,
                onClick = { selectedMedFilter = rem.medicineId },
                label = { Text(rem.medicineName) },
              )
            }
          }
        }
      }
    }
    if (filteredEvents.isEmpty()) {
      item { EmptyNote(t("no_reminders")) }
    } else {
      items(filteredEvents.take(30), key = { it.id }) { ev ->
        SurfaceCard {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(ev.medicineName, style = MaterialTheme.typography.titleMedium)
            Text(t("rem_${ev.status}"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          }
          Text(DateFormat.getDateTimeInstance().format(Date(ev.scheduledTimeMillis)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
fun AddEditReminderScreen(
  t: (String) -> String,
  medicines: List<Medicine>,
  initial: ReminderEntity?,
  onSave: (ReminderEntity) -> Unit,
  onCancel: () -> Unit,
) {
  val activeMeds = remember(medicines) { medicines.filter { !it.archived } }
  var selectedMedId by rememberSaveable { mutableStateOf(initial?.medicineId ?: activeMeds.firstOrNull()?.id ?: 0L) }
  var timesCsv by rememberSaveable { mutableStateOf(initial?.timesCsv ?: "08:00") }
  var newTimeInput by rememberSaveable { mutableStateOf("20:00") }
  var daily by rememberSaveable { mutableStateOf((initial?.daysMask ?: 127) == 127) }
  var daysMask by rememberSaveable { mutableIntStateOf(initial?.daysMask ?: 127) }
  var startDate by rememberSaveable { mutableStateOf(initial?.startDate ?: todayIsoDate()) }
  var endDate by rememberSaveable { mutableStateOf(initial?.endDate ?: "") }
  var errorKey by remember { mutableStateOf<String?>(null) }

  val times = remember(timesCsv) { parseTimesCsv(timesCsv) }
  val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

  Column(
    Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onCancel) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("back"))
      }
      SectionTitle(t(if (initial == null) "add_reminder" else "edit_reminder"))
    }
    SurfaceCard(container = MaterialTheme.colorScheme.secondaryContainer, border = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)) {
      Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
        Spacer(Modifier.width(8.dp))
        Text(t("reminder_disclaimer"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
      }
    }
    if (activeMeds.isEmpty()) {
      EmptyNote(t("no_cabinet_meds"))
      ActionButton(t("cancel"), Icons.Filled.Close, onCancel, filled = false)
    } else {
      SurfaceCard {
        Text(t("select_medicine"), style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          activeMeds.forEach { med ->
            FilterChip(
              selected = selectedMedId == med.id,
              onClick = { selectedMedId = med.id },
              label = { Text(med.name) },
            )
          }
        }
        Text(t("times_label"), style = MaterialTheme.typography.labelLarge)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          times.forEach { (h, m) ->
            val label = formatTimePair(h, m)
            FilterChip(
              selected = true,
              onClick = {
                val remaining = times.filterNot { it.first == h && it.second == m }
                timesCsv = remaining.joinToString(",") { formatTimePair(it.first, it.second) }
              },
              label = { Text("$label ×") },
            )
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = newTimeInput,
            onValueChange = { newTimeInput = it },
            label = { Text("HH:MM") },
            modifier = Modifier.weight(1f),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
          )
          OutlinedButton(onClick = {
            val parsed = parseTimesCsv(newTimeInput)
            if (parsed.isNotEmpty()) {
              val merged = (times + parsed).distinct().sortedWith(compareBy({ it.first }, { it.second }))
              timesCsv = merged.joinToString(",") { formatTimePair(it.first, it.second) }
              errorKey = null
            }
          }) {
            Text(t("add_time"))
          }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(selected = daily, onClick = { daily = true; daysMask = 127 }, label = { Text(t("schedule_daily")) })
          FilterChip(selected = !daily, onClick = { daily = false }, label = { Text(t("schedule_weekdays")) })
        }
        if (!daily) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            dayLabels.forEachIndexed { idx, label ->
              val bit = 1 shl idx
              val selected = (daysMask and bit) != 0
              FilterChip(
                selected = selected,
                onClick = { daysMask = if (selected) daysMask and bit.inv() else daysMask or bit },
                label = { Text(label) },
              )
            }
          }
        }
        OutlinedTextField(
          value = startDate,
          onValueChange = { startDate = it; errorKey = null },
          label = { Text(t("start_date")) },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
        )
        OutlinedTextField(
          value = endDate,
          onValueChange = { endDate = it },
          label = { Text(t("end_date")) },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
        )
        if (errorKey != null) {
          Text(t(errorKey!!), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        ActionButton(t("save"), Icons.Filled.Check, {
          if (times.isEmpty()) {
            errorKey = "err_rem_time"
            return@ActionButton
          }
          if (!startDate.trim().matches(Regex("""\d{4}-\d{2}-\d{2}"""))) {
            errorKey = "err_rem_date"
            return@ActionButton
          }
          val med = activeMeds.firstOrNull { it.id == selectedMedId } ?: activeMeds.first()
          onSave(
            ReminderEntity(
              id = initial?.id ?: 0L,
              medicineId = med.id,
              medicineName = med.name,
              timesCsv = times.joinToString(",") { formatTimePair(it.first, it.second) },
              daysMask = if (daily) 127 else daysMask.coerceAtLeast(1),
              startDate = startDate.trim(),
              endDate = endDate.trim(),
              enabled = initial?.enabled ?: true,
              paused = initial?.paused ?: false,
            ),
          )
        })
        ActionButton(t("cancel"), Icons.Filled.Close, onCancel, filled = false)
      }
    }
  }
}

@Composable
fun ReminderDetailScreen(
  t: (String) -> String,
  reminder: ReminderEntity,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onTogglePause: () -> Unit,
  onDelete: () -> Unit,
) {
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("back"))
      }
      SectionTitle(t("reminder_details"))
    }
    SurfaceCard {
      Text(reminder.medicineName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
      Text("${t("times_label")}: ${reminder.timesCsv}", style = MaterialTheme.typography.bodyLarge)
      Text("${t("start_date")}: ${reminder.startDate}", style = MaterialTheme.typography.bodyMedium)
      if (reminder.endDate.isNotBlank()) {
        Text("${t("end_date")}: ${reminder.endDate}", style = MaterialTheme.typography.bodyMedium)
      }
      Text(
        t(if (reminder.paused || !reminder.enabled) "paused" else "active"),
        style = MaterialTheme.typography.labelLarge,
        color = if (reminder.paused || !reminder.enabled) RxNearFg else MaterialTheme.colorScheme.secondary,
      )
    }
    ActionButton(t("edit_reminder"), Icons.Filled.Edit, onEdit)
    ActionButton(
      text = t(if (reminder.paused) "resume" else "pause"),
      icon = if (reminder.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
      onClick = onTogglePause,
      filled = false,
    )
    ActionButton(t("delete"), Icons.Filled.Delete, onDelete, filled = false)
  }
}
