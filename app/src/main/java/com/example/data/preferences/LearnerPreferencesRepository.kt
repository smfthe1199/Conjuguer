package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.learnerPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "conjuguer_learner_prefs",
)

data class LearnerPreferences(
  val savedVerbs: Set<String> = DEFAULT_SAVED_VERBS,
  val recentVerbs: List<String> = DEFAULT_RECENT_VERBS,
  val highlightEndings: Boolean = true,
  val slowAudio: Boolean = false,
  val bestQuizPercent: Int = 0,
  val completedQuizzes: Int = 0,
  val flashcardsMasteredCount: Int = 0,
) {
  companion object {
    val DEFAULT_SAVED_VERBS = setOf("parler", "être", "aller", "prendre")
    val DEFAULT_RECENT_VERBS = listOf("parler", "être", "aller", "faire")
  }
}

class LearnerPreferencesRepository(private val context: Context) {

  private object Keys {
    val SAVED_VERBS = stringSetPreferencesKey("saved_verbs")
    val RECENT_VERBS = stringPreferencesKey("recent_verbs_csv")
    val HIGHLIGHT_ENDINGS = booleanPreferencesKey("highlight_endings")
    val SLOW_AUDIO = booleanPreferencesKey("slow_audio")
    val INITIALIZED = booleanPreferencesKey("initialized_defaults")
    val BEST_QUIZ_PERCENT = intPreferencesKey("best_quiz_percent")
    val COMPLETED_QUIZZES = intPreferencesKey("completed_quizzes")
    val FLASHCARDS_MASTERED = intPreferencesKey("flashcards_mastered")
  }

  val preferencesFlow: Flow<LearnerPreferences> = context.learnerPrefsDataStore.data.map { prefs ->
    val initialized = prefs[Keys.INITIALIZED] ?: false
    val saved = if (initialized) {
      prefs[Keys.SAVED_VERBS] ?: emptySet()
    } else {
      LearnerPreferences.DEFAULT_SAVED_VERBS
    }
    val recentRaw = prefs[Keys.RECENT_VERBS]
    val recent = when {
      recentRaw != null -> recentRaw.split("|").filter { it.isNotBlank() }
      initialized -> emptyList()
      else -> LearnerPreferences.DEFAULT_RECENT_VERBS
    }
    LearnerPreferences(
      savedVerbs = saved,
      recentVerbs = recent,
      highlightEndings = prefs[Keys.HIGHLIGHT_ENDINGS] ?: true,
      slowAudio = prefs[Keys.SLOW_AUDIO] ?: false,
      bestQuizPercent = prefs[Keys.BEST_QUIZ_PERCENT] ?: 0,
      completedQuizzes = prefs[Keys.COMPLETED_QUIZZES] ?: 0,
      flashcardsMasteredCount = prefs[Keys.FLASHCARDS_MASTERED] ?: 0,
    )
  }

  suspend fun toggleSavedVerb(verb: String) {
    val normalized = verb.trim().lowercase()
    if (normalized.isEmpty()) return
    context.learnerPrefsDataStore.edit { prefs ->
      val initialized = prefs[Keys.INITIALIZED] ?: false
      val current = if (initialized) {
        prefs[Keys.SAVED_VERBS] ?: emptySet()
      } else {
        LearnerPreferences.DEFAULT_SAVED_VERBS
      }
      prefs[Keys.INITIALIZED] = true
      prefs[Keys.SAVED_VERBS] = if (normalized in current) current - normalized else current + normalized
    }
  }

  suspend fun recordRecentVerb(verb: String) {
    val normalized = verb.trim().lowercase()
    if (normalized.isEmpty()) return
    context.learnerPrefsDataStore.edit { prefs ->
      val initialized = prefs[Keys.INITIALIZED] ?: false
      val existing = prefs[Keys.RECENT_VERBS]
        ?.split("|")
        ?.filter { it.isNotBlank() }
        ?: if (initialized) emptyList() else LearnerPreferences.DEFAULT_RECENT_VERBS
      val updated = (listOf(normalized) + existing.filterNot { it == normalized }).take(15)
      prefs[Keys.INITIALIZED] = true
      prefs[Keys.RECENT_VERBS] = updated.joinToString("|")
    }
  }

  suspend fun setHighlightEndings(enabled: Boolean) {
    context.learnerPrefsDataStore.edit { prefs ->
      prefs[Keys.HIGHLIGHT_ENDINGS] = enabled
    }
  }

  suspend fun setSlowAudio(enabled: Boolean) {
    context.learnerPrefsDataStore.edit { prefs ->
      prefs[Keys.SLOW_AUDIO] = enabled
    }
  }

  suspend fun recordQuizCompletion(scorePercent: Int) {
    context.learnerPrefsDataStore.edit { prefs ->
      val currentBest = prefs[Keys.BEST_QUIZ_PERCENT] ?: 0
      val currentCount = prefs[Keys.COMPLETED_QUIZZES] ?: 0
      prefs[Keys.BEST_QUIZ_PERCENT] = maxOf(currentBest, scorePercent)
      prefs[Keys.COMPLETED_QUIZZES] = currentCount + 1
    }
  }

  suspend fun incrementFlashcardsMastered() {
    context.learnerPrefsDataStore.edit { prefs ->
      val current = prefs[Keys.FLASHCARDS_MASTERED] ?: 0
      prefs[Keys.FLASHCARDS_MASTERED] = current + 1
    }
  }
}
