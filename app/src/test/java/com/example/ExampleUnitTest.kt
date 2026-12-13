package com.example

import com.example.data.catalog.ProgramCatalogMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun persianExerciseSynonymsMatchCatalog() {
    assertEquals("ex_2", ProgramCatalogMatcher.findCatalogExercise("بالا سینه دمبل")?.id)
    assertEquals("ex_3", ProgramCatalogMatcher.findCatalogExercise("فلای سینه دستگاه (Chest Fly Machine)")?.id)
    assertEquals("ex_6", ProgramCatalogMatcher.findCatalogExercise("لت سیم کش تو سینه")?.id)
    assertEquals("ex_19", ProgramCatalogMatcher.findCatalogExercise("روتینورکاف با دمبل")?.id)
    assertEquals("ex_27", ProgramCatalogMatcher.findCatalogExercise("گربه گاوی (Cat Cow)")?.id)
    assertEquals("ex_28", ProgramCatalogMatcher.findCatalogExercise("خلبانی")?.id)
  }

  @Test
  fun parseSummaryExtractsChecklistEntriesWithCalories() {
    val summary = """
      ۱. بالا سینه دمبل 3x12
      ۲. فیس پول 3x12
      ۳. پلانک 3x20 ثانیه
    """.trimIndent()
    val entries = ProgramCatalogMatcher.parseExercisesFromSummary("w1", summary, weightKg = 65f)
    assertEquals(3, entries.size)
    assertEquals("ex_2", entries[0].matchedCatalogId)
    assertEquals(3, entries[0].sets)
    assertTrue(entries[0].estimatedCaloriesBurned > 0)
    assertTrue(entries[0].calorieSourceNote.contains("Compendium"))
  }

  @Test
  fun usdaFoodEstimatorCalculatesMilkAndChickenCalories() {
    val milk = ProgramCatalogMatcher.estimateFoodCaloriesFromText("۱ لیوان شیر گاو + موز")
    assertNotNull(milk)
    assertEquals(230, milk.calories)
    assertTrue(milk.sourceNote.contains("USDA"))

    val chicken = ProgramCatalogMatcher.estimateFoodCaloriesFromText("۲۰۰ گرم سینه مرغ + برنج")
    assertEquals(572, chicken.calories)
  }
}
