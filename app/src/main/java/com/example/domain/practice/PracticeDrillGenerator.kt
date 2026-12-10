package com.example.domain.practice

import com.example.domain.conjugation.FrenchConjugationEngine
import com.example.domain.conjugation.FrenchVerbLexicon
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.FrenchTense
import com.example.domain.model.VerbLexiconEntry
import kotlin.random.Random

enum class PracticeScope(val label: String) {
  ALL("All Verbs"),
  PRESENT_ONLY("Présent"),
  PAST_AND_FUTURE("Past & Future"),
  SUBJUNCTIVE_COND("Subj. & Cond."),
  SAVED_ONLY("Saved Verbs"),
}

data class PracticeQuestion(
  val infinitive: String,
  val englishTranslation: String,
  val tense: FrenchTense,
  val subjectLabel: String,
  val correctAnswer: String,
  val options: List<String>,
  val explanation: String,
)

object PracticeDrillGenerator {

  fun generateQuestion(
    scope: PracticeScope,
    savedVerbs: Set<String>,
    random: Random = Random.Default,
  ): PracticeQuestion {
    val candidateVerbs: List<String> = when (scope) {
      PracticeScope.SAVED_ONLY -> {
        val validSaved = savedVerbs.filter {
          FrenchConjugationEngine.conjugate(it) is ConjugationLookupResult.Success
        }
        validSaved.ifEmpty { FrenchVerbLexicon.entries.take(15).map { it.infinitive } }
      }
      else -> FrenchVerbLexicon.entries.map { it.infinitive }
    }

    val chosenVerb = candidateVerbs[random.nextInt(candidateVerbs.size)]
    val lookup = FrenchConjugationEngine.conjugate(chosenVerb)
    val conjugated = (lookup as? ConjugationLookupResult.Success)?.verb
      ?: (FrenchConjugationEngine.conjugate("parler") as ConjugationLookupResult.Success).verb

    val allowedTenses = when (scope) {
      PracticeScope.PRESENT_ONLY -> listOf(FrenchTense.PRESENT)
      PracticeScope.PAST_AND_FUTURE -> listOf(
        FrenchTense.PASSE_COMPOSE,
        FrenchTense.IMPARFAIT,
        FrenchTense.FUTUR_SIMPLE,
      )
      PracticeScope.SUBJUNCTIVE_COND -> listOf(
        FrenchTense.SUBJONCTIF,
        FrenchTense.CONDITIONNEL,
      )
      else -> listOf(
        FrenchTense.PRESENT,
        FrenchTense.PASSE_COMPOSE,
        FrenchTense.IMPARFAIT,
        FrenchTense.FUTUR_SIMPLE,
        FrenchTense.CONDITIONNEL,
        FrenchTense.SUBJONCTIF,
      )
    }.filter { it in conjugated.tenses }

    val tense = allowedTenses[random.nextInt(allowedTenses.size)]
    val rows = conjugated.tenses[tense].orEmpty()
    val targetRow = rows[random.nextInt(rows.size)]
    val correctAnswer = targetRow.fullAffirmative

    // Collect plausible distractors from other persons and other tenses of the same verb
    val distractorPool = linkedSetOf<String>()
    rows.filter { it.fullAffirmative != correctAnswer }.forEach {
      distractorPool.add(it.fullAffirmative)
    }
    conjugated.tenses.values.flatten()
      .filter { it.personIndex == targetRow.personIndex && it.fullAffirmative != correctAnswer }
      .forEach { distractorPool.add(it.fullAffirmative) }

    // Also mix in wrong person swaps with the same subject pronoun
    rows.filter { it.personIndex != targetRow.personIndex }.forEach { otherRow ->
      val otherVerbPart = extractPredicate(otherRow.fullAffirmative, otherRow.subjectPronoun)
      val targetSubjPrefix = extractSubjectPrefix(targetRow.fullAffirmative, targetRow.subjectPronoun)
      if (otherVerbPart.isNotBlank() && targetSubjPrefix.isNotBlank()) {
        val swapped = "$targetSubjPrefix$otherVerbPart".trim()
        if (swapped != correctAnswer) distractorPool.add(swapped)
      }
    }

    // Fallback distractors from another lexicon entry if impersonal-only (e.g. falloir)
    if (distractorPool.size < 3) {
      val fallbackEntry: VerbLexiconEntry = FrenchVerbLexicon.entries.first { it.infinitive == "avoir" }
      val fallback = (FrenchConjugationEngine.conjugate(fallbackEntry.infinitive) as ConjugationLookupResult.Success).verb
      fallback.tenses[tense]?.forEach {
        if (it.fullAffirmative != correctAnswer) distractorPool.add(it.fullAffirmative)
      }
    }

    val chosenDistractors = distractorPool.toList().shuffled(random).take(3)
    val options = (listOf(correctAnswer) + chosenDistractors).shuffled(random)

    val subjectLabel = if (tense.isSubjunctive) {
      "que ${targetRow.subjectPronoun}".replace("que il / elle / on", "qu'il / elle / on")
    } else {
      targetRow.subjectPronoun
    }

    return PracticeQuestion(
      infinitive = conjugated.displayInfinitive,
      englishTranslation = conjugated.englishTranslation,
      tense = tense,
      subjectLabel = subjectLabel,
      correctAnswer = correctAnswer,
      options = options,
      explanation = "${conjugated.displayInfinitive} (${conjugated.group.frenchLabel}) in ${tense.frenchName}: $correctAnswer. ${conjugated.learnerTip}",
    )
  }

  private fun extractPredicate(fullForm: String, subjectPronoun: String): String {
    val cleaned = fullForm.removePrefix("que ").removePrefix("qu'")
    return when {
      cleaned.startsWith("j'") -> cleaned.removePrefix("j'")
      cleaned.startsWith("$subjectPronoun ") -> cleaned.removePrefix("$subjectPronoun ")
      else -> cleaned.substringAfter(" ", cleaned)
    }
  }

  private fun extractSubjectPrefix(fullForm: String, subjectPronoun: String): String {
    val que = if (fullForm.startsWith("que ")) "que " else if (fullForm.startsWith("qu'")) "qu'" else ""
    val body = fullForm.removePrefix("que ").removePrefix("qu'")
    return when {
      body.startsWith("j'") -> "${que}je "
      body.startsWith("$subjectPronoun ") -> "$que$subjectPronoun "
      else -> "$que$subjectPronoun "
    }
  }
}
