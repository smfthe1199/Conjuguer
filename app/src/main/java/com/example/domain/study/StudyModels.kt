package com.example.domain.study

import com.example.domain.model.ConjugationRow
import com.example.domain.model.FrenchTense
import com.example.domain.practice.PracticeQuestion
import com.example.domain.practice.PracticeScope

enum class PracticeMode(val label: String) {
  QUIZ_TEST("Quiz Test"),
  FLASHCARDS("Flashcards"),
  QUICK_DRILL("Quick Drill"),
}

enum class QuizInputType(val label: String) {
  MIXED("Mixed"),
  MULTIPLE_CHOICE("Multiple Choice"),
  WRITTEN("Type Answer"),
}

enum class QuizLength(val count: Int, val label: String) {
  FIVE(5, "5 Qs"),
  TEN(10, "10 Qs"),
  FIFTEEN(15, "15 Qs"),
}

enum class QuizPhase {
  SETUP,
  ACTIVE,
  RESULTS,
}

data class QuizAnswerRecord(
  val question: PracticeQuestion,
  val userAnswer: String,
  val isCorrect: Boolean,
  val isWrittenQuestion: Boolean,
  val accentHint: String? = null,
)

data class QuizSessionState(
  val phase: QuizPhase = QuizPhase.SETUP,
  val scope: PracticeScope = PracticeScope.ALL,
  val length: QuizLength = QuizLength.TEN,
  val inputType: QuizInputType = QuizInputType.MIXED,
  val questions: List<PracticeQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val writtenInput: String = "",
  val currentFeedback: QuizAnswerRecord? = null,
  val records: List<QuizAnswerRecord> = emptyList(),
) {
  val currentQuestion: PracticeQuestion?
    get() = questions.getOrNull(currentIndex)

  val scoreCount: Int
    get() = records.count { it.isCorrect }

  val isCurrentWritten: Boolean
    get() = when (inputType) {
      QuizInputType.MULTIPLE_CHOICE -> false
      QuizInputType.WRITTEN -> true
      QuizInputType.MIXED -> currentIndex % 2 == 1
    }
}

enum class FlashcardDeckFilter(val label: String) {
  ALL("All Verbs"),
  SAVED("Saved"),
  ESSENTIALS("Essentials"),
  ETRE_VERBS("Être Verbs"),
  STEM_CHANGERS("Stem-Changers"),
  REFLEXIVE("Reflexive"),
  IRREGULAR("Irregular"),
}

data class FlashcardItem(
  val id: String,
  val infinitive: String,
  val english: String,
  val groupLabel: String,
  val auxiliaryLabel: String,
  val tense: FrenchTense,
  val promptSubject: String,
  val targetForm: String,
  val allTenseRows: List<ConjugationRow>,
  val exampleFrench: String,
  val exampleEnglish: String,
  val learnerTip: String,
)

data class FlashcardSessionState(
  val deckFilter: FlashcardDeckFilter = FlashcardDeckFilter.ESSENTIALS,
  val tenseFilter: FrenchTense? = null,
  val cards: List<FlashcardItem> = emptyList(),
  val currentIndex: Int = 0,
  val isFlipped: Boolean = false,
  val masteredIds: Set<String> = emptySet(),
  val reviewedCount: Int = 0,
  val isComplete: Boolean = false,
) {
  val currentCard: FlashcardItem?
    get() = cards.getOrNull(currentIndex)
}
