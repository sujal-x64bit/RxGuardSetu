package com.rxguard.setu.features.recall

import com.rxguard.setu.core.localization.tr
import com.rxguard.setu.core.localization.words

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatcherTest {
  @Test fun exactBatchAndNameIsMatch() {
    assertEquals(Outcome.MATCH, compare("Samplecet 500 mg Tablet", "DEMO-A1023", "Samplecet 500 mg Tablet", "DEMO-A1023"))
  }

  @Test fun sameBatchDifferentNameIsNearMatch() {
    assertEquals(Outcome.NEAR_MATCH, compare("Other medicine", "DEMO-A1023", "Samplecet 500 mg Tablet", "DEMO-A1023"))
  }

  @Test fun oneCharacterBatchDifferenceIsNearMatch() {
    assertEquals(Outcome.NEAR_MATCH, compare("Samplecet 500 mg Tablet", "DEMO-A1024", "Samplecet 500 mg Tablet", "DEMO-A1023"))
  }

  @Test fun differentBatchIsNotListed() {
    assertEquals(Outcome.NOT_LISTED, compare("Samplecet 500 mg Tablet", "ZZZ-999", "Samplecet 500 mg Tablet", "DEMO-A1023"))
  }

  @Test fun emptyBatchIsNotListed() {
    assertEquals(Outcome.NOT_LISTED, compare("Samplecet 500 mg Tablet", " ", "Samplecet 500 mg Tablet", "DEMO-A1023"))
  }

  @Test fun expiryBoundaries() {
    assertEquals(true, isExpired("2026-12-28", 20261229))
    assertEquals(false, isExpired("12/2026", 20261229))
    assertEquals(true, isExpired("12/2025", 20261229))
    assertNull(isExpired("not-a-date", 20261229))
  }

  @Test fun parsesATypicalLabel() {
    val label = parseLabel("Samplecet 500 mg Tablet\nBatch No: DEMO-A1023\nExp: 12/2025")
    assertEquals("Samplecet 500 mg Tablet", label.name)
    assertEquals("DEMO-A1023", label.batch)
    assertEquals("12/2025", label.expiry)
  }

  @Test fun csvRequiresTheExactHeaderAndValidDates() {
    val good = """
      batch,name,reason,source,updated
      DEMO-1,Samplecet,Failed test,Clinic notice,2026-12-01
    """.trimIndent()
    assertEquals(1, parseCsv(good)?.size)

    val badDate = """
      batch,name,reason,source,updated
      DEMO-1,Samplecet,Failed test,Clinic notice,12/01/2026
    """.trimIndent()
    assertNull(parseCsv(badDate))
    assertNull(parseCsv("name,batch\nA,B"))
  }

  @Test fun everyPhraseHasThreeLanguages() {
    words.forEach { (key, values) ->
      assertEquals(key, 3, values.size)
      values.forEach { assertTrue(it.isNotBlank()) }
    }
    assertTrue(words.getValue("import_ok").all { it.contains("%d") })
    assertTrue(words.getValue("results").all { it.contains("%d") })
  }

  @Test fun languageIndexIsClamped() {
    assertEquals(words.getValue("home")[2], tr(2, "home"))
    assertEquals(words.getValue("home")[0], tr(-4, "home"))
    assertEquals(words.getValue("home")[2], tr(9, "home"))
  }

  @Test fun ocrConfusionIsNearMatch() {
    assertEquals(Outcome.NEAR_MATCH, compare("Samplecet", "DEM0-A1O23", "Samplecet", "DEMO-A1023"))
    assertEquals(Outcome.NEAR_MATCH, compare("Samplecet", "5S80", "Samplecet", "5580"))
  }

  @Test fun csvSupportsQuotedCommas() {
    val csv = """
      batch,name,reason,source,updated
      DEMO-N7001,Fauxzole 20 mg,"Demo: failed test, sample only",Clinic,2026-12-29
    """.trimIndent()
    val rows = parseCsv(csv)
    assertEquals(1, rows?.size)
    assertEquals("Demo: failed test, sample only", rows?.first()?.get(2))
  }
}
