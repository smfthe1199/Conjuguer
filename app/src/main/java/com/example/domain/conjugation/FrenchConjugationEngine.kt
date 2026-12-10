package com.example.domain.conjugation

import com.example.domain.model.Auxiliary
import com.example.domain.model.ConjugatedVerb
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.ConjugationRow
import com.example.domain.model.FrenchTense
import com.example.domain.model.VerbGroup
import com.example.domain.model.VerbLexiconEntry

/**
 * Deterministic French verb conjugation engine covering:
 * - 1st group (-er), including -cer, -ger, -yer, -eler/-eter (doubling & grave), e_er, é_er stem rules
 * - 2nd group (-ir with -iss- infix)
 * - 3rd group irregular patterns and prefix-compound inheritance (comprendre -> prendre, devenir -> venir, etc.)
 * - Auxiliary selection (avoir vs être, reflexive force-être, agreement suffixes)
 * - Elision (j', m', t', s', n', qu') and negation (ne ... pas)
 */
object FrenchConjugationEngine {

  private data class IrregularSpec(
    val present: List<String>, // 6 forms: je, tu, il, nous, vous, ils
    val imparfaitStem: String? = null,
    val futurStem: String,
    val subjonctif: List<String>? = null, // 6 forms without "que "
    val imperatif: List<String>? = null, // 3 forms: tu, nous, vous
    val presentParticiple: String,
    val pastParticiple: String,
    val auxiliary: Auxiliary = Auxiliary.AVOIR,
    val group: VerbGroup = VerbGroup.GROUP_3,
    val isImpersonalOnly: Boolean = false,
  )

  private val subjectPronouns = listOf(
    "je",
    "tu",
    "il / elle / on",
    "nous",
    "vous",
    "ils / elles",
  )

  private val shortSubjectPronouns = listOf("je", "tu", "il/elle", "nous", "vous", "ils/elles")
  private val reflexivePronouns = listOf("me", "te", "se", "nous", "vous", "se")
  private val imperativePronouns = listOf("tu", "nous", "vous")

  private val aspirateHVerbs = setOf(
    "haïr", "hurler", "hanter", "harceler", "hâter", "hausser",
    "heurter", "hiberner", "hisser", "hocher", "honnir", "huer",
  )

  private val doubleConsonantElerEter = setOf(
    "appeler", "rappeler", "épeler", "jeter", "rejeter", "projeter", "feuilleter", "hoqueter",
  )

  private val regularGroup2Ir = setOf(
    "finir", "choisir", "réussir", "grandir", "remplir", "obéir", "réfléchir", "agir",
    "punir", "bâtir", "guérir", "applaudir", "rougir", "salir", "nourrir", "ralentir",
    "avertir", "définir", "établir", "fournir", "garantir", "investir", "réunir",
    "saisir", "subir", "trahir", "unir", "vieillir", "maigrir", "grossir", "blanchir",
    "noircir", "jaunir", "verdir", "fleurir", "atterrir", "enrichir", "élargir",
  )

  private val etreMovementVerbs = setOf(
    "aller", "venir", "arriver", "partir", "entrer", "sortir", "monter", "descendre",
    "rester", "tomber", "naître", "mourir", "retourner", "devenir", "revenir",
    "parvenir", "intervenir", "survenir", "rentrer", "repartir", "ressortir", "remonter", "redescendre",
  )

  private val irregularSpecs: Map<String, IrregularSpec> = mapOf(
    "être" to IrregularSpec(
      present = listOf("suis", "es", "est", "sommes", "êtes", "sont"),
      imparfaitStem = "ét",
      futurStem = "ser",
      subjonctif = listOf("sois", "sois", "soit", "soyons", "soyez", "soient"),
      imperatif = listOf("sois", "soyons", "soyez"),
      presentParticiple = "étant",
      pastParticiple = "été",
    ),
    "avoir" to IrregularSpec(
      present = listOf("ai", "as", "a", "avons", "avez", "ont"),
      imparfaitStem = "av",
      futurStem = "aur",
      subjonctif = listOf("aie", "aies", "ait", "ayons", "ayez", "aient"),
      imperatif = listOf("aie", "ayons", "ayez"),
      presentParticiple = "ayant",
      pastParticiple = "eu",
    ),
    "aller" to IrregularSpec(
      present = listOf("vais", "vas", "va", "allons", "allez", "vont"),
      imparfaitStem = "all",
      futurStem = "ir",
      subjonctif = listOf("aille", "ailles", "aille", "allions", "alliez", "aillent"),
      imperatif = listOf("va", "allons", "allez"),
      presentParticiple = "allant",
      pastParticiple = "allé",
      auxiliary = Auxiliary.ETRE,
    ),
    "faire" to IrregularSpec(
      present = listOf("fais", "fais", "fait", "faisons", "faites", "font"),
      imparfaitStem = "fais",
      futurStem = "fer",
      subjonctif = listOf("fasse", "fasses", "fasse", "fassions", "fassiez", "fassent"),
      imperatif = listOf("fais", "faisons", "faites"),
      presentParticiple = "faisant",
      pastParticiple = "fait",
    ),
    "pouvoir" to IrregularSpec(
      present = listOf("peux", "peux", "peut", "pouvons", "pouvez", "peuvent"),
      imparfaitStem = "pouv",
      futurStem = "pourr",
      subjonctif = listOf("puisse", "puisses", "puisse", "puissions", "puissiez", "puissent"),
      imperatif = null,
      presentParticiple = "pouvant",
      pastParticiple = "pu",
    ),
    "vouloir" to IrregularSpec(
      present = listOf("veux", "veux", "veut", "voulons", "voulez", "veulent"),
      imparfaitStem = "voul",
      futurStem = "voudr",
      subjonctif = listOf("veuille", "veuilles", "veuille", "voulions", "vouliez", "veuillent"),
      imperatif = listOf("veuille", "veuillons", "veuillez"),
      presentParticiple = "voulant",
      pastParticiple = "voulu",
    ),
    "devoir" to IrregularSpec(
      present = listOf("dois", "dois", "doit", "devons", "devez", "doivent"),
      imparfaitStem = "dev",
      futurStem = "devr",
      subjonctif = listOf("doive", "doives", "doive", "devions", "deviez", "doivent"),
      imperatif = listOf("dois", "devons", "devez"),
      presentParticiple = "devant",
      pastParticiple = "dû",
    ),
    "savoir" to IrregularSpec(
      present = listOf("sais", "sais", "sait", "savons", "savez", "savent"),
      imparfaitStem = "sav",
      futurStem = "saur",
      subjonctif = listOf("sache", "saches", "sache", "sachions", "sachiez", "sachent"),
      imperatif = listOf("sache", "sachons", "sachez"),
      presentParticiple = "sachant",
      pastParticiple = "su",
    ),
    "voir" to IrregularSpec(
      present = listOf("vois", "vois", "voit", "voyons", "voyez", "voient"),
      imparfaitStem = "voy",
      futurStem = "verr",
      subjonctif = listOf("voie", "voies", "voie", "voyions", "voyiez", "voient"),
      imperatif = listOf("vois", "voyons", "voyez"),
      presentParticiple = "voyant",
      pastParticiple = "vu",
    ),
    "recevoir" to IrregularSpec(
      present = listOf("reçois", "reçois", "reçoit", "recevons", "recevez", "reçoivent"),
      imparfaitStem = "recev",
      futurStem = "recevr",
      subjonctif = listOf("reçoive", "reçoives", "reçoive", "recevions", "receviez", "reçoivent"),
      imperatif = listOf("reçois", "recevons", "recevez"),
      presentParticiple = "recevant",
      pastParticiple = "reçu",
    ),
    "falloir" to IrregularSpec(
      present = listOf("", "", "faut", "", "", ""),
      imparfaitStem = "fall",
      futurStem = "faudr",
      subjonctif = listOf("", "", "faille", "", "", ""),
      imperatif = null,
      presentParticiple = "fallant",
      pastParticiple = "fallu",
      isImpersonalOnly = true,
    ),
    "pleuvoir" to IrregularSpec(
      present = listOf("", "", "pleut", "", "", ""),
      imparfaitStem = "pleuv",
      futurStem = "pleuvr",
      subjonctif = listOf("", "", "pleuve", "", "", ""),
      imperatif = null,
      presentParticiple = "pleuvant",
      pastParticiple = "plu",
      isImpersonalOnly = true,
    ),
    "valoir" to IrregularSpec(
      present = listOf("vaux", "vaux", "vaut", "valons", "valez", "valent"),
      imparfaitStem = "val",
      futurStem = "vaudr",
      subjonctif = listOf("vaille", "vailles", "vaille", "valions", "valiez", "vaillent"),
      imperatif = listOf("vaux", "valons", "valez"),
      presentParticiple = "valant",
      pastParticiple = "valu",
    ),
    "asseoir" to IrregularSpec(
      present = listOf("assieds", "assieds", "assied", "asseyons", "asseyez", "asseyent"),
      imparfaitStem = "assey",
      futurStem = "assiér",
      subjonctif = listOf("asseye", "asseyes", "asseye", "asseyions", "asseyiez", "asseyent"),
      imperatif = listOf("assieds", "asseyons", "asseyez"),
      presentParticiple = "asseyant",
      pastParticiple = "assis",
    ),
    "venir" to IrregularSpec(
      present = listOf("viens", "viens", "vient", "venons", "venez", "viennent"),
      imparfaitStem = "ven",
      futurStem = "viendr",
      subjonctif = listOf("vienne", "viennes", "vienne", "venions", "veniez", "viennent"),
      imperatif = listOf("viens", "venons", "venez"),
      presentParticiple = "venant",
      pastParticiple = "venu",
      auxiliary = Auxiliary.ETRE,
    ),
    "tenir" to IrregularSpec(
      present = listOf("tiens", "tiens", "tient", "tenons", "tenez", "tiennent"),
      imparfaitStem = "ten",
      futurStem = "tiendr",
      subjonctif = listOf("tienne", "tiennes", "tienne", "tenions", "teniez", "tiennent"),
      imperatif = listOf("tiens", "tenons", "tenez"),
      presentParticiple = "tenant",
      pastParticiple = "tenu",
    ),
    "prendre" to IrregularSpec(
      present = listOf("prends", "prends", "prend", "prenons", "prenez", "prennent"),
      imparfaitStem = "pren",
      futurStem = "prendr",
      subjonctif = listOf("prenne", "prennes", "prenne", "prenions", "preniez", "prennent"),
      imperatif = listOf("prends", "prenons", "prenez"),
      presentParticiple = "prenant",
      pastParticiple = "pris",
    ),
    "mettre" to IrregularSpec(
      present = listOf("mets", "mets", "met", "mettons", "mettez", "mettent"),
      imparfaitStem = "mett",
      futurStem = "mettr",
      subjonctif = listOf("mette", "mettes", "mette", "mettions", "mettiez", "mettent"),
      imperatif = listOf("mets", "mettons", "mettez"),
      presentParticiple = "mettant",
      pastParticiple = "mis",
    ),
    "dire" to IrregularSpec(
      present = listOf("dis", "dis", "dit", "disons", "dites", "disent"),
      imparfaitStem = "dis",
      futurStem = "dir",
      subjonctif = listOf("dise", "dises", "dise", "disions", "disiez", "disent"),
      imperatif = listOf("dis", "disons", "dites"),
      presentParticiple = "disant",
      pastParticiple = "dit",
    ),
    "lire" to IrregularSpec(
      present = listOf("lis", "lis", "lit", "lisons", "lisez", "lisent"),
      imparfaitStem = "lis",
      futurStem = "lir",
      subjonctif = listOf("lise", "lises", "lise", "lisions", "lisiez", "lisent"),
      imperatif = listOf("lis", "lisons", "lisez"),
      presentParticiple = "lisant",
      pastParticiple = "lu",
    ),
    "écrire" to IrregularSpec(
      present = listOf("écris", "écris", "écrit", "écrivons", "écrivez", "écrivent"),
      imparfaitStem = "écriv",
      futurStem = "écrir",
      subjonctif = listOf("écrive", "écrives", "écrive", "écrivions", "écriviez", "écrivent"),
      imperatif = listOf("écris", "écrivons", "écrivez"),
      presentParticiple = "écrivant",
      pastParticiple = "écrit",
    ),
    "boire" to IrregularSpec(
      present = listOf("bois", "bois", "boit", "buvons", "buvez", "boivent"),
      imparfaitStem = "buv",
      futurStem = "boir",
      subjonctif = listOf("boive", "boives", "boive", "buvions", "buviez", "boivent"),
      imperatif = listOf("bois", "buvons", "buvez"),
      presentParticiple = "buvant",
      pastParticiple = "bu",
    ),
    "dormir" to IrregularSpec(
      present = listOf("dors", "dors", "dort", "dormons", "dormez", "dorment"),
      imparfaitStem = "dorm",
      futurStem = "dormir",
      presentParticiple = "dormant",
      pastParticiple = "dormi",
    ),
    "partir" to IrregularSpec(
      present = listOf("pars", "pars", "part", "partons", "partez", "partent"),
      imparfaitStem = "part",
      futurStem = "partir",
      presentParticiple = "partant",
      pastParticiple = "parti",
      auxiliary = Auxiliary.ETRE,
    ),
    "sortir" to IrregularSpec(
      present = listOf("sors", "sors", "sort", "sortons", "sortez", "sortent"),
      imparfaitStem = "sort",
      futurStem = "sortir",
      presentParticiple = "sortant",
      pastParticiple = "sorti",
      auxiliary = Auxiliary.ETRE,
    ),
    "servir" to IrregularSpec(
      present = listOf("sers", "sers", "sert", "servons", "servez", "servent"),
      imparfaitStem = "serv",
      futurStem = "servir",
      presentParticiple = "servant",
      pastParticiple = "servi",
    ),
    "sentir" to IrregularSpec(
      present = listOf("sens", "sens", "sent", "sentons", "sentez", "sentent"),
      imparfaitStem = "sent",
      futurStem = "sentir",
      presentParticiple = "sentant",
      pastParticiple = "senti",
    ),
    "mentir" to IrregularSpec(
      present = listOf("mens", "mens", "ment", "mentons", "mentez", "mentent"),
      imparfaitStem = "ment",
      futurStem = "mentir",
      presentParticiple = "mentant",
      pastParticiple = "menti",
    ),
    "ouvrir" to IrregularSpec(
      present = listOf("ouvre", "ouvres", "ouvre", "ouvrons", "ouvrez", "ouvrent"),
      imparfaitStem = "ouvr",
      futurStem = "ouvrir",
      presentParticiple = "ouvrant",
      pastParticiple = "ouvert",
    ),
    "offrir" to IrregularSpec(
      present = listOf("offre", "offres", "offre", "offrons", "offrez", "offrent"),
      imparfaitStem = "offr",
      futurStem = "offrir",
      presentParticiple = "offrant",
      pastParticiple = "offert",
    ),
    "courir" to IrregularSpec(
      present = listOf("cours", "cours", "court", "courons", "courez", "courent"),
      imparfaitStem = "cour",
      futurStem = "courr",
      presentParticiple = "courant",
      pastParticiple = "couru",
    ),
    "mourir" to IrregularSpec(
      present = listOf("meurs", "meurs", "meurt", "mourons", "mourez", "meurent"),
      imparfaitStem = "mour",
      futurStem = "mourr",
      subjonctif = listOf("meure", "meures", "meure", "mourions", "mouriez", "meurent"),
      presentParticiple = "mourant",
      pastParticiple = "mort",
      auxiliary = Auxiliary.ETRE,
    ),
    "naître" to IrregularSpec(
      present = listOf("nais", "nais", "naît", "naissons", "naissez", "naissent"),
      imparfaitStem = "naiss",
      futurStem = "naîtr",
      presentParticiple = "naissant",
      pastParticiple = "né",
      auxiliary = Auxiliary.ETRE,
    ),
    "connaître" to IrregularSpec(
      present = listOf("connais", "connais", "connaît", "connaissons", "connaissez", "connaissent"),
      imparfaitStem = "connaiss",
      futurStem = "connaîtr",
      presentParticiple = "connaissant",
      pastParticiple = "connu",
    ),
    "croire" to IrregularSpec(
      present = listOf("crois", "crois", "croit", "croyons", "croyez", "croient"),
      imparfaitStem = "croy",
      futurStem = "croir",
      subjonctif = listOf("croie", "croies", "croie", "croyions", "croyiez", "croient"),
      presentParticiple = "croyant",
      pastParticiple = "cru",
    ),
    "vivre" to IrregularSpec(
      present = listOf("vis", "vis", "vit", "vivons", "vivez", "vivent"),
      imparfaitStem = "viv",
      futurStem = "vivr",
      presentParticiple = "vivant",
      pastParticiple = "vécu",
    ),
    "suivre" to IrregularSpec(
      present = listOf("suis", "suis", "suit", "suivons", "suivez", "suivent"),
      imparfaitStem = "suiv",
      futurStem = "suivr",
      presentParticiple = "suivant",
      pastParticiple = "suivi",
    ),
    "rire" to IrregularSpec(
      present = listOf("ris", "ris", "rit", "rions", "riez", "rient"),
      imparfaitStem = "ri",
      futurStem = "rir",
      presentParticiple = "riant",
      pastParticiple = "ri",
    ),
    "plaire" to IrregularSpec(
      present = listOf("plais", "plais", "plaît", "plaisons", "plaisez", "plaisent"),
      imparfaitStem = "plais",
      futurStem = "plair",
      presentParticiple = "plaisant",
      pastParticiple = "plu",
    ),
    "envoyer" to IrregularSpec(
      present = listOf("envoie", "envoies", "envoie", "envoyons", "envoyez", "envoient"),
      imparfaitStem = "envoy",
      futurStem = "enverr",
      subjonctif = listOf("envoie", "envoies", "envoie", "envoyions", "envoyiez", "envoient"),
      presentParticiple = "envoyant",
      pastParticiple = "envoyé",
      group = VerbGroup.GROUP_1,
    ),
  )

  private val compoundTemplates: List<Pair<String, String>> = listOf(
    "prendre" to "prendre",
    "mettre" to "mettre",
    "venir" to "venir",
    "tenir" to "tenir",
    "écrire" to "écrire",
    "dire" to "dire",
    "lire" to "lire",
    "faire" to "faire",
    "voir" to "voir",
    "ouvrir" to "ouvrir",
    "couvrir" to "ouvrir",
    "offrir" to "offrir",
    "souffrir" to "offrir",
    "courir" to "courir",
    "partir" to "partir",
    "sortir" to "sortir",
    "dormir" to "dormir",
    "servir" to "servir",
    "sentir" to "sentir",
    "mentir" to "mentir",
    "naître" to "naître",
    "connaître" to "connaître",
    "paraître" to "connaître",
    "suivre" to "suivre",
    "vivre" to "vivre",
    "rire" to "rire",
    "plaire" to "plaire",
    "envoyer" to "envoyer",
    "recevoir" to "recevoir",
    "cevoir" to "recevoir",
  )

  fun conjugate(
    rawInput: String,
    forceReflexive: Boolean? = null,
  ): ConjugationLookupResult {
    val trimmed = rawInput.trim().lowercase().replace("’", "'")
    if (trimmed.isEmpty()) {
      return ConjugationLookupResult.NotFound(trimmed, FrenchVerbLexicon.searchSuggestions(""))
    }

    val inputHasReflexive = trimmed.startsWith("se ") || trimmed.startsWith("s'")
    val strippedInput = when {
      trimmed.startsWith("se ") -> trimmed.removePrefix("se ").trim()
      trimmed.startsWith("s'") -> trimmed.removePrefix("s'").trim()
      else -> trimmed
    }

    val lexiconMatch = FrenchVerbLexicon.findExactOrAccentFolded(trimmed)
      ?: FrenchVerbLexicon.findExactOrAccentFolded(strippedInput)

    val resolvedBaseInfinitive: String = when {
      lexiconMatch != null -> {
        lexiconMatch.infinitive.removePrefix("se ").removePrefix("s'").trim()
      }
      isValidFrenchInfinitive(strippedInput) -> strippedInput
      else -> {
        return ConjugationLookupResult.NotFound(
          query = rawInput.trim(),
          suggestions = FrenchVerbLexicon.searchSuggestions(rawInput),
        )
      }
    }

    val isReflexive = forceReflexive ?: (inputHasReflexive || (lexiconMatch?.defaultReflexive == true))
    val spec = resolveSpec(resolvedBaseInfinitive)
    val baseAux = lexiconMatch?.auxiliary ?: spec?.auxiliary ?: if (resolvedBaseInfinitive in etreMovementVerbs) Auxiliary.ETRE else Auxiliary.AVOIR
    val effectiveAux = if (isReflexive) Auxiliary.ETRE else baseAux
    val isImpersonal = lexiconMatch?.isImpersonalOnly ?: spec?.isImpersonalOnly ?: false
    val group = lexiconMatch?.group ?: spec?.group ?: inferVerbGroup(resolvedBaseInfinitive)

    val displayInfinitive = if (isReflexive) formatReflexiveInfinitive(resolvedBaseInfinitive) else resolvedBaseInfinitive

    val presentForms = buildPresentForms(resolvedBaseInfinitive, group, spec)
    val imparfaitStem = spec?.imparfaitStem ?: deriveImparfaitStem(resolvedBaseInfinitive, group, presentForms)
    val futurStem = spec?.futurStem ?: deriveFuturStem(resolvedBaseInfinitive, group)
    val presentParticiple = spec?.presentParticiple ?: "${imparfaitStem}ant"
    val pastParticiple = spec?.pastParticiple ?: derivePastParticiple(resolvedBaseInfinitive, group)
    val subjonctifForms = spec?.subjonctif ?: deriveSubjonctifForms(resolvedBaseInfinitive, group, presentForms, imparfaitStem)
    val imperatifForms = if (isImpersonal) null else (spec?.imperatif ?: deriveImperatifForms(resolvedBaseInfinitive, group, presentForms))

    val tenses = linkedMapOf<FrenchTense, List<ConjugationRow>>()

    tenses[FrenchTense.PRESENT] = buildSimpleTenseRows(
      forms = presentForms,
      endingsHint = { idx, form -> inferEndingForSimple(form, presentForms, idx, FrenchTense.PRESENT, group) },
      isReflexive = isReflexive,
      isSubjunctive = false,
      isImpersonalOnly = isImpersonal,
    )

    tenses[FrenchTense.PASSE_COMPOSE] = buildCompoundTenseRows(
      aux = effectiveAux,
      auxForms = if (effectiveAux == Auxiliary.ETRE) listOf("suis", "es", "est", "sommes", "êtes", "sont") else listOf("ai", "as", "a", "avons", "avez", "ont"),
      pastParticiple = pastParticiple,
      isReflexive = isReflexive,
      isImpersonalOnly = isImpersonal,
    )

    val imparfaitEndings = listOf("ais", "ais", "ait", "ions", "iez", "aient")
    val imparfaitForms = imparfaitEndings.mapIndexed { idx, end ->
      if (isImpersonal && idx != 2) "" else applyBeforeAO(imparfaitStem, end) + end
    }
    tenses[FrenchTense.IMPARFAIT] = buildSimpleTenseRows(
      forms = imparfaitForms,
      endingsHint = { idx, _ -> imparfaitEndings[idx] },
      isReflexive = isReflexive,
      isSubjunctive = false,
      isImpersonalOnly = isImpersonal,
    )

    val futurEndings = listOf("ai", "as", "a", "ons", "ez", "ont")
    val futurForms = futurEndings.mapIndexed { idx, end ->
      if (isImpersonal && idx != 2) "" else futurStem + end
    }
    tenses[FrenchTense.FUTUR_SIMPLE] = buildSimpleTenseRows(
      forms = futurForms,
      endingsHint = { idx, _ -> futurEndings[idx] },
      isReflexive = isReflexive,
      isSubjunctive = false,
      isImpersonalOnly = isImpersonal,
    )

    val condEndings = listOf("ais", "ais", "ait", "ions", "iez", "aient")
    val condForms = condEndings.mapIndexed { idx, end ->
      if (isImpersonal && idx != 2) "" else futurStem + end
    }
    tenses[FrenchTense.CONDITIONNEL] = buildSimpleTenseRows(
      forms = condForms,
      endingsHint = { idx, _ -> condEndings[idx] },
      isReflexive = isReflexive,
      isSubjunctive = false,
      isImpersonalOnly = isImpersonal,
    )

    val subjEndings = listOf("e", "es", "e", "ions", "iez", "ent")
    tenses[FrenchTense.SUBJONCTIF] = buildSimpleTenseRows(
      forms = subjonctifForms,
      endingsHint = { idx, form ->
        if (spec?.subjonctif != null) inferSubjunctiveEnding(form, idx) else subjEndings[idx]
      },
      isReflexive = isReflexive,
      isSubjunctive = true,
      isImpersonalOnly = isImpersonal,
    )

    tenses[FrenchTense.PLUS_QUE_PARFAIT] = buildCompoundTenseRows(
      aux = effectiveAux,
      auxForms = if (effectiveAux == Auxiliary.ETRE) listOf("étais", "étais", "était", "étions", "étiez", "étaient") else listOf("avais", "avais", "avait", "avions", "aviez", "avaient"),
      pastParticiple = pastParticiple,
      isReflexive = isReflexive,
      isImpersonalOnly = isImpersonal,
    )

    if (imperatifForms != null) {
      tenses[FrenchTense.IMPERATIF] = buildImperativeRows(imperatifForms, isReflexive, group)
    }

    val gerund = if (isReflexive) {
      val refl = if (startsWithElidableVowel(presentParticiple)) "s'" else "se "
      "en $refl$presentParticiple"
    } else {
      "en $presentParticiple"
    }

    val translation = lexiconMatch?.english ?: fallbackGroupMeaning(group)
    val tip = lexiconMatch?.learnerTip?.takeIf { it.isNotBlank() } ?: buildFallbackTip(resolvedBaseInfinitive, group, effectiveAux, isReflexive)
    val exFr = lexiconMatch?.exampleFrench?.takeIf { it.isNotBlank() } ?: buildFallbackExample(displayInfinitive, presentForms, isReflexive, isImpersonal)
    val exEn = lexiconMatch?.exampleEnglish?.takeIf { it.isNotBlank() } ?: "Example using $displayInfinitive in the present tense."

    return ConjugationLookupResult.Success(
      ConjugatedVerb(
        infinitive = resolvedBaseInfinitive,
        displayInfinitive = displayInfinitive,
        englishTranslation = translation,
        group = group,
        auxiliary = effectiveAux,
        isReflexive = isReflexive,
        canToggleReflexive = !isImpersonal,
        isImpersonalOnly = isImpersonal,
        presentParticiple = if (isReflexive) formatReflexiveParticiple(presentParticiple) else presentParticiple,
        pastParticiple = pastParticiple,
        gerund = gerund,
        learnerTip = tip,
        exampleFrench = exFr,
        exampleEnglish = exEn,
        tenses = tenses,
        isFromLexicon = lexiconMatch != null,
      ),
    )
  }

  private fun isValidFrenchInfinitive(word: String): Boolean {
    if (word.length < 3) return false
    if (!word.all { it.isLetter() || it == '-' || it == '\'' }) return false
    return word.endsWith("er") || word.endsWith("ir") || word.endsWith("re") || word.endsWith("oir")
  }

  private fun inferVerbGroup(infinitive: String): VerbGroup = when {
    infinitive == "aller" -> VerbGroup.GROUP_3
    infinitive.endsWith("er") -> VerbGroup.GROUP_1
    infinitive in regularGroup2Ir -> VerbGroup.GROUP_2
    infinitive.endsWith("ir") -> {
      // Heuristic: most non-irregular -ir verbs ending in -ir are 2nd group unless matched to irregular spec
      VerbGroup.GROUP_2
    }
    else -> VerbGroup.GROUP_3
  }

  private fun resolveSpec(infinitive: String): IrregularSpec? {
    irregularSpecs[infinitive]?.let { return it }

    // Check -uire verbs (conduire, traduire, produire, construire, détruire, instruire)
    if (infinitive.endsWith("uire") && infinitive != "luire" && infinitive != "nuire") {
      val root = infinitive.removeSuffix("re")
      return IrregularSpec(
        present = listOf("${root}s", "${root}s", "${root}t", "${root}sons", "${root}sez", "${root}sent"),
        imparfaitStem = "${root}s",
        futurStem = "${root}r",
        presentParticiple = "${root}sant",
        pastParticiple = "${root}t",
      )
    }

    // Check -aindre / -eindre / -oindre (craindre, peindre, éteindre, joindre)
    if (infinitive.endsWith("aindre") || infinitive.endsWith("eindre") || infinitive.endsWith("oindre")) {
      val root = infinitive.removeSuffix("dre")
      val gnStem = root.dropLast(1) + "gn"
      return IrregularSpec(
        present = listOf("${root}s", "${root}s", "${root}t", "${gnStem}ons", "${gnStem}ez", "${gnStem}ent"),
        imparfaitStem = gnStem,
        futurStem = infinitive.removeSuffix("e"),
        presentParticiple = "${gnStem}ant",
        pastParticiple = "${root}t",
      )
    }

    // Check prefixed compounds (e.g. comprendre -> prendre, devenir -> venir, apercevoir -> recevoir)
    for ((suffix, baseName) in compoundTemplates) {
      if (infinitive.endsWith(suffix) && infinitive.length > suffix.length) {
        val prefix = infinitive.removeSuffix(suffix)
        val baseSpec = irregularSpecs[baseName] ?: continue
        // Avoid false match on e.g. "finir" ending in "ir" — our templates are full roots like "venir", "prendre"
        val customAux = if (infinitive in etreMovementVerbs) Auxiliary.ETRE else Auxiliary.AVOIR
        val adjustedPresent = baseSpec.present.map { if (it.isEmpty()) "" else prefix + it }
        val adjustedSubj = baseSpec.subjonctif?.map { if (it.isEmpty()) "" else prefix + it }
        val adjustedImp = baseSpec.imperatif?.map { prefix + it }
        // Handle "cevoir" vs "recevoir": baseName "recevoir" starts with "re", template "cevoir" starts with "cevoir"
        if (suffix == "cevoir") {
          val p = infinitive.removeSuffix("cevoir")
          return IrregularSpec(
            present = listOf("${p}çois", "${p}çois", "${p}çoit", "${p}cevons", "${p}cevez", "${p}çoivent"),
            imparfaitStem = "${p}cev",
            futurStem = "${p}cevr",
            subjonctif = listOf("${p}çoive", "${p}çoives", "${p}çoive", "${p}cevions", "${p}ceviez", "${p}çoivent"),
            imperatif = listOf("${p}çois", "${p}cevons", "${p}cevez"),
            presentParticiple = "${p}cevant",
            pastParticiple = "${p}çu",
          )
        }
        return baseSpec.copy(
          present = adjustedPresent,
          imparfaitStem = baseSpec.imparfaitStem?.let { prefix + it },
          futurStem = prefix + baseSpec.futurStem,
          subjonctif = adjustedSubj,
          imperatif = adjustedImp,
          presentParticiple = prefix + baseSpec.presentParticiple,
          pastParticiple = prefix + baseSpec.pastParticiple,
          auxiliary = customAux,
        )
      }
    }

    return null
  }

  private fun buildPresentForms(
    infinitive: String,
    group: VerbGroup,
    spec: IrregularSpec?,
  ): List<String> {
    if (spec != null) return spec.present

    return when (group) {
      VerbGroup.GROUP_1 -> {
        val baseStem = infinitive.removeSuffix("er")
        val endings = listOf("e", "es", "e", "ons", "ez", "ent")
        endings.mapIndexed { idx, ending ->
          val isSilentEnding = idx in listOf(0, 1, 2, 5)
          val stem = if (isSilentEnding) {
            applySilentEStemChange(infinitive, baseStem)
          } else {
            applyBeforeAO(baseStem, ending)
          }
          stem + ending
        }
      }

      VerbGroup.GROUP_2 -> {
        val stem = infinitive.removeSuffix("ir")
        listOf("${stem}is", "${stem}is", "${stem}it", "${stem}issons", "${stem}issez", "${stem}issent")
      }

      VerbGroup.GROUP_3 -> {
        if (infinitive.endsWith("re")) {
          val stem = infinitive.removeSuffix("re")
          val thirdSg = if (stem.endsWith("d") || stem.endsWith("t")) stem else "${stem}t"
          listOf("${stem}s", "${stem}s", thirdSg, "${stem}ons", "${stem}ez", "${stem}ent")
        } else {
          val stem = infinitive.removeSuffix("ir")
          listOf("${stem}s", "${stem}s", "${stem}t", "${stem}ons", "${stem}ez", "${stem}ent")
        }
      }
    }
  }

  private fun deriveImparfaitStem(
    infinitive: String,
    group: VerbGroup,
    presentForms: List<String>,
  ): String {
    if (group == VerbGroup.GROUP_1) return infinitive.removeSuffix("er")
    val nousForm = presentForms.getOrNull(3).orEmpty()
    return if (nousForm.endsWith("ons")) nousForm.removeSuffix("ons") else infinitive.dropLast(2)
  }

  private fun deriveFuturStem(infinitive: String, group: VerbGroup): String {
    if (group == VerbGroup.GROUP_1) {
      val baseStem = infinitive.removeSuffix("er")
      val stemForFuture = when {
        baseStem.endsWith("y") && !baseStem.endsWith("ay") -> baseStem.dropLast(1) + "i"
        baseStem.endsWith("ay") -> baseStem.dropLast(1) + "i"
        infinitive in doubleConsonantElerEter -> baseStem + baseStem.last()
        hasEInPenultimateSyllable(baseStem) -> replaceLastEWithGrave(baseStem)
        else -> baseStem // note: é_er keeps é in future!
      }
      return "${stemForFuture}er"
    }
    return if (infinitive.endsWith("e")) infinitive.dropLast(1) else infinitive
  }

  private fun derivePastParticiple(infinitive: String, group: VerbGroup): String = when (group) {
    VerbGroup.GROUP_1 -> infinitive.removeSuffix("er") + "é"
    VerbGroup.GROUP_2 -> infinitive.removeSuffix("ir") + "i"
    VerbGroup.GROUP_3 -> when {
      infinitive.endsWith("re") -> infinitive.removeSuffix("re") + "u"
      infinitive.endsWith("ir") -> infinitive.removeSuffix("ir") + "i"
      else -> infinitive.dropLast(2) + "u"
    }
  }

  private fun deriveSubjonctifForms(
    infinitive: String,
    group: VerbGroup,
    presentForms: List<String>,
    imparfaitStem: String,
  ): List<String> {
    val ilsForm = presentForms[5]
    val singularPlural3Stem = if (ilsForm.endsWith("ent")) ilsForm.removeSuffix("ent") else imparfaitStem
    val nousVousStem = imparfaitStem
    return listOf(
      "${singularPlural3Stem}e",
      "${singularPlural3Stem}es",
      "${singularPlural3Stem}e",
      "${applyBeforeAO(nousVousStem, "ions")}ions",
      "${applyBeforeAO(nousVousStem, "iez")}iez",
      "${singularPlural3Stem}ent",
    )
  }

  private fun deriveImperatifForms(
    infinitive: String,
    group: VerbGroup,
    presentForms: List<String>,
  ): List<String> {
    val tuForm = presentForms[1]
    val impTu = if (group == VerbGroup.GROUP_1 && tuForm.endsWith("es")) {
      tuForm.dropLast(1)
    } else {
      tuForm
    }
    return listOf(impTu, presentForms[3], presentForms[4])
  }

  private fun applySilentEStemChange(infinitive: String, stem: String): String {
    return when {
      stem.endsWith("y") -> stem.dropLast(1) + "i"
      infinitive in doubleConsonantElerEter -> stem + stem.last()
      hasEInPenultimateSyllable(stem) -> replaceLastEWithGrave(stem)
      hasAcuteEInPenultimateSyllable(stem) -> replaceLastAcuteEWithGrave(stem)
      else -> stem
    }
  }

  private fun applyBeforeAO(stem: String, ending: String): String {
    val first = ending.firstOrNull() ?: return stem
    if (first == 'a' || first == 'o') {
      if (stem.endsWith("c")) return stem.dropLast(1) + "ç"
      if (stem.endsWith("g")) return stem + "e"
    }
    return stem
  }

  private fun hasEInPenultimateSyllable(stem: String): Boolean {
    // e.g. lev(er), men(er), achet(er), gel(er), pes(er), sem(er), promen(er)
    if (stem.length < 2) return false
    val vowels = setOf('a', 'e', 'i', 'o', 'u', 'y', 'é', 'è', 'ê', 'à', 'î', 'ô', 'ù', 'û')
    var i = stem.length - 1
    while (i >= 0 && stem[i] !in vowels) i--
    if (i < 0) return false
    return stem[i] == 'e' && i < stem.length - 1
  }

  private fun replaceLastEWithGrave(stem: String): String {
    val idx = stem.lastIndexOf('e')
    return if (idx >= 0) stem.substring(0, idx) + 'è' + stem.substring(idx + 1) else stem
  }

  private fun hasAcuteEInPenultimateSyllable(stem: String): Boolean {
    if (stem.length < 2) return false
    val vowels = setOf('a', 'e', 'i', 'o', 'u', 'y', 'é', 'è', 'ê', 'à', 'î', 'ô', 'ù', 'û')
    var i = stem.length - 1
    while (i >= 0 && stem[i] !in vowels) i--
    if (i < 0) return false
    return stem[i] == 'é' && i < stem.length - 1
  }

  private fun replaceLastAcuteEWithGrave(stem: String): String {
    val idx = stem.lastIndexOf('é')
    return if (idx >= 0) stem.substring(0, idx) + 'è' + stem.substring(idx + 1) else stem
  }

  private fun buildSimpleTenseRows(
    forms: List<String>,
    endingsHint: (Int, String) -> String,
    isReflexive: Boolean,
    isSubjunctive: Boolean,
    isImpersonalOnly: Boolean,
  ): List<ConjugationRow> {
    return (0..5).mapNotNull { idx ->
      if (isImpersonalOnly && idx != 2) return@mapNotNull null
      val form = forms[idx]
      val ending = endingsHint(idx, form)
      val stem = if (ending.isNotEmpty() && form.endsWith(ending)) {
        form.removeSuffix(ending)
      } else {
        form
      }
      val rawSubj = subjectPronouns[idx]
      val rawRefl = if (isReflexive) reflexivePronouns[idx] else ""

      val affPrefix = formatPronounPrefix(
        personIndex = idx,
        subject = rawSubj,
        reflexive = rawRefl,
        nextWord = form,
        isSubjunctive = isSubjunctive,
        isNegative = false,
      )
      val negPrefix = formatPronounPrefix(
        personIndex = idx,
        subject = rawSubj,
        reflexive = rawRefl,
        nextWord = form,
        isSubjunctive = isSubjunctive,
        isNegative = true,
      )

      val fullAff = "$affPrefix$form"
      val fullNeg = "$negPrefix$form pas"

      ConjugationRow(
        personIndex = idx,
        subjectPronoun = rawSubj,
        reflexivePronoun = rawRefl,
        auxiliaryForm = "",
        stem = stem,
        ending = ending,
        agreementSuffix = "",
        fullAffirmative = fullAff,
        fullNegative = fullNeg,
        affirmativeStemPart = "$affPrefix$stem",
        affirmativeEndingPart = ending,
      )
    }
  }

  private fun buildCompoundTenseRows(
    aux: Auxiliary,
    auxForms: List<String>,
    pastParticiple: String,
    isReflexive: Boolean,
    isImpersonalOnly: Boolean,
  ): List<ConjugationRow> {
    return (0..5).mapNotNull { idx ->
      if (isImpersonalOnly && idx != 2) return@mapNotNull null
      val auxForm = auxForms[idx]
      val agreement = if (aux == Auxiliary.ETRE) {
        when (idx) {
          0, 1 -> "(e)"
          2 -> "(e)"
          3, 4 -> "(e)s"
          5 -> "(e)s"
          else -> ""
        }
      } else {
        ""
      }
      val rawSubj = subjectPronouns[idx]
      val rawRefl = if (isReflexive) reflexivePronouns[idx] else ""
      val affPrefix = formatPronounPrefix(
        personIndex = idx,
        subject = rawSubj,
        reflexive = rawRefl,
        nextWord = auxForm,
        isSubjunctive = false,
        isNegative = false,
      )
      val negPrefix = formatPronounPrefix(
        personIndex = idx,
        subject = rawSubj,
        reflexive = rawRefl,
        nextWord = auxForm,
        isSubjunctive = false,
        isNegative = true,
      )
      val fullAff = "$affPrefix$auxForm $pastParticiple$agreement"
      val fullNeg = "$negPrefix$auxForm pas $pastParticiple$agreement"
      ConjugationRow(
        personIndex = idx,
        subjectPronoun = rawSubj,
        reflexivePronoun = rawRefl,
        auxiliaryForm = auxForm,
        stem = pastParticiple,
        ending = agreement,
        agreementSuffix = agreement,
        fullAffirmative = fullAff,
        fullNegative = fullNeg,
        affirmativeStemPart = "$affPrefix$auxForm $pastParticiple",
        affirmativeEndingPart = agreement,
      )
    }
  }

  private fun buildImperativeRows(
    forms: List<String>,
    isReflexive: Boolean,
    group: VerbGroup,
  ): List<ConjugationRow> {
    val indices = listOf(1, 3, 4) // tu, nous, vous
    val affRefls = listOf("toi", "nous", "vous")
    val negRefls = listOf("te", "nous", "vous")
    return forms.mapIndexed { i, form ->
      val aff = if (isReflexive) "$form-${affRefls[i]}" else form
      val neg = if (isReflexive) {
        val refl = negRefls[i]
        if (i == 0 && startsWithElidableVowel(form)) "ne t'$form pas" else "ne $refl $form pas"
      } else {
        if (startsWithElidableVowel(form)) "n'$form pas" else "ne $form pas"
      }
      val ending = inferEndingForImperative(form, i, group)
      val stem = if (ending.isNotEmpty() && form.endsWith(ending)) form.removeSuffix(ending) else form
      ConjugationRow(
        personIndex = indices[i],
        subjectPronoun = "(${imperativePronouns[i]})",
        reflexivePronoun = if (isReflexive) affRefls[i] else "",
        auxiliaryForm = "",
        stem = stem,
        ending = if (isReflexive) "$ending-${affRefls[i]}" else ending,
        agreementSuffix = "",
        fullAffirmative = aff,
        fullNegative = neg,
        affirmativeStemPart = stem,
        affirmativeEndingPart = if (isReflexive) "$ending-${affRefls[i]}" else ending,
      )
    }
  }

  private fun formatPronounPrefix(
    personIndex: Int,
    subject: String,
    reflexive: String,
    nextWord: String,
    isSubjunctive: Boolean,
    isNegative: Boolean,
  ): String {
    val quePrefix = if (isSubjunctive) {
      if (personIndex == 2) "qu'" else "que "
    } else {
      ""
    }
    val subjStr = subject

    if (!isNegative) {
      return if (reflexive.isEmpty()) {
        if (personIndex == 0 && startsWithElidableVowel(nextWord)) {
          val q = if (isSubjunctive) "que " else ""
          "${q}j'"
        } else {
          "$quePrefix$subjStr "
        }
      } else {
        val elidedRefl = if (personIndex in listOf(0, 1, 2, 5) && startsWithElidableVowel(nextWord)) {
          "${reflexive.first()}'"
        } else {
          "$reflexive "
        }
        "$quePrefix$subjStr $elidedRefl"
      }
    } else {
      return if (reflexive.isEmpty()) {
        val ne = if (startsWithElidableVowel(nextWord)) "n'" else "ne "
        "$quePrefix$subjStr $ne"
      } else {
        val elidedRefl = if (personIndex in listOf(0, 1, 2, 5) && startsWithElidableVowel(nextWord)) {
          "${reflexive.first()}'"
        } else {
          "$reflexive "
        }
        "$quePrefix$subjStr ne $elidedRefl"
      }
    }
  }

  private fun startsWithElidableVowel(word: String): Boolean {
    val clean = word.lowercase().trim()
    if (clean.isEmpty()) return false
    if (clean in aspirateHVerbs || aspirateHVerbs.any { clean.startsWith(it.dropLast(2)) && it.startsWith("h") }) {
      // Check known aspirate h stems
      if (aspirateHVerbs.any { clean.startsWith(it.take(3)) }) return false
    }
    return clean.first() in setOf('a', 'e', 'i', 'o', 'u', 'y', 'é', 'è', 'ê', 'à', 'î', 'ô', 'ù', 'û', 'h')
  }

  private fun formatReflexiveInfinitive(base: String): String {
    return if (startsWithElidableVowel(base)) "s'$base" else "se $base"
  }

  private fun formatReflexiveParticiple(participle: String): String {
    return if (startsWithElidableVowel(participle)) "s'$participle" else "se $participle"
  }

  private fun inferEndingForSimple(
    form: String,
    allForms: List<String>,
    idx: Int,
    tense: FrenchTense,
    group: VerbGroup,
  ): String {
    if (form.isEmpty()) return ""
    if (tense == FrenchTense.PRESENT) {
      if (group == VerbGroup.GROUP_1) {
        val standard = listOf("e", "es", "e", "ons", "ez", "ent")[idx]
        if (form.endsWith(standard)) return standard
      }
      if (group == VerbGroup.GROUP_2) {
        val standard = listOf("is", "is", "it", "issons", "issez", "issent")[idx]
        if (form.endsWith(standard)) return standard
      }
      val commonEndings = listOf("ons", "ez", "ent", "es", "is", "it", "s", "t", "x", "e", "a", "ai", "as")
      for (end in commonEndings) {
        if (form.length > end.length && form.endsWith(end)) return end
      }
    }
    return ""
  }

  private fun inferSubjunctiveEnding(form: String, idx: Int): String {
    if (form.isEmpty()) return ""
    val ends = listOf("e", "es", "e", "ions", "iez", "ent")
    if (form.endsWith(ends[idx]) && form.length > ends[idx].length) return ends[idx]
    val fallbacks = listOf("ions", "iez", "ient", "ent", "es", "e", "t", "s")
    return fallbacks.firstOrNull { form.endsWith(it) && form.length > it.length } ?: ""
  }

  private fun inferEndingForImperative(form: String, idx: Int, group: VerbGroup): String {
    return when (idx) {
      0 -> when {
        group == VerbGroup.GROUP_1 && form.endsWith("e") -> "e"
        form.endsWith("s") -> "s"
        else -> ""
      }
      1 -> if (form.endsWith("ons")) "ons" else ""
      2 -> if (form.endsWith("ez")) "ez" else if (form.endsWith("tes")) "tes" else ""
      else -> ""
    }
  }

  private fun fallbackGroupMeaning(group: VerbGroup): String = when (group) {
    VerbGroup.GROUP_1 -> "Regular 1st-group French verb"
    VerbGroup.GROUP_2 -> "2nd-group French verb (-ir)"
    VerbGroup.GROUP_3 -> "3rd-group French verb"
  }

  private fun buildFallbackTip(
    infinitive: String,
    group: VerbGroup,
    aux: Auxiliary,
    isReflexive: Boolean,
  ): String {
    val auxNote = if (aux == Auxiliary.ETRE) {
      "Uses être in compound tenses (past participle agrees with the subject)."
    } else {
      "Uses avoir in compound tenses."
    }
    val reflNote = if (isReflexive) "Reflexive form includes me/te/se/nous/vous. " else ""
    return when (group) {
      VerbGroup.GROUP_1 -> "${reflNote}1st-group (-er) conjugation pattern. $auxNote"
      VerbGroup.GROUP_2 -> "${reflNote}2nd-group (-ir) verb taking -iss- in plural forms. $auxNote"
      VerbGroup.GROUP_3 -> "${reflNote}3rd-group verb ($infinitive). $auxNote"
    }
  }

  private fun buildFallbackExample(
    displayInfinitive: String,
    presentForms: List<String>,
    isReflexive: Boolean,
    isImpersonal: Boolean,
  ): String {
    if (isImpersonal) return "Il ${presentForms[2]} souvent aujourd'hui."
    val form = presentForms[0]
    return if (isReflexive) {
      val refl = if (startsWithElidableVowel(form)) "m'" else "me "
      "Je $refl$form régulièrement."
    } else {
      val subj = if (startsWithElidableVowel(form)) "J'" else "Je "
      "$subj$form facilement avec de la pratique."
    }
  }

  fun stripSubjunctiveQue(row: ConjugationRow, negative: Boolean): String {
    val text = if (negative) row.fullNegative else row.fullAffirmative
    return text.removePrefix("que ").removePrefix("qu'")
  }

  fun getShortPronoun(personIndex: Int): String = shortSubjectPronouns.getOrElse(personIndex) { "" }
}
