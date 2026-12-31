package com.rxguard.setu.features.cabinet

import com.rxguard.setu.core.theme.RxMatchBg
import com.rxguard.setu.core.theme.RxMatchFg
import com.rxguard.setu.core.theme.RxMuted
import com.rxguard.setu.core.theme.RxNearBg
import com.rxguard.setu.core.theme.RxNearFg
import com.rxguard.setu.core.theme.RxNeutralBg
import com.rxguard.setu.core.ui.ActionButton
import com.rxguard.setu.core.ui.EmptyNote
import com.rxguard.setu.core.ui.SectionTitle
import com.rxguard.setu.core.ui.StatCard
import com.rxguard.setu.core.ui.SurfaceCard
import com.rxguard.setu.data.Medicine
import com.rxguard.setu.core.localization.fillCount
import com.rxguard.setu.features.recall.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
private fun statusColors(status: MedicineStatus): Pair<Color, Color> = when (status) {
  MedicineStatus.ACTIVE -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
  MedicineStatus.EXPIRING_SOON -> RxNearBg to RxNearFg
  MedicineStatus.EXPIRED -> RxMatchBg to RxMatchFg
  MedicineStatus.ARCHIVED -> RxNeutralBg to RxMuted
}

@Composable
fun CabinetScreen(
  t: (String) -> String,
  medicines: List<Medicine>,
  warningDays: Int,
  onWarningDaysChange: (Int) -> Unit,
  onAdd: () -> Unit,
  onSelect: (Medicine) -> Unit,
) {
  val day = today()
  var query by rememberSaveable { mutableStateOf("") }
  var filter by rememberSaveable { mutableStateOf(CabinetFilter.ALL) }
  var sort by rememberSaveable { mutableStateOf(CabinetSort.EXPIRY_SOONEST) }

  val withStatus = remember(medicines, day, warningDays) {
    medicines.map { it to medicineStatus(it, day, warningDays) }
  }
  val activeCount = withStatus.count { it.second == MedicineStatus.ACTIVE }
  val soonCount = withStatus.count { it.second == MedicineStatus.EXPIRING_SOON }
  val expiredCount = withStatus.count { it.second == MedicineStatus.EXPIRED }

  val shown = remember(withStatus, query, filter, sort) {
    val q = query.trim()
    withStatus
      .filter { (med, status) ->
        val matchesFilter = when (filter) {
          CabinetFilter.ALL -> status != MedicineStatus.ARCHIVED
          CabinetFilter.ACTIVE -> status == MedicineStatus.ACTIVE
          CabinetFilter.EXPIRING_SOON -> status == MedicineStatus.EXPIRING_SOON
          CabinetFilter.EXPIRED -> status == MedicineStatus.EXPIRED
          CabinetFilter.ARCHIVED -> status == MedicineStatus.ARCHIVED
        }
        val matchesQuery = q.isEmpty() ||
          med.name.contains(q, true) ||
          med.genericName.contains(q, true) ||
          med.manufacturer.contains(q, true) ||
          med.batch.contains(q, true)
        matchesFilter && matchesQuery
      }
      .sortedWith { a, b ->
        when (sort) {
          CabinetSort.EXPIRY_SOONEST -> {
            val ea = parseExpiryYyyymmdd(a.first.expiry) ?: Int.MAX_VALUE
            val eb = parseExpiryYyyymmdd(b.first.expiry) ?: Int.MAX_VALUE
            ea.compareTo(eb)
          }
          CabinetSort.NAME_ASC -> a.first.name.lowercase().compareTo(b.first.name.lowercase())
          CabinetSort.RECENTLY_UPDATED -> b.first.updatedAt.compareTo(a.first.updatedAt)
        }
      }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(t("cabinet_title"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          StatCard(activeCount.toString(), t("status_ACTIVE"), MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
          StatCard(soonCount.toString(), t("status_EXPIRING_SOON"), RxNearFg, Modifier.weight(1f))
          StatCard(expiredCount.toString(), t("status_EXPIRED"), RxMatchFg, Modifier.weight(1f))
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(t("warn_window"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          listOf(14, 30, 60, 90).forEach { days ->
            FilterChip(
              selected = warningDays == days,
              onClick = { onWarningDaysChange(days) },
              label = { Text(fillCount(t("days_unit"), days)) },
            )
          }
        }
        ActionButton(t("add_med"), Icons.Filled.Add, onAdd)
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text(t("search_med")) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { query = "" }) {
                Icon(Icons.Filled.Close, contentDescription = t("clear"))
              }
            }
          },
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CabinetFilter.entries.forEach { f ->
            val labelKey = if (f == CabinetFilter.ALL) "filter_ALL" else "status_${f.name}"
            FilterChip(
              selected = filter == f,
              onClick = { filter = f },
              label = { Text(t(labelKey)) },
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CabinetSort.entries.forEach { s ->
            FilterChip(
              selected = sort == s,
              onClick = { sort = s },
              label = { Text(t("sort_${s.name}")) },
            )
          }
        }
      }
    }
    if (medicines.isEmpty()) {
      item { EmptyNote(t("empty_cabinet")) }
    } else if (shown.isEmpty()) {
      item { EmptyNote(t("no_med_match")) }
    } else {
      items(shown, key = { it.first.id }) { (med, status) ->
        val (bg, fg) = statusColors(status)
        SurfaceCard(
          modifier = Modifier.clickable { onSelect(med) },
          border = fg.copy(alpha = 0.25f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(med.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Box(
              Modifier
                .background(bg, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(t("status_${status.name}"), style = MaterialTheme.typography.labelMedium, color = fg)
            }
          }
          Text(med.manufacturer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("${t("exp")}: ${med.expiry}", style = MaterialTheme.typography.bodySmall)
            Text("${t("quantity")}: ${med.quantity}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          }
          Text(
            t(if (med.ocrExtracted && !med.userConfirmed) "ocr_source" else "user_confirmed"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun AddEditMedicineScreen(
  t: (String) -> String,
  initial: Medicine,
  onSave: (Medicine, String, Boolean, (SaveMedicineResult) -> Unit) -> Unit,
  onDone: () -> Unit,
  onCancel: () -> Unit,
) {
  var name by rememberSaveable(initial.id) { mutableStateOf(initial.name) }
  var genericName by rememberSaveable(initial.id) { mutableStateOf(initial.genericName) }
  var manufacturer by rememberSaveable(initial.id) { mutableStateOf(initial.manufacturer) }
  var batch by rememberSaveable(initial.id) { mutableStateOf(initial.batch) }
  var strength by rememberSaveable(initial.id) { mutableStateOf(initial.strength) }
  var dosageForm by rememberSaveable(initial.id) { mutableStateOf(initial.dosageForm) }
  var expiry by rememberSaveable(initial.id) { mutableStateOf(initial.expiry) }
  var purchaseDate by rememberSaveable(initial.id) { mutableStateOf(initial.purchaseDate) }
  var quantityText by rememberSaveable(initial.id) { mutableStateOf(initial.quantity.toString()) }
  var notes by rememberSaveable(initial.id) { mutableStateOf(initial.notes) }
  var userConfirmed by rememberSaveable(initial.id) { mutableStateOf(initial.userConfirmed) }
  var errorKey by remember { mutableStateOf<String?>(null) }
  var showDuplicateDialog by remember { mutableStateOf(false) }

  fun buildMedicine(): Medicine = initial.copy(
    name = name,
    genericName = genericName,
    manufacturer = manufacturer,
    batch = batch,
    strength = strength,
    dosageForm = dosageForm,
    expiry = expiry,
    purchaseDate = purchaseDate,
    quantity = quantityText.trim().toIntOrNull() ?: 0,
    notes = notes,
    userConfirmed = userConfirmed,
  )

  fun submit(allowDuplicate: Boolean) {
    onSave(buildMedicine(), quantityText, allowDuplicate) { result ->
      when (result) {
        is SaveMedicineResult.Saved -> onDone()
        is SaveMedicineResult.Duplicate -> showDuplicateDialog = true
        is SaveMedicineResult.Invalid -> errorKey = result.errorKey
      }
    }
  }

  Column(
    Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onCancel) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("back"))
      }
      SectionTitle(t(if (initial.id == 0L) "add_med" else "edit_med"))
    }
    if (initial.ocrExtracted) {
      SurfaceCard(container = RxNearBg, border = RxNearFg.copy(alpha = 0.35f)) {
        Row(verticalAlignment = Alignment.Top) {
          Icon(Icons.Filled.Info, contentDescription = null, tint = RxNearFg)
          Spacer(Modifier.width(8.dp))
          Text(t("ocr_banner"), style = MaterialTheme.typography.bodyMedium, color = RxNearFg)
        }
      }
    }
    SurfaceCard {
      OutlinedTextField(value = name, onValueChange = { name = it; errorKey = null }, label = { Text(t("name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
      OutlinedTextField(value = genericName, onValueChange = { genericName = it }, label = { Text(t("generic_name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
      OutlinedTextField(value = manufacturer, onValueChange = { manufacturer = it; errorKey = null }, label = { Text(t("manufacturer")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
      OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text(t("batch")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = strength, onValueChange = { strength = it }, label = { Text(t("strength")) }, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = dosageForm, onValueChange = { dosageForm = it }, label = { Text(t("dosage_form")) }, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp))
      }
      OutlinedTextField(value = expiry, onValueChange = { expiry = it; errorKey = null }, label = { Text(t("exp")) }, supportingText = { Text(t("exp_hint")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = purchaseDate, onValueChange = { purchaseDate = it }, label = { Text(t("purchase_date")) }, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(12.dp))
        OutlinedTextField(
          value = quantityText,
          onValueChange = { quantityText = it; errorKey = null },
          label = { Text(t("quantity")) },
          modifier = Modifier.weight(1f),
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(12.dp),
        )
      }
      OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(t("notes")) }, modifier = Modifier.fillMaxWidth(), maxLines = 3, shape = RoundedCornerShape(12.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { userConfirmed = !userConfirmed },
      ) {
        Checkbox(checked = userConfirmed, onCheckedChange = { userConfirmed = it })
        Text(t("confirm_details"), style = MaterialTheme.typography.bodyMedium)
      }
      if (errorKey != null) {
        Text(t(errorKey!!), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
      }
      ActionButton(t("save"), Icons.Filled.Check, { submit(allowDuplicate = false) })
      ActionButton(t("cancel"), Icons.Filled.Close, onCancel, filled = false)
    }
  }

  if (showDuplicateDialog) {
    AlertDialog(
      onDismissRequest = { showDuplicateDialog = false },
      title = { Text(t("add_med")) },
      text = { Text(t("duplicate_msg")) },
      confirmButton = {
        TextButton(onClick = { showDuplicateDialog = false; submit(allowDuplicate = true) }) {
          Text(t("save_anyway"))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDuplicateDialog = false }) { Text(t("cancel")) }
      },
    )
  }
}

@Composable
fun MedicineDetailScreen(
  t: (String) -> String,
  medicine: Medicine,
  warningDays: Int,
  onBack: () -> Unit,
  onEdit: () -> Unit,
  onQuantityChange: (Int) -> Unit,
  onToggleArchive: () -> Unit,
  onDelete: () -> Unit,
) {
  val status = medicineStatus(medicine, today(), warningDays)
  val (bg, fg) = statusColors(status)
  var showDeleteConfirm by remember { mutableStateOf(false) }

  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("back"))
      }
      SectionTitle(t("med_details"))
    }
    SurfaceCard(container = bg, border = fg.copy(alpha = 0.35f)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(if (status == MedicineStatus.EXPIRED || status == MedicineStatus.EXPIRING_SOON) Icons.Filled.Warning else Icons.Filled.Info, contentDescription = null, tint = fg)
        Text(t("status_${status.name}"), style = MaterialTheme.typography.titleMedium, color = fg)
      }
      Text(medicine.name, style = MaterialTheme.typography.headlineSmall, color = fg)
      Text(t(if (medicine.ocrExtracted && !medicine.userConfirmed) "ocr_source" else "user_confirmed"), style = MaterialTheme.typography.bodySmall, color = fg)
    }
    SurfaceCard {
      DetailLine(t("manufacturer"), medicine.manufacturer)
      if (medicine.genericName.isNotBlank()) DetailLine(t("generic_name"), medicine.genericName)
      if (medicine.batch.isNotBlank()) DetailLine(t("batch"), medicine.batch)
      if (medicine.strength.isNotBlank()) DetailLine(t("strength"), medicine.strength)
      if (medicine.dosageForm.isNotBlank()) DetailLine(t("dosage_form"), medicine.dosageForm)
      DetailLine(t("exp"), medicine.expiry)
      if (medicine.purchaseDate.isNotBlank()) DetailLine(t("purchase_date"), medicine.purchaseDate)
      if (medicine.notes.isNotBlank()) DetailLine(t("notes"), medicine.notes)
    }
    SurfaceCard {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(t("quantity"), style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = { onQuantityChange((medicine.quantity - 1).coerceAtLeast(0)) }, enabled = medicine.quantity > 0) {
            Icon(Icons.Filled.Remove, contentDescription = "-")
          }
          Text(medicine.quantity.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
          IconButton(onClick = { onQuantityChange(medicine.quantity + 1) }) {
            Icon(Icons.Filled.Add, contentDescription = "+")
          }
        }
      }
    }
    ActionButton(t("edit_med"), Icons.Filled.Edit, onEdit)
    ActionButton(
      text = t(if (medicine.archived) "unarchive" else "archive"),
      icon = if (medicine.archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
      onClick = onToggleArchive,
      filled = false,
    )
    ActionButton(t("delete"), Icons.Filled.Delete, { showDeleteConfirm = true }, filled = false)
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text(t("delete")) },
      text = { Text(t("delete_confirm")) },
      confirmButton = {
        TextButton(onClick = { showDeleteConfirm = false; onDelete() }) { Text(t("delete")) }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text(t("cancel")) }
      },
    )
  }
}

@Composable
private fun DetailLine(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
  }
}
