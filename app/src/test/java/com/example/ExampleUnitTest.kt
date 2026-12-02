package com.example

import com.example.data.CwpReferenceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun awardsCatalogAndRanksAreValid() {
    assertEquals(10, CwpReferenceCatalog.awardDefinitions.size)
    assertTrue(CwpReferenceCatalog.awardDefinitions.all { it.xp in 50L..1000L && it.target >= 1L })
    assertEquals("Seedling", CwpReferenceCatalog.rankForXp(0L).title)
    assertEquals("Builder", CwpReferenceCatalog.rankForXp(300L).title)
    assertEquals("WoeCo Legend", CwpReferenceCatalog.rankForXp(2000L).title)
  }
}
