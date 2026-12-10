package com.example.domain.model

enum class VerbGroup(val frenchLabel: String, val englishLabel: String) {
  GROUP_1("1er groupe (-er)", "1st group (-er)"),
  GROUP_2("2e groupe (-ir)", "2nd group (-ir)"),
  GROUP_3("3e groupe (irrégulier)", "3rd group (irregular)"),
}

enum class Auxiliary(val label: String) {
  AVOIR("avoir"),
  ETRE("être"),
}

enum class FrenchTense(
  val frenchName: String,
  val englishHint: String,
  val isCompound: Boolean = false,
  val isSubjunctive: Boolean = false,
  val isImperative: Boolean = false,
) {
  PRESENT("Présent", "Current & habitual actions"),
  PASSE_COMPOSE("Passé Composé", "Completed past actions", isCompound = true),
  IMPARFAIT("Imparfait", "Ongoing or habitual past"),
  FUTUR_SIMPLE("Futur Simple", "Future actions (will)"),
  CONDITIONNEL("Conditionnel", "Hypothetical & polite (would)"),
  SUBJONCTIF("Subjonctif Présent", "Wishes, doubt & necessity", isSubjunctive = true),
  PLUS_QUE_PARFAIT("Plus-que-parfait", "Earlier past (had done)", isCompound = true),
  IMPERATIF("Impératif", "Commands & invitations", isImperative = true),
}

enum class VerbCategory(val label: String) {
  ESSENTIALS("Essentials"),
  DAILY_LIFE("Daily Life"),
  MOVEMENT_ETRE("Être Verbs"),
  STEM_CHANGING("Stem-Changers"),
  REFLEXIVE("Reflexive"),
  IRREGULAR("Irregular"),
}

data class VerbLexiconEntry(
  val infinitive: String,
  val english: String,
  val group: VerbGroup,
  val auxiliary: Auxiliary = Auxiliary.AVOIR,
  val defaultReflexive: Boolean = false,
  val categories: List<VerbCategory> = emptyList(),
  val learnerTip: String = "",
  val exampleFrench: String = "",
  val exampleEnglish: String = "",
  val isImpersonalOnly: Boolean = false,
)

data class ConjugationRow(
  val personIndex: Int,
  val subjectPronoun: String,
  val reflexivePronoun: String,
  val auxiliaryForm: String,
  val stem: String,
  val ending: String,
  val agreementSuffix: String,
  val fullAffirmative: String,
  val fullNegative: String,
  val affirmativeStemPart: String,
  val affirmativeEndingPart: String,
  val isImpersonalPlaceholder: Boolean = false,
)

data class ConjugatedVerb(
  val infinitive: String,
  val displayInfinitive: String,
  val englishTranslation: String,
  val group: VerbGroup,
  val auxiliary: Auxiliary,
  val isReflexive: Boolean,
  val canToggleReflexive: Boolean,
  val isImpersonalOnly: Boolean,
  val presentParticiple: String,
  val pastParticiple: String,
  val gerund: String,
  val learnerTip: String,
  val exampleFrench: String,
  val exampleEnglish: String,
  val tenses: Map<FrenchTense, List<ConjugationRow>>,
  val isFromLexicon: Boolean,
)

sealed interface ConjugationLookupResult {
  data class Success(val verb: ConjugatedVerb) : ConjugationLookupResult

  data class NotFound(
    val query: String,
    val suggestions: List<VerbLexiconEntry>,
  ) : ConjugationLookupResult
}
