package com.rxguard.setu.features.recall

import com.rxguard.setu.data.Recall

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecallVerificationTest {
  @Test fun exactMatchWithBatchAndManufacturer() {
    val label = Label(
      name = "Samplecet 500 mg Tablet",
      batch = "DEMO-A1023",
      expiry = "12/2026",
      manufacturer = "Acme Labs",
      strength = "500 mg",
    )
    val recall = Recall(
      batch = "DEMO-A1023",
      name = "Samplecet 500 mg Tablet",
      reason = "Failed dissolution",
      manufacturer = "Acme Labs",
      strength = "500 mg",
    )
    val eval = evaluateRecall(label, recall)
    assertEquals(Outcome.MATCH, eval.outcome)
    assertTrue(eval.matchedAttributes.contains("batch"))
    assertTrue(eval.matchedAttributes.contains("manufacturer"))
  }

  @Test fun differentManufacturerOrStrengthDowngradesToNearMatch() {
    val label = Label(
      name = "Samplecet 500 mg Tablet",
      batch = "DEMO-A1023",
      expiry = "12/2026",
      manufacturer = "Other Pharma",
      strength = "500 mg",
    )
    val recall = Recall(
      batch = "DEMO-A1023",
      name = "Samplecet 500 mg Tablet",
      reason = "Failed dissolution",
      manufacturer = "Acme Labs",
      strength = "500 mg",
    )
    val eval = evaluateRecall(label, recall)
    assertEquals(Outcome.NEAR_MATCH, eval.outcome)
  }

  @Test fun missingBatchReturnsInsufficientData() {
    val label = Label(name = "Samplecet 500 mg Tablet", batch = "", expiry = "12/2026")
    val recall = Recall(batch = "DEMO-A1023", name = "Samplecet 500 mg Tablet", reason = "Test")
    val eval = evaluateRecall(label, recall)
    assertEquals(Outcome.INSUFFICIENT_DATA, eval.outcome)
    assertTrue(eval.missingAttributes.contains("batch"))
  }

  @Test fun ocrErrorInBatchIsNearMatch() {
    val label = Label(name = "Samplecet 500 mg Tablet", batch = "DEM0-A1O23", expiry = "12/2026")
    val recall = Recall(batch = "DEMO-A1023", name = "Samplecet 500 mg Tablet", reason = "Test")
    val eval = evaluateRecall(label, recall)
    assertEquals(Outcome.NEAR_MATCH, eval.outcome)
  }

  @Test fun csvDeduplicatesAndSupportsExtendedColumns() {
    val csv = """
      batch,name,reason,source,updated,recallId,genericName,manufacturer,strength,dosageForm,recallStatus,sourceUrl
      B-100,Med A,Reason 1,CDSCO,2026-12-01,R1,Gen A,Acme,500mg,Tablet,ACTIVE,https://example.org
      B-100,Med A,Reason 1,CDSCO,2026-12-01,R1,Gen A,Acme,500mg,Tablet,ACTIVE,https://example.org
    """.trimIndent()
    val rows = parseCsv(csv)
    assertEquals(1, rows?.size)
    assertEquals("Acme", rows?.first()?.get(7))

    val invalid = "batch,name,reason,source,updated\nB-100,Med A,Reason 1,CDSCO,bad-date"
    assertNull(parseCsv(invalid))
  }
}
