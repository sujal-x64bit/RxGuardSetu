package com.rxguard.setu.features.reminders

import com.rxguard.setu.data.ReminderEntity
import com.rxguard.setu.data.ReminderEventEntity
import com.rxguard.setu.data.RxDao
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ReminderStatus { TAKEN, SKIPPED, SNOOZED, MISSED, PENDING }

interface ReminderScheduler {
  fun scheduleNext(reminder: ReminderEntity)
  fun cancel(reminderId: Long)
  fun scheduleSnooze(reminderId: Long, medicineId: Long, medicineName: String, triggerAtMillis: Long)
}

fun parseTimesCsv(csv: String): List<Pair<Int, Int>> =
  csv.split(",")
    .mapNotNull { token ->
      val parts = token.trim().split(":")
      if (parts.size != 2) return@mapNotNull null
      val h = parts[0].toIntOrNull() ?: return@mapNotNull null
      val m = parts[1].toIntOrNull() ?: return@mapNotNull null
      if (h in 0..23 && m in 0..59) h to m else null
    }
    .distinct()
    .sortedWith(compareBy({ it.first }, { it.second }))

fun formatTimePair(hour: Int, minute: Int): String =
  String.format(Locale.US, "%02d:%02d", hour, minute)

fun dayBitIndex(calendarDayOfWeek: Int): Int = when (calendarDayOfWeek) {
  Calendar.MONDAY -> 0
  Calendar.TUESDAY -> 1
  Calendar.WEDNESDAY -> 2
  Calendar.THURSDAY -> 3
  Calendar.FRIDAY -> 4
  Calendar.SATURDAY -> 5
  Calendar.SUNDAY -> 6
  else -> 0
}

fun isDaySelected(daysMask: Int, calendarDayOfWeek: Int): Boolean {
  val bit = 1 shl dayBitIndex(calendarDayOfWeek)
  return (daysMask and bit) != 0
}

private fun parseIsoDate(dateStr: String): Int? {
  val clean = dateStr.trim()
  if (!clean.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) return null
  return clean.replace("-", "").toIntOrNull()
}

private fun calendarToYyyymmdd(cal: Calendar): Int =
  cal.get(Calendar.YEAR) * 10000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH)

fun nextTriggerMillis(reminder: ReminderEntity, fromMillis: Long): Long? {
  if (!reminder.enabled || reminder.paused) return null
  val times = parseTimesCsv(reminder.timesCsv)
  if (times.isEmpty() || reminder.daysMask == 0) return null
  val startYmd = parseIsoDate(reminder.startDate) ?: return null
  val endYmd = if (reminder.endDate.isBlank()) null else parseIsoDate(reminder.endDate)

  val cal = Calendar.getInstance().apply { timeInMillis = fromMillis }
  for (offset in 0..366) {
    val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
    val ymd = calendarToYyyymmdd(dayCal)
    if (ymd < startYmd) continue
    if (endYmd != null && ymd > endYmd) return null
    if (!isDaySelected(reminder.daysMask, dayCal.get(Calendar.DAY_OF_WEEK))) continue

    for ((h, m) in times) {
      val candidate = (dayCal.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, h)
        set(Calendar.MINUTE, m)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
      if (candidate.timeInMillis > fromMillis) {
        return candidate.timeInMillis
      }
    }
  }
  return null
}

fun todayOccurrences(reminder: ReminderEntity, dayMillis: Long): List<Long> {
  if (!reminder.enabled || reminder.paused) return emptyList()
  val times = parseTimesCsv(reminder.timesCsv)
  if (times.isEmpty()) return emptyList()
  val dayCal = Calendar.getInstance().apply { timeInMillis = dayMillis }
  val ymd = calendarToYyyymmdd(dayCal)
  val startYmd = parseIsoDate(reminder.startDate) ?: return emptyList()
  val endYmd = if (reminder.endDate.isBlank()) null else parseIsoDate(reminder.endDate)
  if (ymd < startYmd || (endYmd != null && ymd > endYmd)) return emptyList()
  if (!isDaySelected(reminder.daysMask, dayCal.get(Calendar.DAY_OF_WEEK))) return emptyList()

  return times.map { (h, m) ->
    (dayCal.clone() as Calendar).apply {
      set(Calendar.HOUR_OF_DAY, h)
      set(Calendar.MINUTE, m)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }
}

data class AdherenceSummary(
  val taken: Int,
  val skipped: Int,
  val missed: Int,
  val snoozed: Int,
  val pending: Int,
  val confirmedPercent: Int,
)

fun adherenceSummary(events: List<ReminderEventEntity>): AdherenceSummary {
  val taken = events.count { it.status == ReminderStatus.TAKEN.name }
  val skipped = events.count { it.status == ReminderStatus.SKIPPED.name }
  val missed = events.count { it.status == ReminderStatus.MISSED.name }
  val snoozed = events.count { it.status == ReminderStatus.SNOOZED.name }
  val pending = events.count { it.status == ReminderStatus.PENDING.name }
  val denom = taken + skipped + missed
  val pct = if (denom == 0) 0 else (taken * 100) / denom
  return AdherenceSummary(taken, skipped, missed, snoozed, pending, pct)
}

fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())

class ReminderRepository(
  private val dao: RxDao,
  private val scheduler: ReminderScheduler,
) {
  val reminders: Flow<List<ReminderEntity>> = dao.reminders()
  val events: Flow<List<ReminderEventEntity>> = dao.reminderEvents()

  suspend fun save(reminder: ReminderEntity): Long {
    val cleaned = reminder.copy(
      timesCsv = parseTimesCsv(reminder.timesCsv).joinToString(",") { formatTimePair(it.first, it.second) },
      startDate = reminder.startDate.trim(),
      endDate = reminder.endDate.trim(),
      updatedAt = System.currentTimeMillis(),
    )
    val id = dao.upsertReminder(cleaned)
    val finalEntity = cleaned.copy(id = if (cleaned.id != 0L) cleaned.id else id)
    if (finalEntity.enabled && !finalEntity.paused) {
      scheduler.scheduleNext(finalEntity)
    } else {
      scheduler.cancel(finalEntity.id)
    }
    return finalEntity.id
  }

  suspend fun setEnabled(reminder: ReminderEntity, enabled: Boolean) {
    dao.setReminderEnabled(reminder.id, enabled)
    val updated = reminder.copy(enabled = enabled)
    if (enabled && !updated.paused) scheduler.scheduleNext(updated) else scheduler.cancel(reminder.id)
  }

  suspend fun setPaused(reminder: ReminderEntity, paused: Boolean) {
    dao.setReminderPaused(reminder.id, paused)
    val updated = reminder.copy(paused = paused)
    if (updated.enabled && !paused) scheduler.scheduleNext(updated) else scheduler.cancel(reminder.id)
  }

  suspend fun delete(reminderId: Long) {
    scheduler.cancel(reminderId)
    dao.deleteReminder(reminderId)
  }

  suspend fun cancelForMedicine(medicineId: Long) {
    dao.reminderIdsForMedicine(medicineId).forEach { scheduler.cancel(it) }
  }

  suspend fun cancelAll() {
    dao.allReminderIds().forEach { scheduler.cancel(it) }
  }

  suspend fun recordEvent(
    reminderId: Long,
    medicineId: Long,
    medicineName: String,
    scheduledTimeMillis: Long,
    status: ReminderStatus,
  ) {
    if (!dao.reminderExists(reminderId)) return
    val inserted = dao.insertReminderEvent(
      ReminderEventEntity(
        reminderId = reminderId,
        medicineId = medicineId,
        medicineName = medicineName,
        scheduledTimeMillis = scheduledTimeMillis,
        status = status.name,
      ),
    )
    if (inserted == -1L) {
      dao.updateReminderEventStatus(reminderId, scheduledTimeMillis, status.name)
    }
  }

  suspend fun rescheduleAllActive() {
    dao.activeReminders().forEach { scheduler.scheduleNext(it) }
  }
}
