package com.rxguard.setu.features.dashboard

import com.rxguard.setu.Verdict
import com.rxguard.setu.core.theme.RxMatchFg
import com.rxguard.setu.core.theme.RxNearFg
import com.rxguard.setu.core.ui.ActionButton
import com.rxguard.setu.core.ui.EmptyNote
import com.rxguard.setu.core.ui.HistoryRow
import com.rxguard.setu.core.ui.SectionTitle
import com.rxguard.setu.core.ui.StatCard
import com.rxguard.setu.core.ui.StatusBanner
import com.rxguard.setu.core.ui.SurfaceCard
import com.rxguard.setu.core.ui.VerdictBlock
import com.rxguard.setu.data.Check
import com.rxguard.setu.data.Recall
import com.rxguard.setu.features.recall.Label
import com.rxguard.setu.features.recall.Outcome
import com.rxguard.setu.core.localization.fillCount
import com.rxguard.setu.features.recall.norm
import com.rxguard.setu.features.recall.today
import com.rxguard.setu.features.scanner.Scanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
  t: (String) -> String,
  recalls: List<Recall>,
  history: List<Check>,
  imported: Boolean,
  latest: String,
  notice: String?,
  noticeIsError: Boolean,
  onScan: () -> Unit,
  onHistory: () -> Unit,
  onImport: () -> Unit,
  onExportCabinet: (() -> Unit)? = null,
  onDeleteUserData: (() -> Unit)? = null,
) {
  val day = today()
  Column(
    Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    StatusBanner(imported, t)
    SurfaceCard(
      container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      border = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
    ) {
      Text(t("tagline"), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
      Text(t("safety"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      ActionButton(t("scan_pack"), Icons.Filled.PhotoCamera, onScan, modifier = Modifier.padding(top = 6.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      StatCard(
        value = history.size.toString(),
        label = t("checks"),
        accent = MaterialTheme.colorScheme.primary,
        modifier = Modifier.weight(1f),
        icon = Icons.Filled.FactCheck,
      )
      StatCard(
        value = history.count { it.outcome == Outcome.MATCH }.toString(),
        label = t("hits"),
        accent = RxMatchFg,
        modifier = Modifier.weight(1f),
        icon = Icons.Filled.Warning,
      )
      StatCard(
        value = history.count { it.outcome == Outcome.NEAR_MATCH }.toString(),
        label = t("near"),
        accent = RxNearFg,
        modifier = Modifier.weight(1f),
        icon = Icons.Filled.Info,
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionTitle(t("recent"))
      if (history.isNotEmpty()) {
        TextButton(onClick = onHistory) { Text(t("see_all")) }
      }
    }
    if (history.isEmpty()) {
      EmptyNote(t("no_history"))
    } else {
      history.take(3).forEach { HistoryRow(it, t, day) }
    }
    SurfaceCard(container = MaterialTheme.colorScheme.secondaryContainer, border = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)) {
      SectionTitle(t("how"))
      t("steps").split("\n").forEach { step ->
        Text(step, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
      }
    }
    SurfaceCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
          "${t("database")} · ${recalls.size}",
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.padding(start = 8.dp),
        )
      }
      Text("${t("latest")}: $latest", style = MaterialTheme.typography.bodyMedium)
      Text(t("incomplete"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      ActionButton(t("import"), Icons.Filled.Download, onImport, filled = false, modifier = Modifier.padding(top = 6.dp))
    }
    if (onExportCabinet != null || onDeleteUserData != null) {
      SurfaceCard {
        SectionTitle(t("privacy_title"))
        Text(t("privacy_note"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (onExportCabinet != null) {
          ActionButton(t("export_cabinet"), Icons.Filled.Download, onExportCabinet, filled = false)
        }
        if (onDeleteUserData != null) {
          ActionButton(t("delete_my_data"), Icons.Filled.Close, onDeleteUserData, filled = false)
        }
      }
    }
    if (notice != null) {
      SurfaceCard(
        container = if (noticeIsError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        border = if (noticeIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
      ) {
        Text(notice, style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

@Composable
fun ScanScreen(
  t: (String) -> String,
  label: Label,
  verdict: Verdict?,
  recalls: List<Recall>,
  latest: String,
  showCamera: Boolean,
  showDenied: Boolean,
  showSettings: Boolean,
  raw: String,
  voiceReady: Boolean,
  voiceFailed: Boolean,
  voiceMissing: Boolean,
  onCapture: () -> Unit,
  onOpenSettings: () -> Unit,
  onRecognized: (String) -> Unit,
  onEdit: (Label) -> Unit,
  onVerify: () -> Unit,
  onSpeak: () -> Unit,
  onSaveToCabinet: (() -> Unit)? = null,
) {
  val batchFocus = remember { FocusRequester() }
  val expiryFocus = remember { FocusRequester() }
  val batchMissing = norm(label.batch).isEmpty()
  val showBatchError = batchMissing && (label.name.isNotBlank() || label.expiry.isNotBlank() || raw.isNotEmpty())
  val previewHeight = if (LocalConfiguration.current.screenHeightDp < 520) 180.dp else 240.dp
  Column(
    Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    SectionTitle(t("scan"))
    if (showCamera) {
      Scanner(
        button = t("capture"),
        busyLabel = t("reading"),
        noText = t("no_text"),
        ocrFail = t("ocr_fail"),
        captureFail = t("capture_fail"),
        previewHeight = previewHeight,
        onText = onRecognized,
      )
    } else {
      ActionButton(t("capture"), Icons.Filled.PhotoCamera, onCapture, filled = false)
    }
    if (showDenied) {
      Text(t("camera_denied"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
    if (showSettings) ActionButton(t("settings"), Icons.Filled.Settings, onOpenSettings, filled = false)
    if (raw.isNotEmpty()) {
      SurfaceCard(container = MaterialTheme.colorScheme.surfaceVariant) {
        Text(t("ocr"), style = MaterialTheme.typography.titleMedium)
        Text(raw, style = MaterialTheme.typography.bodyMedium)
      }
    }
    SurfaceCard {
      OutlinedTextField(
        value = label.name,
        onValueChange = { onEdit(label.copy(name = it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(t("name")) },
        minLines = 1,
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { batchFocus.requestFocus() }),
      )
      OutlinedTextField(
        value = label.batch,
        onValueChange = { onEdit(label.copy(batch = it)) },
        modifier = Modifier.fillMaxWidth().focusRequester(batchFocus),
        label = { Text(t("batch")) },
        singleLine = true,
        isError = showBatchError,
        supportingText = { Text(if (showBatchError) t("need_batch") else t("batch_hint")) },
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        keyboardActions = KeyboardActions(onNext = { expiryFocus.requestFocus() }),
      )
      OutlinedTextField(
        value = label.expiry,
        onValueChange = { onEdit(label.copy(expiry = it)) },
        modifier = Modifier.fillMaxWidth().focusRequester(expiryFocus),
        label = { Text(t("exp")) },
        singleLine = true,
        supportingText = { Text(t("exp_hint")) },
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (!batchMissing && recalls.isNotEmpty()) onVerify() }),
      )
      ActionButton(
        text = t("verify"),
        icon = Icons.Filled.Check,
        onClick = onVerify,
        enabled = !batchMissing && recalls.isNotEmpty(),
      )
      if (recalls.isEmpty()) {
        Text(t("need_records"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }
    }
    AnimatedVisibility(visible = verdict != null, enter = fadeIn(tween(180))) {
      if (verdict != null) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          VerdictBlock(verdict, label.expiry, latest, recalls.size, t)
          ActionButton(t("speak"), Icons.Filled.VolumeUp, onSpeak, enabled = voiceReady && !voiceFailed, filled = false)
          if (onSaveToCabinet != null) {
            ActionButton(t("save_to_cabinet"), Icons.Filled.Medication, onSaveToCabinet, filled = false)
          }
          if (voiceFailed || voiceMissing) {
            Text(t("voice_missing"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
          }
        }
      }
    }
  }
}

@Composable
fun RecallScreen(
  t: (String) -> String,
  recalls: List<Recall>,
  query: String,
  onQuery: (String) -> Unit,
) {
  val shown = remember(recalls, query) {
    recalls.filter { it.name.contains(query, true) || it.batch.contains(query, true) }
  }
  LazyColumn(
    modifier = Modifier.fillMaxSize().imePadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(t("db"))
        OutlinedTextField(
          value = query,
          onValueChange = onQuery,
          modifier = Modifier.fillMaxWidth(),
          label = { Text(t("search")) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { onQuery("") }) {
                Icon(Icons.Filled.Close, contentDescription = t("clear"))
              }
            }
          },
        )
        if (recalls.isNotEmpty()) {
          Text(
            fillCount(t("results"), shown.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    if (recalls.isEmpty()) {
      item { EmptyNote(t("empty_db")) }
    } else if (shown.isEmpty()) {
      item { EmptyNote(t("no_results")) }
    } else {
      items(shown, key = { "${it.batch}|${it.name}" }) { record ->
        SurfaceCard {
          Text(record.name, style = MaterialTheme.typography.titleMedium)
          Text(record.batch, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          Text(record.reason, style = MaterialTheme.typography.bodyMedium)
          Text(
            "${record.source} · ${record.updated}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun HistoryScreen(t: (String) -> String, history: List<Check>) {
  val day = today()
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item { SectionTitle(t("log")) }
    if (history.isEmpty()) {
      item { EmptyNote(t("no_history")) }
    } else {
      items(history, key = { it.id }) { HistoryRow(it, t, day) }
    }
  }
}
