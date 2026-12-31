package com.rxguard.setu.core.ui

import com.rxguard.setu.core.localization.shortKey
import com.rxguard.setu.core.theme.RxMatchBg
import com.rxguard.setu.core.theme.RxMatchFg
import com.rxguard.setu.core.theme.RxMuted
import com.rxguard.setu.core.theme.RxNearBg
import com.rxguard.setu.core.theme.RxNearFg
import com.rxguard.setu.core.theme.RxNeutralBg
import com.rxguard.setu.data.Check
import com.rxguard.setu.features.recall.Outcome
import com.rxguard.setu.Verdict
import com.rxguard.setu.features.recall.expiryKey
import com.rxguard.setu.features.recall.isExpired

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun LanguagePicker(lang: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
  Row(
    modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    listOf("English", "हिन्दी", "मराठी").forEachIndexed { index, name ->
      FilterChip(
        selected = lang == index,
        onClick = { onSelect(index) },
        label = { Text(name) },
        leadingIcon = if (lang == index) {
          { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else {
          null
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
          selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
          enabled = true,
          selected = lang == index,
          borderColor = MaterialTheme.colorScheme.outline,
          selectedBorderColor = MaterialTheme.colorScheme.secondary,
        ),
      )
    }
  }
}

@Composable
fun StatusBanner(imported: Boolean, t: (String) -> String) {
  val container = if (imported) MaterialTheme.colorScheme.secondaryContainer else RxNearBg
  val accent = if (imported) MaterialTheme.colorScheme.onSecondaryContainer else RxNearFg
  val border = if (imported) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) else RxNearFg.copy(alpha = 0.25f)
  SurfaceCard(container = container, border = border) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Icon(
        if (imported) Icons.Filled.Check else Icons.Filled.Info,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(t("offline"), style = MaterialTheme.typography.labelLarge, color = accent)
        Text(
          t(if (imported) "imported" else "sample"),
          style = MaterialTheme.typography.bodySmall,
          color = accent.copy(alpha = 0.9f),
        )
      }
    }
  }
}

@Composable
fun SurfaceCard(
  modifier: Modifier = Modifier,
  container: Color = MaterialTheme.colorScheme.surface,
  border: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.85f),
  content: @Composable ColumnScope.() -> Unit,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = container),
    border = BorderStroke(1.dp, border),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
  }
}

@Composable
fun SectionTitle(text: String) {
  Text(
    text,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.semantics { heading() },
  )
}

@Composable
fun StatCard(
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  SurfaceCard(modifier) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        Modifier
          .size(width = 24.dp, height = 4.dp)
          .background(accent, RoundedCornerShape(2.dp)),
      )
      if (icon != null) {
        Icon(icon, contentDescription = null, tint = accent.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
      }
    }
    Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
fun EmptyNote(text: String) {
  SurfaceCard(container = MaterialTheme.colorScheme.surfaceVariant) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
fun HistoryRow(check: Check, t: (String) -> String, day: Int) {
  val style = outcomeStyle(check.outcome)
  val expired = isExpired(check.expiry, day) == true
  val title = t(shortKey(check.outcome)) + if (expired) " · " + t("expired_short") else ""
  val details = listOf(check.name, check.batch, check.expiry)
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .joinToString(" · ")
  SurfaceCard(container = style.container, border = style.accent.copy(alpha = 0.35f)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(style.icon, contentDescription = null, tint = style.accent, modifier = Modifier.size(18.dp))
      Text(title, style = MaterialTheme.typography.titleMedium, color = style.accent)
    }
    if (details.isNotEmpty()) {
      Text(details, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
    Text(
      java.text.DateFormat.getDateTimeInstance().format(check.time),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    expiryKey(check.expiry)?.let { key ->
      Text(t(key), style = MaterialTheme.typography.bodySmall, color = if (key == "EXPIRED") RxMatchFg else RxNearFg)
    }
  }
}

@Composable
fun VerdictBlock(verdict: Verdict, expiry: String, latest: String, recordCount: Int, t: (String) -> String) {
  val style = outcomeStyle(verdict.outcome)
  val warning = expiryKey(expiry)
  if (warning != null) {
    val expired = warning == "EXPIRED"
    SurfaceCard(container = if (expired) RxMatchBg else RxNearBg, border = if (expired) RxMatchFg else RxNearFg) {
      Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = if (expired) RxMatchFg else RxNearFg)
        Spacer(Modifier.width(8.dp))
        Text(t(warning), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
      }
    }
  }
  SurfaceCard(container = style.container, border = style.accent.copy(alpha = 0.4f)) {
    Row(verticalAlignment = Alignment.Top) {
      Icon(style.icon, contentDescription = null, tint = style.accent)
      Spacer(Modifier.width(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(t(shortKey(verdict.outcome)), style = MaterialTheme.typography.titleMedium, color = style.accent)
        Text(t(verdict.outcome.name), style = MaterialTheme.typography.bodyLarge)
      }
      if (verdict.evaluations.isNotEmpty()) {
        val eval = verdict.evaluations.first()
        if (eval.matchedAttributes.isNotEmpty()) {
          Text("${t("matched_attrs")}: ${eval.matchedAttributes.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = style.accent)
        }
        if (eval.missingAttributes.isNotEmpty()) {
          Text("${t("missing_attrs")}: ${eval.missingAttributes.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
  if (verdict.records.isEmpty()) {
    Text(
      "$recordCount ${t("checked_n")} · ${t("latest")}: $latest",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  } else {
    verdict.records.forEach { record ->
      SurfaceCard {
        Text(record.name, style = MaterialTheme.typography.titleMedium)
        Text("${t("batch")}: ${record.batch}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        if (record.manufacturer.isNotBlank()) {
          Text("${t("manufacturer")}: ${record.manufacturer}", style = MaterialTheme.typography.bodySmall)
        }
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

fun outcomeStyle(outcome: Outcome) = when (outcome) {
  Outcome.MATCH -> OutcomeStyle(RxMatchBg, RxMatchFg, Icons.Filled.Warning)
  Outcome.NEAR_MATCH -> OutcomeStyle(RxNearBg, RxNearFg, Icons.Filled.Warning)
  Outcome.NOT_LISTED -> OutcomeStyle(RxNeutralBg, RxMuted, Icons.Filled.Info)
  Outcome.INSUFFICIENT_DATA -> OutcomeStyle(RxNearBg, RxNearFg, Icons.Filled.Info)
}

data class OutcomeStyle(val container: Color, val accent: Color, val icon: ImageVector)

@Composable
fun ActionButton(
  text: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  filled: Boolean = true,
) {
  val content: @Composable () -> Unit = {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(8.dp))
      Text(text)
    }
  }
  if (filled) {
    androidx.compose.material3.Button(
      onClick = onClick,
      modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
      enabled = enabled,
      shape = RoundedCornerShape(14.dp),
      content = { content() },
    )
  } else {
    androidx.compose.material3.OutlinedButton(
      onClick = onClick,
      modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
      enabled = enabled,
      shape = RoundedCornerShape(14.dp),
      content = { content() },
    )
  }
}
