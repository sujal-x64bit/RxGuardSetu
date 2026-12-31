package com.rxguard.setu.features.cabinet

import com.rxguard.setu.data.*

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeRxDao : RxDao {
  private val medFlow = MutableStateFlow<List<Medicine>>(emptyList())
  private var nextId = 1L

  override fun recalls(): Flow<List<Recall>> = MutableStateFlow(emptyList())
  override fun history(): Flow<List<Check>> = MutableStateFlow(emptyList())
  override suspend fun seed(r: List<Recall>) {}
  override suspend fun add(c: Check) {}

  override fun medicines(): Flow<List<Medicine>> = medFlow
  override suspend fun activeMedicines(): List<Medicine> = medFlow.value.filter { !it.archived }

  override suspend fun upsertMedicine(m: Medicine): Long {
    val list = medFlow.value.toMutableList()
    return if (m.id == 0L) {
      val assigned = m.copy(id = nextId++)
      list.add(assigned)
      medFlow.value = list
      assigned.id
    } else {
      val idx = list.indexOfFirst { it.id == m.id }
      if (idx >= 0) list[idx] = m else list.add(m)
      medFlow.value = list
      m.id
    }
  }

  override suspend fun updateMedicineQuantity(id: Long, quantity: Int, updatedAt: Long) {
    medFlow.value = medFlow.value.map { if (it.id == id) it.copy(quantity = quantity, updatedAt = updatedAt) else it }
  }

  override suspend fun setMedicineArchived(id: Long, archived: Boolean, updatedAt: Long) {
    medFlow.value = medFlow.value.map { if (it.id == id) it.copy(archived = archived, updatedAt = updatedAt) else it }
  }

  override suspend fun deleteMedicine(id: Long) {
    medFlow.value = medFlow.value.filterNot { it.id == id }
  }

  override fun reminders(): Flow<List<ReminderEntity>> { return flowOf(emptyList()) }
  override suspend fun activeReminders(): List<ReminderEntity> { return emptyList() }

  override suspend fun reminderIdsForMedicine(medicineId: Long): List<Long> { return emptyList() }
  override suspend fun allReminderIds(): List<Long> { return emptyList() }
  override suspend fun reminderExists(id: Long): Boolean { return false }

  override suspend fun upsertReminder(r: ReminderEntity): Long { return 0L }
  override suspend fun setReminderEnabled(id: Long, enabled: Boolean, updatedAt: Long) {}
  override suspend fun setReminderPaused(id: Long, paused: Boolean, updatedAt: Long) {}
  override suspend fun deleteReminder(id: Long) {}
  override fun reminderEvents(): Flow<List<ReminderEventEntity>> { return flowOf(emptyList()) }
  override suspend fun insertReminderEvent(e: ReminderEventEntity): Long { return 0L }
  override suspend fun updateReminderEventStatus(reminderId: Long, scheduledTimeMillis: Long, status: String, actionTimeMillis: Long) {}
  override fun recallAlerts(): Flow<List<RecallAlertEntity>> { return flowOf(emptyList()) }
  override suspend fun insertRecallAlert(alert: RecallAlertEntity): Long { return 0L }
  override suspend fun markRecallAlertReviewed(id: Long) {}
  override fun recallSync(): Flow<RecallSyncEntity?> { return flowOf(null) }
  override suspend fun getRecallSyncOnce(): RecallSyncEntity? { return null }
  override suspend fun upsertRecallSync(sync: RecallSyncEntity) {}
  override suspend fun clearHistory() {}
  override suspend fun clearMedicines() {}
  override suspend fun clearReminders() {}
  override suspend fun clearRecallAlerts() {}
}

class CabinetTest {
  @Test fun addEditArchiveDeleteAndQuantityFlow() = runBlocking {
    val repo = CabinetRepository(FakeRxDao())
    val added = repo.save(Medicine(name = "Paracetamol", manufacturer = "Acme", batch = "B1", expiry = "12/2027", quantity = 10), "10")
    assertTrue(added is SaveMedicineResult.Saved)
    val id = (added as SaveMedicineResult.Saved).id

    val saved = repo.medicines.first().single()
    assertEquals("Paracetamol", saved.name)
    assertEquals(10, saved.quantity)

    // Edit
    val edited = repo.save(saved.copy(manufacturer = "Beta Pharma"), "10")
    assertTrue(edited is SaveMedicineResult.Saved)
    assertEquals("Beta Pharma", repo.medicines.first().single().manufacturer)

    // Quantity update & clamp at 0
    repo.updateQuantity(id, 5)
    assertEquals(5, repo.medicines.first().single().quantity)
    repo.updateQuantity(id, -3)
    assertEquals(0, repo.medicines.first().single().quantity)

    // Archive & unarchive
    repo.setArchived(id, true)
    assertTrue(repo.medicines.first().single().archived)
    repo.setArchived(id, false)
    assertFalse(repo.medicines.first().single().archived)

    // Delete
    repo.delete(id)
    assertTrue(repo.medicines.first().isEmpty())
  }

  @Test fun invalidInputsAreRejected() = runBlocking {
    val repo = CabinetRepository(FakeRxDao())
    assertEquals(SaveMedicineResult.Invalid("err_med_name"), repo.save(Medicine(name = " ", manufacturer = "Acme", expiry = "12/2027", quantity = 1), "1"))
    assertEquals(SaveMedicineResult.Invalid("err_med_mfg"), repo.save(Medicine(name = "Med", manufacturer = "", expiry = "12/2027", quantity = 1), "1"))
    assertEquals(SaveMedicineResult.Invalid("err_med_exp"), repo.save(Medicine(name = "Med", manufacturer = "Acme", expiry = "invalid", quantity = 1), "1"))
    assertEquals(SaveMedicineResult.Invalid("err_med_qty"), repo.save(Medicine(name = "Med", manufacturer = "Acme", expiry = "12/2027", quantity = 1), "-1"))
  }

  @Test fun duplicateHandlingRespectsBatchAndArchived() = runBlocking {
    val repo = CabinetRepository(FakeRxDao())
    val first = repo.save(Medicine(name = "Amoxil", manufacturer = "Acme", batch = "B-10", expiry = "12/2027", quantity = 10), "10")
    assertTrue(first is SaveMedicineResult.Saved)

    val dup = repo.save(Medicine(name = "amoxil", manufacturer = "Other", batch = "b10", expiry = "12/2027", quantity = 5), "5")
    assertEquals(SaveMedicineResult.Duplicate, dup)

    val forced = repo.save(Medicine(name = "amoxil", manufacturer = "Other", batch = "b10", expiry = "12/2027", quantity = 5), "5", allowDuplicate = true)
    assertTrue(forced is SaveMedicineResult.Saved)
  }

  @Test fun expiryStatusRespectsConfigurableWarningDays() {
    val med = Medicine(name = "Test", manufacturer = "Acme", expiry = "2026-02-15", quantity = 1)
    assertEquals(MedicineStatus.ACTIVE, medicineStatus(med, todayYyyymmdd = 20260101, warningDays = 30))
    assertEquals(MedicineStatus.EXPIRING_SOON, medicineStatus(med, todayYyyymmdd = 20260120, warningDays = 30))
    assertEquals(MedicineStatus.EXPIRED, medicineStatus(med, todayYyyymmdd = 20260216, warningDays = 30))
    assertEquals(MedicineStatus.ARCHIVED, medicineStatus(med.copy(archived = true), todayYyyymmdd = 20260216, warningDays = 30))
  }
}
