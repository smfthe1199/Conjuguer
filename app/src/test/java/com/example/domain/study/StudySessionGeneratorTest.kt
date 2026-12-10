package com.example.domain.study

import com.example.domain.model.FrenchTense
import com.example.domain.practice.PracticeScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StudySessionGeneratorTest {

  @Test
  fun `generateQuizQuestions returns requested count of valid questions`() {
    val questions = StudySessionGenerator.generateQuizQuestions(
      count = 10,
      scope = PracticeScope.ALL,
      savedVerbs = setOf("parler", "être"),
      random = Random(123),
    )
    assertEquals(10, questions.size)
    questions.forEach { q ->
      assertEquals(4, q.options.size)
      assertTrue(q.correctAnswer in q.options)
    }
  }

  @Test
  fun `evaluateWrittenAnswer handles agreement markers pronouns and accent hints`() {
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("je parle", "je parle").isCorrect)
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("  J’AI PARLÉ ", "j'ai parlé").isCorrect)
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("je suis allé", "je suis allé(e)").isCorrect)
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("je suis allée", "je suis allé(e)").isCorrect)
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("elle parle", "il / elle / on parle").isCorrect)
    assertTrue(StudySessionGenerator.evaluateWrittenAnswer("je sois", "que je sois").isCorrect)

    val missingAccent = StudySessionGenerator.evaluateWrittenAnswer("j'ai parle", "j'ai parlé")
    assertFalse(missingAccent.isCorrect)
    assertNotNull(missingAccent.accentHint)
  }

  @Test
  fun `generateFlashcardDeck builds non-empty cards for filters and tenses`() {
    val etreDeck = StudySessionGenerator.generateFlashcardDeck(
      deckFilter = FlashcardDeckFilter.ETRE_VERBS,
      tenseFilter = FrenchTense.PASSE_COMPOSE,
      savedVerbs = emptySet(),
      random = Random(99),
    )
    assertTrue(etreDeck.isNotEmpty())
    assertTrue(etreDeck.all { it.tense == FrenchTense.PASSE_COMPOSE })
    assertTrue(etreDeck.all { it.auxiliaryLabel == "être" })
  }
}
