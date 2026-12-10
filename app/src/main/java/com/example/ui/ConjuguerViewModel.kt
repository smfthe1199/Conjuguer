package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.FrenchSpeechPlayer
import com.example.data.preferences.LearnerPreferencesRepository
import com.example.domain.conjugation.FrenchConjugationEngine
import com.example.domain.conjugation.FrenchVerbLexicon
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.FrenchTense
import com.example.domain.model.VerbCategory
import com.example.domain.model.VerbLexiconEntry
import com.example.domain.practice.PracticeDrillGenerator
import com.example.domain.practice.PracticeQuestion
import com.example.domain.practice.PracticeScope
import com.example.domain.study.FlashcardDeckFilter
import com.example.domain.study.FlashcardSessionState
import com.example.domain.study.PracticeMode
import com.example.domain.study.QuizAnswerRecord
import com.example.domain.study.QuizInputType
import com.example.domain.study.QuizLength
import com.example.domain.study.QuizPhase
import com.example.domain.study.QuizSessionState
import com.example.domain.study.StudySessionGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  CONJUGATE,
  PRACTICE,
  LIBRARY,
}

data class PracticeUiState(
  val mode: PracticeMode = PracticeMode.QUIZ_TEST,
  val scope: PracticeScope = PracticeScope.ALL,
  val currentQuestion: PracticeQuestion = PracticeDrillGenerator.generateQuestion(
    scope = PracticeScope.ALL,
    savedVerbs = emptySet(),
  ),
  val selectedOption: String? = null,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val answeredCount: Int = 0,
  val correctCount: Int = 0,
  val quiz: QuizSessionState = QuizSessionState(),
  val flashcards: FlashcardSessionState = FlashcardSessionState(
    cards = StudySessionGenerator.generateFlashcardDeck(
      deckFilter = FlashcardDeckFilter.ESSENTIALS,
      tenseFilter = null,
      savedVerbs = emptySet(),
    ),
  ),
) {
  val isAnswered: Boolean get() = selectedOption != null
  val isCorrect: Boolean get() = selectedOption == currentQuestion.correctAnswer
}

data class ConjuguerUiState(
  val activeTab: AppTab = AppTab.CONJUGATE,
  val searchInput: String = "parler",
  val activeVerbQuery: String = "parler",
  val suggestions: List<VerbLexiconEntry> = emptyList(),
  val showSuggestions: Boolean = false,
  val lookupResult: ConjugationLookupResult = FrenchConjugationEngine.conjugate("parler"),
  val selectedTense: FrenchTense = FrenchTense.PRESENT,
  val showAllTenses: Boolean = false,
  val isNegative: Boolean = false,
  val reflexiveOverride: Boolean? = null,
  val highlightEndings: Boolean = true,
  val slowAudio: Boolean = false,
  val savedVerbs: Set<String> = emptySet(),
  val recentVerbs: List<String> = emptyList(),
  val bestQuizPercent: Int = 0,
  val completedQuizzes: Int = 0,
  val flashcardsMasteredTotal: Int = 0,
  val selectedLibraryCategory: VerbCategory? = null,
  val showSavedInLibrary: Boolean = false,
  val librarySearchQuery: String = "",
  val practice: PracticeUiState = PracticeUiState(),
)

class ConjuguerViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepository = LearnerPreferencesRepository(application)
  val speechPlayer = FrenchSpeechPlayer(application)

  private val _uiState = MutableStateFlow(ConjuguerUiState())
  val uiState: StateFlow<ConjuguerUiState> = _uiState.asStateFlow()

  val ttsAvailable: StateFlow<Boolean> = speechPlayer.isAvailable
  val activeUtteranceId: StateFlow<String?> = speechPlayer.activeUtteranceId

  init {
    viewModelScope.launch {
      prefsRepository.preferencesFlow.collect { prefs ->
        _uiState.update { state ->
          state.copy(
            highlightEndings = prefs.highlightEndings,
            slowAudio = prefs.slowAudio,
            savedVerbs = prefs.savedVerbs,
            recentVerbs = prefs.recentVerbs,
            bestQuizPercent = prefs.bestQuizPercent,
            completedQuizzes = prefs.completedQuizzes,
            flashcardsMasteredTotal = prefs.flashcardsMasteredCount,
          )
        }
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(activeTab = tab, showSuggestions = false) }
  }

  fun onSearchInputChanged(newValue: String) {
    val suggestions = if (newValue.isBlank()) {
      emptyList()
    } else {
      FrenchVerbLexicon.searchSuggestions(newValue, limit = 7)
    }
    _uiState.update {
      it.copy(
        searchInput = newValue,
        suggestions = suggestions,
        showSuggestions = newValue.isNotBlank() && suggestions.isNotEmpty(),
      )
    }
    val trimmed = newValue.trim()
    if (trimmed.length >= 3) {
      val previewResult = FrenchConjugationEngine.conjugate(trimmed)
      if (previewResult is ConjugationLookupResult.Success) {
        val verb = previewResult.verb
        val nextTense = if (_uiState.value.selectedTense in verb.tenses) {
          _uiState.value.selectedTense
        } else {
          FrenchTense.PRESENT
        }
        _uiState.update {
          it.copy(
            activeVerbQuery = verb.displayInfinitive,
            lookupResult = previewResult,
            selectedTense = nextTense,
            reflexiveOverride = null,
          )
        }
      }
    }
  }

  fun appendAccentCharacter(char: String) {
    onSearchInputChanged(_uiState.value.searchInput + char)
  }

  fun submitVerb(rawVerb: String = _uiState.value.searchInput) {
    val cleaned = rawVerb.trim()
    if (cleaned.isEmpty()) return
    val result = FrenchConjugationEngine.conjugate(cleaned)
    val displayInput = when (result) {
      is ConjugationLookupResult.Success -> result.verb.displayInfinitive
      is ConjugationLookupResult.NotFound -> cleaned
    }
    val nextTense = if (result is ConjugationLookupResult.Success &&
      _uiState.value.selectedTense !in result.verb.tenses
    ) {
      FrenchTense.PRESENT
    } else {
      _uiState.value.selectedTense
    }
    _uiState.update {
      it.copy(
        searchInput = displayInput,
        activeVerbQuery = displayInput,
        lookupResult = result,
        selectedTense = nextTense,
        reflexiveOverride = null,
        showSuggestions = false,
        activeTab = AppTab.CONJUGATE,
      )
    }
    if (result is ConjugationLookupResult.Success) {
      viewModelScope.launch {
        prefsRepository.recordRecentVerb(result.verb.displayInfinitive)
      }
    }
  }

  fun clearSearch() {
    _uiState.update {
      it.copy(
        searchInput = "",
        suggestions = emptyList(),
        showSuggestions = false,
      )
    }
  }

  fun dismissSuggestions() {
    _uiState.update { it.copy(showSuggestions = false) }
  }

  fun pickRandomVerb() {
    val current = _uiState.value.activeVerbQuery
    val pool = FrenchVerbLexicon.entries.filter { it.infinitive != current }
    val next = pool.random()
    submitVerb(next.infinitive)
  }

  fun selectTense(tense: FrenchTense) {
    _uiState.update { it.copy(selectedTense = tense, showAllTenses = false) }
  }

  fun toggleShowAllTenses() {
    _uiState.update { it.copy(showAllTenses = !it.showAllTenses) }
  }

  fun toggleNegation() {
    _uiState.update { it.copy(isNegative = !it.isNegative) }
  }

  fun toggleReflexive() {
    val currentResult = _uiState.value.lookupResult as? ConjugationLookupResult.Success ?: return
    if (!currentResult.verb.canToggleReflexive) return
    val targetReflexive = !currentResult.verb.isReflexive
    val updated = FrenchConjugationEngine.conjugate(
      rawInput = currentResult.verb.infinitive,
      forceReflexive = targetReflexive,
    )
    if (updated is ConjugationLookupResult.Success) {
      _uiState.update {
        it.copy(
          searchInput = updated.verb.displayInfinitive,
          activeVerbQuery = updated.verb.displayInfinitive,
          lookupResult = updated,
          reflexiveOverride = targetReflexive,
        )
      }
    }
  }

  fun toggleHighlightEndings() {
    val next = !_uiState.value.highlightEndings
    _uiState.update { it.copy(highlightEndings = next) }
    viewModelScope.launch {
      prefsRepository.setHighlightEndings(next)
    }
  }

  fun toggleSlowAudio() {
    val next = !_uiState.value.slowAudio
    _uiState.update { it.copy(slowAudio = next) }
    viewModelScope.launch {
      prefsRepository.setSlowAudio(next)
    }
  }

  fun toggleBookmark(infinitive: String) {
    viewModelScope.launch {
      prefsRepository.toggleSavedVerb(infinitive)
    }
  }

  fun speakText(text: String, utteranceId: String) {
    speechPlayer.speak(text, utteranceId, _uiState.value.slowAudio)
  }

  fun speakTenseRows(items: List<Pair<String, String>>) {
    speechPlayer.speakSequence(items, _uiState.value.slowAudio)
  }

  fun stopSpeaking() {
    speechPlayer.stop()
  }

  // Library actions
  fun selectLibraryCategory(category: VerbCategory?) {
    _uiState.update {
      it.copy(selectedLibraryCategory = category, showSavedInLibrary = false)
    }
  }

  fun selectSavedInLibrary() {
    _uiState.update {
      it.copy(selectedLibraryCategory = null, showSavedInLibrary = true)
    }
  }

  fun onLibrarySearchChanged(query: String) {
    _uiState.update { it.copy(librarySearchQuery = query) }
  }

  // Practice mode switch
  fun selectPracticeMode(mode: PracticeMode) {
    _uiState.update {
      it.copy(practice = it.practice.copy(mode = mode))
    }
  }

  // Quick Drill actions
  fun selectPracticeScope(scope: PracticeScope) {
    val saved = _uiState.value.savedVerbs
    val nextQuestion = PracticeDrillGenerator.generateQuestion(scope, saved)
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          scope = scope,
          currentQuestion = nextQuestion,
          selectedOption = null,
        ),
      )
    }
  }

  fun answerPracticeQuestion(option: String) {
    val current = _uiState.value.practice
    if (current.isAnswered) return
    val correct = option == current.currentQuestion.correctAnswer
    val newStreak = if (correct) current.streak + 1 else 0
    _uiState.update {
      it.copy(
        practice = current.copy(
          selectedOption = option,
          streak = newStreak,
          bestStreak = maxOf(current.bestStreak, newStreak),
          answeredCount = current.answeredCount + 1,
          correctCount = current.correctCount + if (correct) 1 else 0,
        ),
      )
    }
  }

  fun nextPracticeQuestion() {
    val state = _uiState.value
    val next = PracticeDrillGenerator.generateQuestion(state.practice.scope, state.savedVerbs)
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          currentQuestion = next,
          selectedOption = null,
        ),
      )
    }
  }

  // Quiz Test Mode actions
  fun selectQuizScope(scope: PracticeScope) {
    _uiState.update {
      it.copy(practice = it.practice.copy(quiz = it.practice.quiz.copy(scope = scope)))
    }
  }

  fun selectQuizLength(length: QuizLength) {
    _uiState.update {
      it.copy(practice = it.practice.copy(quiz = it.practice.quiz.copy(length = length)))
    }
  }

  fun selectQuizInputType(inputType: QuizInputType) {
    _uiState.update {
      it.copy(practice = it.practice.copy(quiz = it.practice.quiz.copy(inputType = inputType)))
    }
  }

  fun startQuizTest() {
    val state = _uiState.value
    val quiz = state.practice.quiz
    val questions = StudySessionGenerator.generateQuizQuestions(
      count = quiz.length.count,
      scope = quiz.scope,
      savedVerbs = state.savedVerbs,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          quiz = quiz.copy(
            phase = QuizPhase.ACTIVE,
            questions = questions,
            currentIndex = 0,
            writtenInput = "",
            currentFeedback = null,
            records = emptyList(),
          ),
        ),
      )
    }
  }

  fun onQuizWrittenInputChanged(value: String) {
    _uiState.update {
      it.copy(practice = it.practice.copy(quiz = it.practice.quiz.copy(writtenInput = value)))
    }
  }

  fun appendQuizAccent(char: String) {
    val current = _uiState.value.practice.quiz.writtenInput
    onQuizWrittenInputChanged(current + char)
  }

  fun submitQuizMultipleChoice(option: String) {
    val quiz = _uiState.value.practice.quiz
    val question = quiz.currentQuestion ?: return
    if (quiz.currentFeedback != null) return

    val record = QuizAnswerRecord(
      question = question,
      userAnswer = option,
      isCorrect = option == question.correctAnswer,
      isWrittenQuestion = false,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          quiz = quiz.copy(
            currentFeedback = record,
            records = quiz.records + record,
          ),
        ),
      )
    }
  }

  fun submitQuizWrittenAnswer() {
    val quiz = _uiState.value.practice.quiz
    val question = quiz.currentQuestion ?: return
    if (quiz.currentFeedback != null) return

    val eval = StudySessionGenerator.evaluateWrittenAnswer(
      userInput = quiz.writtenInput,
      expectedFullForm = question.correctAnswer,
    )
    val record = QuizAnswerRecord(
      question = question,
      userAnswer = quiz.writtenInput.trim().ifEmpty { "(blank)" },
      isCorrect = eval.isCorrect,
      isWrittenQuestion = true,
      accentHint = eval.accentHint,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          quiz = quiz.copy(
            currentFeedback = record,
            records = quiz.records + record,
          ),
        ),
      )
    }
  }

  fun advanceQuizQuestion() {
    val quiz = _uiState.value.practice.quiz
    val nextIdx = quiz.currentIndex + 1
    if (nextIdx >= quiz.questions.size) {
      val total = quiz.records.size.coerceAtLeast(1)
      val pct = (quiz.scoreCount * 100) / total
      _uiState.update {
        it.copy(
          practice = it.practice.copy(
            quiz = quiz.copy(
              phase = QuizPhase.RESULTS,
              currentFeedback = null,
              writtenInput = "",
            ),
          ),
        )
      }
      viewModelScope.launch {
        prefsRepository.recordQuizCompletion(pct)
      }
    } else {
      _uiState.update {
        it.copy(
          practice = it.practice.copy(
            quiz = quiz.copy(
              currentIndex = nextIdx,
              currentFeedback = null,
              writtenInput = "",
            ),
          ),
        )
      }
    }
  }

  fun resetQuizToSetup() {
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          quiz = it.practice.quiz.copy(
            phase = QuizPhase.SETUP,
            currentFeedback = null,
            writtenInput = "",
            records = emptyList(),
            currentIndex = 0,
          ),
        ),
      )
    }
  }

  // Interactive Flashcards actions
  fun selectFlashcardDeck(filter: FlashcardDeckFilter) {
    val state = _uiState.value
    val cards = StudySessionGenerator.generateFlashcardDeck(
      deckFilter = filter,
      tenseFilter = state.practice.flashcards.tenseFilter,
      savedVerbs = state.savedVerbs,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          flashcards = FlashcardSessionState(
            deckFilter = filter,
            tenseFilter = state.practice.flashcards.tenseFilter,
            cards = cards,
          ),
        ),
      )
    }
  }

  fun selectFlashcardTense(tense: FrenchTense?) {
    val state = _uiState.value
    val cards = StudySessionGenerator.generateFlashcardDeck(
      deckFilter = state.practice.flashcards.deckFilter,
      tenseFilter = tense,
      savedVerbs = state.savedVerbs,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          flashcards = FlashcardSessionState(
            deckFilter = state.practice.flashcards.deckFilter,
            tenseFilter = tense,
            cards = cards,
          ),
        ),
      )
    }
  }

  fun flipFlashcard() {
    val fc = _uiState.value.practice.flashcards
    if (fc.isComplete || fc.currentCard == null) return
    _uiState.update {
      it.copy(practice = it.practice.copy(flashcards = fc.copy(isFlipped = !fc.isFlipped)))
    }
  }

  fun markFlashcardMastered() {
    val fc = _uiState.value.practice.flashcards
    val card = fc.currentCard ?: return
    val newMastered = fc.masteredIds + card.id
    val nextIndex = fc.currentIndex + 1
    val complete = nextIndex >= fc.cards.size
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          flashcards = fc.copy(
            masteredIds = newMastered,
            reviewedCount = fc.reviewedCount + 1,
            currentIndex = if (complete) fc.currentIndex else nextIndex,
            isFlipped = false,
            isComplete = complete,
          ),
        ),
      )
    }
    viewModelScope.launch {
      prefsRepository.incrementFlashcardsMastered()
    }
  }

  fun markFlashcardStillLearning() {
    val fc = _uiState.value.practice.flashcards
    val card = fc.currentCard ?: return
    // Re-queue this card near the end of the remaining stack so the learner sees it again!
    val remaining = fc.cards.drop(fc.currentIndex + 1)
    val updatedCards = if (remaining.isNotEmpty()) {
      fc.cards.take(fc.currentIndex + 1) + remaining + card.copy(id = "${card.id}_retry_${fc.reviewedCount}")
    } else {
      fc.cards
    }
    val nextIndex = if (remaining.isNotEmpty()) fc.currentIndex + 1 else fc.currentIndex
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          flashcards = fc.copy(
            cards = updatedCards,
            reviewedCount = fc.reviewedCount + 1,
            currentIndex = nextIndex,
            isFlipped = false,
          ),
        ),
      )
    }
  }

  fun restartFlashcards() {
    val state = _uiState.value
    val fc = state.practice.flashcards
    val cards = StudySessionGenerator.generateFlashcardDeck(
      deckFilter = fc.deckFilter,
      tenseFilter = fc.tenseFilter,
      savedVerbs = state.savedVerbs,
    )
    _uiState.update {
      it.copy(
        practice = it.practice.copy(
          flashcards = FlashcardSessionState(
            deckFilter = fc.deckFilter,
            tenseFilter = fc.tenseFilter,
            cards = cards,
          ),
        ),
      )
    }
  }

  fun startFlashcardsFromMissed(verbs: List<String>) {
    val uniqueVerbs = verbs.distinct()
    val cards = uniqueVerbs.mapNotNull { inf ->
      val lookup = FrenchConjugationEngine.conjugate(inf)
      val verb = (lookup as? ConjugationLookupResult.Success)?.verb ?: return@mapNotNull null
      val rows = verb.tenses[FrenchTense.PRESENT].orEmpty()
      if (rows.isEmpty()) return@mapNotNull null
      val row = rows.first()
      com.example.domain.study.FlashcardItem(
        id = "missed_${verb.displayInfinitive}",
        infinitive = verb.displayInfinitive,
        english = verb.englishTranslation,
        groupLabel = verb.group.frenchLabel,
        auxiliaryLabel = verb.auxiliary.label,
        tense = FrenchTense.PRESENT,
        promptSubject = row.subjectPronoun,
        targetForm = row.fullAffirmative,
        allTenseRows = rows,
        exampleFrench = verb.exampleFrench,
        exampleEnglish = verb.exampleEnglish,
        learnerTip = verb.learnerTip,
      )
    }
    if (cards.isNotEmpty()) {
      _uiState.update {
        it.copy(
          practice = it.practice.copy(
            mode = PracticeMode.FLASHCARDS,
            flashcards = FlashcardSessionState(
              deckFilter = FlashcardDeckFilter.ALL,
              tenseFilter = FrenchTense.PRESENT,
              cards = cards,
            ),
          ),
        )
      }
    }
  }

  override fun onCleared() {
    speechPlayer.release()
    super.onCleared()
  }
}
