package com.example.domain.practice

import com.example.domain.conjugation.FrenchVerbLexicon
import com.example.domain.model.FrenchTense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PracticeDrillGeneratorTest {

  @Test
  fun `generated question has 4 unique options containing correct answer`() {
    val random = Random(42)
    repeat(20) {
      val q = PracticeDrillGenerator.generateQuestion(
        scope = PracticeScope.ALL,
        savedVerbs = setOf("parler", "être"),
        random = random,
      )
      assertEquals(4, q.options.size)
      assertEquals(4, q.options.distinct().size)
      assertTrue(q.correctAnswer in q.options)
    }
  }

  @Test
  fun `present only scope strictly generates present tense`() {
    val q = PracticeDrillGenerator.generateQuestion(
      scope = PracticeScope.PRESENT_ONLY,
      savedVerbs = emptySet(),
      random = Random(7),
    )
    assertEquals(FrenchTense.PRESENT, q.tense)
  }

  @Test
  fun `lexicon searches support english cues and unaccented queries`() {
    val accentResults = FrenchVerbLexicon.searchSuggestions("etre")
    assertTrue(accentResults.any { it.infinitive == "être" })

    val englishResults = FrenchVerbLexicon.searchSuggestions("speak")
    assertTrue(englishResults.any { it.infinitive == "parler" })
  }
}
