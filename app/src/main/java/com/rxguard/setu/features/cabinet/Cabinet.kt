package com.rxguard.setu.features.cabinet

import com.rxguard.setu.data.Medicine
import com.rxguard.setu.data.RxDao
import com.rxguard.setu.features.recall.norm
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.concurrent.TimeUnit

enum class MedicineStatus { ACTIVE, EXPIRING_SOON, EXPIRED, ARCHIVED }
enum class CabinetFilter { ALL, ACTIVE, EXPIRING_SOON, EXPIRED, ARCHIVED }
enum class CabinetSort { EXPIRY_SOONEST, NAME_ASC, RECENTLY_UPDATED }

fun parseExpiryYyyymmdd(expiry: String): Int? {
  val normalized = expiry.trim().uppercase()
    .replace(Regex("""^(\d{4})[/\-.](\d{1,2})[/\-.](\d{1,2})$"""), "$3/$2/$1")
    .replace(Regex("""^(\d{4})[/\-.](\d{1,2})$"""), "$2/$1")
  val g = Regex("""(?:(\d{1,2})[/\-. ]\s?)?(\d{1,2}|[A-Z]{3,9})[/\-. ]\s?(\d{4}|\d{2})""")
    .matchEntire(normalized)?.groupValues ?: return null
  val month = g[2].toIntOrNull()
    ?: ("JAN FEB MAR APR MAY JUN JUL AUG SEP OCT NOV DEC".split(" ").indexOf(g[2].take(3)) + 1)
  val day = if (g[1].isEmpty()) 31 else g[1].toInt()
  if (month !in 1..12 || day !in 1..31) return null
  val year = g[3].toInt().let { if (it < 100) 2000 + it else it }
  return year * 10000 + month * 100 + day
}

fun daysUntilExpiry(expiry: String, todayYyyymmdd: Int): Int? {
  val target = parseExpiryYyyymmdd(expiry) ?: return null
  fun toMillis(yyyymmdd: Int): Long {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, yyyymmdd / 10000)
      set(Calendar.MONTH, ((yyyymmdd / 100) % 100) - 1)
      set(Calendar.DAY_OF_MONTH, yyyymmdd % 100)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
  }
  val diff = toMillis(target) - toMillis(todayYyyymmdd)
  return TimeUnit.MILLISECONDS.toDays(diff).toInt()
}

fun medicineStatus(medicine: Medicine, todayYyyymmdd: Int, warningDays: Int): MedicineStatus {
  if (medicine.archived) return MedicineStatus.ARCHIVED
  val days = daysUntilExpiry(medicine.expiry, todayYyyymmdd) ?: return MedicineStatus.ACTIVE
  return when {
    days < 0 -> MedicineStatus.EXPIRED
    days <= warningDays -> MedicineStatus.EXPIRING_SOON
    else -> MedicineStatus.ACTIVE
  }
}

sealed interface MedicineValidation {
  data object Valid : MedicineValidation
  data class Invalid(val errorKey: String) : MedicineValidation
}

fun validateMedicineInput(
  name: String,
  manufacturer: String,
  expiry: String,
  quantityText: String,
): MedicineValidation {
  if (name.trim().isEmpty()) return MedicineValidation.Invalid("err_med_name")
  if (manufacturer.trim().isEmpty()) return MedicineValidation.Invalid("err_med_mfg")
  if (parseExpiryYyyymmdd(expiry) == null) return MedicineValidation.Invalid("err_med_exp")
  val qty = quantityText.trim().toIntOrNull()
  if (qty == null || qty < 0) return MedicineValidation.Invalid("err_med_qty")
  return MedicineValidation.Valid
}

fun isDuplicateMedicine(candidate: Medicine, existing: List<Medicine>): Boolean {
  val candName = norm(candidate.name)
  val candBatch = norm(candidate.batch)
  val candMfg = norm(candidate.manufacturer)
  val candExp = parseExpiryYyyymmdd(candidate.expiry)
  return existing.any { other ->
    if (other.id == candidate.id || other.archived) return@any false
    val sameName = norm(other.name) == candName
    if (!sameName) return@any false
    if (candBatch.isNotEmpty() && norm(other.batch).isNotEmpty()) {
      norm(other.batch) == candBatch
    } else {
      norm(other.manufacturer) == candMfg && parseExpiryYyyymmdd(other.expiry) == candExp
    }
  }
}

sealed interface SaveMedicineResult {
  data class Saved(val id: Long) : SaveMedicineResult
  data object Duplicate : SaveMedicineResult
  data class Invalid(val errorKey: String) : SaveMedicineResult
}

class CabinetRepository(private val dao: RxDao) {
  val medicines: Flow<List<Medicine>> = dao.medicines()

  suspend fun save(medicine: Medicine, quantityText: String, allowDuplicate: Boolean = false): SaveMedicineResult {
    val validation = validateMedicineInput(medicine.name, medicine.manufacturer, medicine.expiry, quantityText)
    if (validation is MedicineValidation.Invalid) return SaveMedicineResult.Invalid(validation.errorKey)
    val cleaned = medicine.copy(
      name = medicine.name.trim(),
      genericName = medicine.genericName.trim(),
      manufacturer = medicine.manufacturer.trim(),
      batch = medicine.batch.trim(),
      strength = medicine.strength.trim(),
      dosageForm = medicine.dosageForm.trim(),
      expiry = medicine.expiry.trim(),
      purchaseDate = medicine.purchaseDate.trim(),
      notes = medicine.notes.trim(),
      updatedAt = System.currentTimeMillis(),
    )
    if (!allowDuplicate && isDuplicateMedicine(cleaned, dao.activeMedicines())) {
      return SaveMedicineResult.Duplicate
    }
    val id = dao.upsertMedicine(cleaned)
    return SaveMedicineResult.Saved(if (cleaned.id != 0L) cleaned.id else id)
  }

  suspend fun updateQuantity(id: Long, newQuantity: Int) {
    dao.updateMedicineQuantity(id, newQuantity.coerceAtLeast(0))
  }

  suspend fun setArchived(id: Long, archived: Boolean) {
    dao.setMedicineArchived(id, archived)
  }

  suspend fun delete(id: Long) {
    dao.deleteMedicine(id)
  }
}
