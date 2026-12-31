package com.rxguard.setu.features.recall

import com.rxguard.setu.data.Recall

enum class Outcome { MATCH, NEAR_MATCH, NOT_LISTED, INSUFFICIENT_DATA }
data class Label(
  val name: String,
  val batch: String,
  val expiry: String,
  val genericName: String = "",
  val manufacturer: String = "",
  val strength: String = "",
  val dosageForm: String = "",
)

data class MatchEvaluation(
  val outcome: Outcome,
  val matchedAttributes: List<String>,
  val missingAttributes: List<String>,
  val explanation: String,
)

fun norm(s: String) = s.uppercase().filter { it.isLetterOrDigit() }
private fun ocr(s: String) = norm(s).map { mapOf('O' to '0','I' to '1','L' to '1','S' to '5','B' to '8','Z' to '2')[it] ?: it }.joinToString("")
private fun oneEdit(a: String, b: String): Boolean {
  val (s, l) = if (a.length <= b.length) a to b else b to a
  if (l.length - s.length > 1) return false
  val i = s.indices.firstOrNull { s[it] != l[it] } ?: return l.length > s.length
  return s.substring(if (s.length == l.length) i + 1 else i) == l.substring(i + 1)
}
fun compare(name: String, batch: String, recName: String, recBatch: String): Outcome {
  val b = norm(batch); val r = norm(recBatch)
  val sameName = norm(name) == norm(recName)
  return when {
    b.isEmpty() -> Outcome.NOT_LISTED
    b == r && sameName -> Outcome.MATCH
    b == r || ocr(b) == ocr(r) || (b.length >= 5 && oneEdit(b, r)) -> Outcome.NEAR_MATCH
    else -> Outcome.NOT_LISTED
  }
}

fun evaluateRecall(label: Label, recall: Recall): MatchEvaluation {
  val b = norm(label.batch)
  val r = norm(recall.batch)
  val missing = buildList {
    if (b.isEmpty()) add("batch")
    if (norm(label.name).isEmpty()) add("name")
    if (norm(label.manufacturer).isEmpty() && recall.manufacturer.isNotBlank()) add("manufacturer")
    if (norm(label.strength).isEmpty() && recall.strength.isNotBlank()) add("strength")
  }
  if (b.isEmpty() && norm(label.name).isEmpty()) {
    return MatchEvaluation(Outcome.INSUFFICIENT_DATA, emptyList(), missing, "Batch and medicine name are missing.")
  }
  if (b.isEmpty()) {
    return MatchEvaluation(Outcome.INSUFFICIENT_DATA, emptyList(), missing, "Batch number is required for reliable recall verification.")
  }

  val matched = mutableListOf<String>()
  val exactBatch = b == r
  val ocrBatch = !exactBatch && (ocr(b) == ocr(r) || (b.length >= 5 && oneEdit(b, r)))
  if (exactBatch) matched.add("batch") else if (ocrBatch) matched.add("batch (OCR/near)")

  val sameBrand = norm(label.name).isNotEmpty() && norm(label.name) == norm(recall.name)
  val sameGeneric = norm(label.genericName).isNotEmpty() && norm(recall.genericName).isNotEmpty() && norm(label.genericName) == norm(recall.genericName)
  if (sameBrand) matched.add("brand")
  if (sameGeneric) matched.add("generic")

  val mfgConflict = norm(label.manufacturer).isNotEmpty() && norm(recall.manufacturer).isNotEmpty() && norm(label.manufacturer) != norm(recall.manufacturer)
  val sameMfg = norm(label.manufacturer).isNotEmpty() && norm(recall.manufacturer).isNotEmpty() && norm(label.manufacturer) == norm(recall.manufacturer)
  if (sameMfg) matched.add("manufacturer")

  val strengthConflict = norm(label.strength).isNotEmpty() && norm(recall.strength).isNotEmpty() && norm(label.strength) != norm(recall.strength)
  val sameStrength = norm(label.strength).isNotEmpty() && norm(recall.strength).isNotEmpty() && norm(label.strength) == norm(recall.strength)
  if (sameStrength) matched.add("strength")

  val sameForm = norm(label.dosageForm).isNotEmpty() && norm(recall.dosageForm).isNotEmpty() && norm(label.dosageForm) == norm(recall.dosageForm)
  if (sameForm) matched.add("dosageForm")

  val outcome = when {
    exactBatch && (sameBrand || sameGeneric) && !mfgConflict && !strengthConflict -> Outcome.MATCH
    exactBatch || ocrBatch -> Outcome.NEAR_MATCH
    else -> Outcome.NOT_LISTED
  }
  val explanation = when (outcome) {
    Outcome.MATCH -> "Exact batch and product match (${matched.joinToString(", ")})."
    Outcome.NEAR_MATCH -> "Potential match on ${matched.joinToString(", ")}; verify label details."
    Outcome.NOT_LISTED -> "Batch did not match this recall record."
    Outcome.INSUFFICIENT_DATA -> "Insufficient data to verify."
  }
  return MatchEvaluation(outcome, matched, missing, explanation)
}
fun parseLabel(text: String): Label {
  val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
  val batch = Regex("""(?i)\b(?:batch|b\.\s?no|lot)\.?\s*(?:no\b\.?|number\b)?\s*[:.\-]?\s*([A-Z0-9][A-Z0-9\-/]{2,})""").find(text)
  val exp = Regex("""(?i)\b(?:exp(?:iry)?)\.?\s*(?:date\b)?\s*[:.\-]?\s*(\d{4}[/\-.]\d{1,2}(?:[/\-.]\d{1,2})?|(?:\d{1,2}[/\-.])?(?:\d{1,2}|[A-Z]{3})[/\-. ]\s?\d{2,4})""").find(text)
  val name = lines.firstOrNull { Regex("(?i)\\d+\\s?(mg|ml|mcg)|tablet|capsule|syrup").containsMatchIn(it) } ?: lines.firstOrNull().orEmpty()
  return Label(name, batch?.groupValues?.get(1).orEmpty(), exp?.groupValues?.get(1).orEmpty())
}

fun today() = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date()).toInt()

fun expiryKey(expiry: String) = when (isExpired(expiry, today())) {
  true -> "EXPIRED"
  null -> "UNREAD"
  false -> null
}

// null = date unreadable. A month-only expiry is valid to the end of that month. today = yyyymmdd
fun isExpired(expiry: String, today: Int): Boolean? {
  val g = Regex("""(?:(\d{1,2})[/\-. ]\s?)?(\d{1,2}|[A-Z]{3,9})[/\-. ]\s?(\d{4}|\d{2})""").matchEntire(expiry.trim().uppercase()
    .replace(Regex("""^(\d{4})[/\-.](\d{1,2})[/\-.](\d{1,2})$"""), "$3/$2/$1").replace(Regex("""^(\d{4})[/\-.](\d{1,2})$"""), "$2/$1"))?.groupValues ?: return null
  val month = g[2].toIntOrNull() ?: ("JAN FEB MAR APR MAY JUN JUL AUG SEP OCT NOV DEC".split(" ").indexOf(g[2].take(3)) + 1)
  val day = if (g[1].isEmpty()) 31 else g[1].toInt()
  if (month !in 1..12 || day !in 1..31) return null
  val year = g[3].toInt().let { if (it < 100) 2000 + it else it }
  return year * 10000 + month * 100 + day < today
}

// Header: batch,name,reason,source,updated (or extended 12-col). Any bad row rejects the whole file (null).
fun parseCsv(text: String): List<List<String>>? {
  val rows = text.removePrefix("\uFEFF").lines().filter { it.isNotBlank() }
    .map { row -> row.split(Regex(""",(?=(?:[^"]*"[^"]*")*[^"]*$)""")).map { it.trim().removeSurrounding("\"").replace("\"\"", "\"").trim() } }
  if (rows.size < 2) return null
  val header = rows[0].map { it.lowercase() }
  val baseHeader = listOf("batch", "name", "reason", "source", "updated")
  val extHeader = baseHeader + listOf("recallid", "genericname", "manufacturer", "strength", "dosageform", "recallstatus", "sourceurl")
  if (header != baseHeader && header != extHeader) return null
  val expectedCols = header.size
  val data = rows.drop(1)
  val valid = data.all { r ->
    r.size == expectedCols &&
      r.take(5).all { it.isNotEmpty() } &&
      norm(r[0]).isNotEmpty() &&
      r[4].matches(Regex("""\d{4}-\d{2}-\d{2}"""))
  }
  if (!valid) return null
  return data.distinctBy { norm(it[0]) to norm(it[1]) }
}
