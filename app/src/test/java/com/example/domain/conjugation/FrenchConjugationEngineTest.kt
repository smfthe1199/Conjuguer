package com.example.domain.conjugation

import com.example.domain.model.Auxiliary
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.FrenchTense
import com.example.domain.model.VerbGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FrenchConjugationEngineTest {

  private fun conjugateSuccess(verb: String, forceReflexive: Boolean? = null) =
    (FrenchConjugationEngine.conjugate(verb, forceReflexive) as ConjugationLookupResult.Success).verb

  @Test
  fun `parler present and passe compose conjugate accurately`() {
    val parler = conjugateSuccess("parler")
    assertEquals(VerbGroup.GROUP_1, parler.group)
    assertEquals(Auxiliary.AVOIR, parler.auxiliary)

    val present = parler.tenses[FrenchTense.PRESENT]!!
    assertEquals(
      listOf(
        "je parle",
        "tu parles",
        "il / elle / on parle",
        "nous parlons",
        "vous parlez",
        "ils / elles parlent",
      ),
      present.map { it.fullAffirmative },
    )
    assertEquals("je ne parle pas", present[0].fullNegative)

    val passeCompose = parler.tenses[FrenchTense.PASSE_COMPOSE]!!
    assertEquals("j'ai parlé", passeCompose[0].fullAffirmative)
    assertEquals("je n'ai pas parlé", passeCompose[0].fullNegative)
  }

  @Test
  fun `stem changing verbs manger commencer appeler acheter preferer`() {
    val manger = conjugateSuccess("manger")
    assertEquals("nous mangeons", manger.tenses[FrenchTense.PRESENT]!![3].fullAffirmative)
    assertEquals("je mangeais", manger.tenses[FrenchTense.IMPARFAIT]!![0].fullAffirmative)

    val commencer = conjugateSuccess("commencer")
    assertEquals("nous commençons", commencer.tenses[FrenchTense.PRESENT]!![3].fullAffirmative)

    val appeler = conjugateSuccess("appeler")
    assertEquals("j'appelle", appeler.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("nous appelons", appeler.tenses[FrenchTense.PRESENT]!![3].fullAffirmative)
    assertEquals("j'appellerai", appeler.tenses[FrenchTense.FUTUR_SIMPLE]!![0].fullAffirmative)

    val acheter = conjugateSuccess("acheter")
    assertEquals("j'achète", acheter.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("j'achèterai", acheter.tenses[FrenchTense.FUTUR_SIMPLE]!![0].fullAffirmative)

    val preferer = conjugateSuccess("préférer")
    assertEquals("je préfère", preferer.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("nous préférons", preferer.tenses[FrenchTense.PRESENT]!![3].fullAffirmative)
    assertEquals("je préférerai", preferer.tenses[FrenchTense.FUTUR_SIMPLE]!![0].fullAffirmative)
  }

  @Test
  fun `irregular verbs and compounds conjugate accurately`() {
    val etre = conjugateSuccess("etre") // accent-tolerant
    assertEquals("être", etre.displayInfinitive)
    assertEquals("je suis", etre.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("que je sois", etre.tenses[FrenchTense.SUBJONCTIF]!![0].fullAffirmative)

    val aller = conjugateSuccess("aller")
    assertEquals(Auxiliary.ETRE, aller.auxiliary)
    assertEquals("je vais", aller.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("j'irai", aller.tenses[FrenchTense.FUTUR_SIMPLE]!![0].fullAffirmative)
    assertEquals("je suis allé(e)", aller.tenses[FrenchTense.PASSE_COMPOSE]!![0].fullAffirmative)
    assertEquals("va", aller.tenses[FrenchTense.IMPERATIF]!![0].fullAffirmative)

    val comprendre = conjugateSuccess("comprendre")
    assertEquals("je comprends", comprendre.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("ils / elles comprennent", comprendre.tenses[FrenchTense.PRESENT]!![5].fullAffirmative)
    assertEquals("j'ai compris", comprendre.tenses[FrenchTense.PASSE_COMPOSE]!![0].fullAffirmative)
  }

  @Test
  fun `reflexive verbs handle pronouns elision negation and imperative`() {
    val seLever = conjugateSuccess("se lever")
    assertTrue(seLever.isReflexive)
    assertEquals(Auxiliary.ETRE, seLever.auxiliary)
    assertEquals("je me lève", seLever.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("je ne me lève pas", seLever.tenses[FrenchTense.PRESENT]!![0].fullNegative)
    assertEquals("je me suis levé(e)", seLever.tenses[FrenchTense.PASSE_COMPOSE]!![0].fullAffirmative)
    assertEquals("lève-toi", seLever.tenses[FrenchTense.IMPERATIF]!![0].fullAffirmative)
    assertEquals("ne te lève pas", seLever.tenses[FrenchTense.IMPERATIF]!![0].fullNegative)

    val shabiller = conjugateSuccess("s'habiller")
    assertEquals("je m'habille", shabiller.tenses[FrenchTense.PRESENT]!![0].fullAffirmative)
    assertEquals("je ne m'habille pas", shabiller.tenses[FrenchTense.PRESENT]!![0].fullNegative)
  }

  @Test
  fun `non infinitive input returns NotFound with suggestions`() {
    val result = FrenchConjugationEngine.conjugate("speak")
    assertTrue(result is ConjugationLookupResult.NotFound)
    val notFound = result as ConjugationLookupResult.NotFound
    assertTrue(notFound.suggestions.any { it.infinitive == "parler" })
  }
}
