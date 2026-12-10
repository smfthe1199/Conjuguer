package com.example.domain.study

import com.example.domain.conjugation.FrenchConjugationEngine
import com.example.domain.conjugation.FrenchVerbLexicon
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.FrenchTense
import com.example.domain.model.VerbCategory
import com.example.domain.practice.PracticeDrillGenerator
import com.example.domain.practice.PracticeQuestion
import com.example.domain.practice.PracticeScope
import kotlin.random.Random

object StudySessionGenerator {

  fun generateQuizQuestions(
    count: Int,
    scope: PracticeScope,
    savedVerbs: Set<String>,
    random: Random = Random.Default,
  ): List<PracticeQuestion> {
    val seenKeys = mutableSetOf<String>()
    val result = mutableListOf<PracticeQuestion>()
    var attempts = 0
    while (result.size < count && attempts < count * 8) {
      attempts++
      val candidate = PracticeDrillGenerator.generateQuestion(scope, savedVerbs, random)
      val key = "${candidate.infinitive}|${candidate.tense.name}|${candidate.subjectLabel}"
      if (seenKeys.add(key)) {
        result.add(candidate)
      }
    }
    while (result.size < count) {
      result.add(PracticeDrillGenerator.generateQuestion(scope, savedVerbs, random))
    }
    return result
  }

  data class WrittenEvaluation(
    val isCorrect: Boolean,
    val accentHint: String? = null,
  )

  fun evaluateWrittenAnswer(
    userInput: String,
    expectedFullForm: String,
  ): WrittenEvaluation {
    val normalizedUser = normalizeAnswer(userInput)
    if (normalizedUser.isEmpty()) return WrittenEvaluation(isCorrect = false)

    val acceptedVariants = buildAcceptedVariants(expectedFullForm)
    if (normalizedUser in acceptedVariants) {
      return WrittenEvaluation(isCorrect = true)
    }

    // Also allow omitting "que "/"qu'" in subjunctive if the learner typed just the subject + verb
    val noQueVariants = acceptedVariants.map {
      it.removePrefix("que ").removePrefix("qu'")
    }
    if (normalizedUser in noQueVariants) {
      return WrittenEvaluation(isCorrect = true)
    }

    // Check if the only difference is missing/wrong French accents
    val strippedUser = FrenchVerbLexicon.stripAccents(normalizedUser)
    val accentOnlyMatch = acceptedVariants.any {
      FrenchVerbLexicon.stripAccents(it) == strippedUser
    } || noQueVariants.any {
      FrenchVerbLexicon.stripAccents(it) == strippedUser
    }

    return if (accentOnlyMatch) {
      WrittenEvaluation(
        isCorrect = false,
        accentHint = "Watch the French accent mark in “$expectedFullForm”.",
      )
    } else {
      WrittenEvaluation(isCorrect = false)
    }
  }

  private fun buildAcceptedVariants(expectedFullForm: String): Set<String> {
    val base = normalizeAnswer(expectedFullForm)
    val variants = linkedSetOf(base)

    // Handle optional être agreement markers: (e), (s), (e)s
    val mascSg = base.replace("(e)s", "").replace("(e)", "")
    val femSg = base.replace("(e)s", "es").replace("(e)", "e")
    val mascPl = base.replace("(e)s", "s").replace("(e)", "")
    val femPl = base.replace("(e)s", "es").replace("(e)", "e")
    variants.addAll(listOf(mascSg, femSg, mascPl, femPl))

    // Handle "il / elle / on" or "ils / elles" shorthand if user writes "il ..." or "elle ..." or "on ..."
    val expanded = variants.toList()
    expanded.forEach { v ->
      if (v.contains("il / elle / on")) {
        variants.add(v.replace("il / elle / on", "il"))
        variants.add(v.replace("il / elle / on", "elle"))
        variants.add(v.replace("il / elle / on", "on"))
      }
      if (v.contains("ils / elles")) {
        variants.add(v.replace("ils / elles", "ils"))
        variants.add(v.replace("ils / elles", "elles"))
      }
    }
    return variants.map { normalizeAnswer(it) }.toSet()
  }

  private fun normalizeAnswer(raw: String): String {
    return raw.trim()
      .lowercase()
      .replace("’", "'")
      .replace(Regex("\\s+"), " ")
      .replace("' ", "'")
  }

  fun generateFlashcardDeck(
    deckFilter: FlashcardDeckFilter,
    tenseFilter: FrenchTense?,
    savedVerbs: Set<String>,
    random: Random = Random.Default,
  ): List<FlashcardItem> {
    val verbNames: List<String> = when (deckFilter) {
      FlashcardDeckFilter.ALL -> FrenchVerbLexicon.entries.map { it.infinitive }
      FlashcardDeckFilter.SAVED -> savedVerbs.toList().ifEmpty {
        FrenchVerbLexicon.entries.take(12).map { it.infinitive }
      }
      FlashcardDeckFilter.ESSENTIALS ->
        FrenchVerbLexicon.entries.filter { VerbCategory.ESSENTIALS in it.categories }.map { it.infinitive }
      FlashcardDeckFilter.ETRE_VERBS ->
        FrenchVerbLexicon.entries.filter { VerbCategory.MOVEMENT_ETRE in it.categories }.map { it.infinitive }
      FlashcardDeckFilter.STEM_CHANGERS ->
        FrenchVerbLexicon.entries.filter { VerbCategory.STEM_CHANGING in it.categories }.map { it.infinitive }
      FlashcardDeckFilter.REFLEXIVE ->
        FrenchVerbLexicon.entries.filter { VerbCategory.REFLEXIVE in it.categories }.map { it.infinitive }
      FlashcardDeckFilter.IRREGULAR ->
        FrenchVerbLexicon.entries.filter { VerbCategory.IRREGULAR in it.categories }.map { it.infinitive }
    }

    val coreTenses = listOf(
      FrenchTense.PRESENT,
      FrenchTense.PASSE_COMPOSE,
      FrenchTense.IMPARFAIT,
      FrenchTense.FUTUR_SIMPLE,
    )

    val shuffledVerbs = verbNames.shuffled(random).take(16)
    return shuffledVerbs.mapNotNull { infinitive ->
      val lookup = FrenchConjugationEngine.conjugate(infinitive)
      val verb = (lookup as? ConjugationLookupResult.Success)?.verb ?: return@mapNotNull null
      val chosenTense = if (tenseFilter != null && tenseFilter in verb.tenses) {
        tenseFilter
      } else {
        coreTenses.filter { it in verb.tenses }.random(random)
      }
      val rows = verb.tenses[chosenTense].orEmpty()
      if (rows.isEmpty()) return@mapNotNull null
      val targetRow = rows[random.nextInt(rows.size)]
      val subjectPrompt = if (chosenTense.isSubjunctive) {
        "que ${targetRow.subjectPronoun}".replace("que il / elle / on", "qu'il / elle / on")
      } else {
        targetRow.subjectPronoun
      }

      FlashcardItem(
        id = "${verb.displayInfinitive}_${chosenTense.name}_${targetRow.personIndex}",
        infinitive = verb.displayInfinitive,
        english = verb.englishTranslation,
        groupLabel = verb.group.frenchLabel,
        auxiliaryLabel = verb.auxiliary.label,
        tense = chosenTense,
        promptSubject = subjectPrompt,
        targetForm = targetRow.fullAffirmative,
        allTenseRows = rows,
        exampleFrench = verb.exampleFrench,
        exampleEnglish = verb.exampleEnglish,
        learnerTip = verb.learnerTip,
      )
    }
  }
}
