package com.rxguard.setu.features.reminders

import com.rxguard.setu.data.*

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

private class FakeScheduler : ReminderScheduler {
  val scheduledIds = mutableListOf<Long>()
  val cancelledIds = mutableListOf<Long>()
  override fun scheduleNext(reminder: ReminderEntity) { scheduledIds.add(reminder.id) }
  override fun cancel(reminderId: Long) { cancelledIds.add(reminderId) }
  override fun scheduleSnooze(reminderId: Long, medicineId: Long, medicineName: String, triggerAtMillis: Long) {}
}

private class FakeReminderDao : RxDao {
  private val remFlow = MutableStateFlow<List<ReminderEntity>>(emptyList())
  private val eventFlow = MutableStateFlow<List<ReminderEventEntity>>(emptyList())
  private var nextRemId = 1L
  private var nextEventId = 1L

  override fun recalls(): Flow<List<Recall>> = MutableStateFlow(emptyList())
  override fun history(): Flow<List<Check>> = MutableStateFlow(emptyList())
  override suspend fun seed(r: List<Recall>) {}
  override suspend fun add(c: Check) {}
  override fun medicines(): Flow<List<Medicine>> = MutableStateFlow(emptyList())
  override suspend fun activeMedicines(): List<Medicine> = emptyList()
  override suspend fun upsertMedicine(m: Medicine): Long = 1L
  override suspend fun updateMedicineQuantity(id: Long, quantity: Int, updatedAt: Long) {}
  override suspend fun setMedicineArchived(id: Long, archived: Boolean, updatedAt: Long) {}
  override suspend fun deleteMedicine(id: Long) {}

  override fun reminders(): Flow<List<ReminderEntity>> = remFlow
  override suspend fun activeReminders(): List<ReminderEntity> = remFlow.value.filter { it.enabled && !it.paused }
  override suspend fun reminderIdsForMedicine(medicineId: Long): List<Long> = remFlow.value.filter { it.medicineId == medicineId }.map { it.id }
  override suspend fun allReminderIds(): List<Long> = remFlow.value.map { it.id }
  override suspend fun reminderExists(id: Long): Boolean = remFlow.value.any { it.id == id }
  override suspend fun upsertReminder(r: ReminderEntity): Long {
    val list = remFlow.value.toMutableList()
    return if (r.id == 0L) {
      val assigned = r.copy(id = nextRemId++)
      list.add(assigned)
      remFlow.value = list
      assigned.id
    } else {
      val idx = list.indexOfFirst { it.id == r.id }
      if (idx >= 0) list[idx] = r else list.add(r)
      remFlow.value = list
      r.id
    }
  }
  override suspend fun setReminderEnabled(id: Long, enabled: Boolean, updatedAt: Long) {
    remFlow.value = remFlow.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
  }
  override suspend fun setReminderPaused(id: Long, paused: Boolean, updatedAt: Long) {
    remFlow.value = remFlow.value.map { if (it.id == id) it.copy(paused = paused) else it }
  }
  override suspend fun deleteReminder(id: Long) {
    remFlow.value = remFlow.value.filterNot { it.id == id }
  }
  override fun reminderEvents(): Flow<List<ReminderEventEntity>> = eventFlow
  override suspend fun insertReminderEvent(e: ReminderEventEntity): Long {
    val exists = eventFlow.value.any { it.reminderId == e.reminderId && it.scheduledTimeMillis == e.scheduledTimeMillis }
    if (exists) return -1L
    val assigned = e.copy(id = nextEventId++)
    eventFlow.value = listOf(assigned) + eventFlow.value
    return assigned.id
  }
  override suspend fun updateReminderEventStatus(reminderId: Long, scheduledTimeMillis: Long, status: String, actionTimeMillis: Long) {
    eventFlow.value = eventFlow.value.map {
      if (it.reminderId == reminderId && it.scheduledTimeMillis == scheduledTimeMillis) it.copy(status = status, actionTimeMillis = actionTimeMillis) else it
    }
  }

  override fun recallAlerts(): Flow<List<RecallAlertEntity>> = flowOf(emptyList())
  override suspend fun insertRecallAlert(alert: RecallAlertEntity): Long = 0L
  override suspend fun markRecallAlertReviewed(id: Long) {}
  override fun recallSync(): Flow<RecallSyncEntity?> = flowOf(null)
  override suspend fun getRecallSyncOnce(): RecallSyncEntity? = null
  override suspend fun upsertRecallSync(sync: RecallSyncEntity) {}
  override suspend fun clearHistory() {}
  override suspend fun clearMedicines() {}
  override suspend fun clearReminders() {}
  override suspend fun clearRecallAlerts() {}
}

class ReminderTest {
  @Test fun multipleDailyTimesAndWeekdayMaskScheduleCorrectly() {
    val cal = Calendar.getInstance().apply {
      set(2026, Calendar.DECEMBER, 30, 7, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val rem = ReminderEntity(
      id = 1,
      medicineId = 1,
      medicineName = "Med",
      timesCsv = "08:00,20:00",
      daysMask = 127,
      startDate = "2026-12-30",
    )
    val next = nextTriggerMillis(rem, cal.timeInMillis)
    assertNotNull(next)
    val nextCal = Calendar.getInstance().apply { timeInMillis = next!! }
    assertEquals(8, nextCal.get(Calendar.HOUR_OF_DAY))
    assertEquals(0, nextCal.get(Calendar.MINUTE))

    assertNull(nextTriggerMillis(rem.copy(paused = true), cal.timeInMillis))
    assertNull(nextTriggerMillis(rem.copy(endDate = "2026-12-29"), cal.timeInMillis))
  }

  @Test fun duplicateEventsAreUpdatedNotDuplicated() = runBlocking {
    val dao = FakeReminderDao()
    val scheduler = FakeScheduler()
    val repo = ReminderRepository(dao, scheduler)

    val id = repo.save(ReminderEntity(medicineId = 1, medicineName = "Med", timesCsv = "08:00", startDate = "2026-12-30"))
    assertTrue(scheduler.scheduledIds.contains(id))

    repo.recordEvent(id, 1, "Med", 1000L, ReminderStatus.PENDING)
    repo.recordEvent(id, 1, "Med", 1000L, ReminderStatus.TAKEN)
    val events = repo.events.first()
    assertEquals(1, events.size)
    assertEquals(ReminderStatus.TAKEN.name, events.single().status)
  }

  @Test fun adherenceSummaryDistinguishesConfirmedTaken() {
    val events = listOf(
      ReminderEventEntity(reminderId = 1, medicineId = 1, medicineName = "A", scheduledTimeMillis = 1, status = ReminderStatus.TAKEN.name),
      ReminderEventEntity(reminderId = 1, medicineId = 1, medicineName = "A", scheduledTimeMillis = 2, status = ReminderStatus.TAKEN.name),
      ReminderEventEntity(reminderId = 1, medicineId = 1, medicineName = "A", scheduledTimeMillis = 3, status = ReminderStatus.SKIPPED.name),
      ReminderEventEntity(reminderId = 1, medicineId = 1, medicineName = "A", scheduledTimeMillis = 4, status = ReminderStatus.MISSED.name),
      ReminderEventEntity(reminderId = 1, medicineId = 1, medicineName = "A", scheduledTimeMillis = 5, status = ReminderStatus.PENDING.name),
    )
    val summary = adherenceSummary(events)
    assertEquals(2, summary.taken)
    assertEquals(1, summary.skipped)
    assertEquals(1, summary.missed)
    assertEquals(1, summary.pending)
    assertEquals(50, summary.confirmedPercent)
  }

  @Test fun rebootReschedulesOnlyActiveReminders() = runBlocking {
    val dao = FakeReminderDao()
    val scheduler = FakeScheduler()
    val repo = ReminderRepository(dao, scheduler)

    val id1 = repo.save(ReminderEntity(medicineId = 1, medicineName = "A", timesCsv = "08:00", startDate = "2026-12-30"))
    val id2 = repo.save(ReminderEntity(medicineId = 2, medicineName = "B", timesCsv = "09:00", startDate = "2026-12-30", paused = true))
    scheduler.scheduledIds.clear()

    repo.rescheduleAllActive()
    assertEquals(listOf(id1), scheduler.scheduledIds)
    repo.delete(id2)
    assertTrue(scheduler.cancelledIds.contains(id2))
  }

  @Test fun cancelForMedicineAndIgnoreDeletedReminderEvents() = runBlocking {
    val dao = FakeReminderDao()
    val scheduler = FakeScheduler()
    val repo = ReminderRepository(dao, scheduler)

    val id1 = repo.save(ReminderEntity(medicineId = 10, medicineName = "A", timesCsv = "08:00", startDate = "2026-12-30"))
    repo.cancelForMedicine(10)
    assertTrue(scheduler.cancelledIds.contains(id1))

    repo.delete(id1)
    repo.recordEvent(id1, 10, "A", 1000L, ReminderStatus.TAKEN)
    assertTrue(repo.events.first().isEmpty())
  }
}
