package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.ConjugateScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PracticeScreen
import kotlinx.coroutines.launch

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val Destinations = listOf(
  NavDestination(
    tab = AppTab.CONJUGATE,
    labelRes = R.string.nav_conjugate,
    selectedIcon = Icons.Rounded.Translate,
    unselectedIcon = Icons.Outlined.Translate,
  ),
  NavDestination(
    tab = AppTab.PRACTICE,
    labelRes = R.string.nav_practice,
    selectedIcon = Icons.Rounded.School,
    unselectedIcon = Icons.Outlined.School,
  ),
  NavDestination(
    tab = AppTab.LIBRARY,
    labelRes = R.string.nav_library,
    selectedIcon = Icons.Rounded.CollectionsBookmark,
    unselectedIcon = Icons.Outlined.CollectionsBookmark,
  ),
)

@Composable
fun ConjuguerApp(
  viewModel: ConjuguerViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val ttsAvailable by viewModel.ttsAvailable.collectAsStateWithLifecycle()
  val activeUtteranceId by viewModel.activeUtteranceId.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  if (uiState.showSuggestions) {
    BackHandler { viewModel.dismissSuggestions() }
  } else if (uiState.activeTab != AppTab.CONJUGATE) {
    BackHandler { viewModel.selectTab(AppTab.CONJUGATE) }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Destinations.forEach { dest ->
              val selected = uiState.activeTab == dest.tab
              val label = stringResource(dest.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Destinations.forEach { dest ->
              val selected = uiState.activeTab == dest.tab
              val label = stringResource(dest.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(dest.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_rail_${dest.tab.name.lowercase()}"),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          when (uiState.activeTab) {
            AppTab.CONJUGATE -> ConjugateScreen(
              uiState = uiState,
              ttsAvailable = ttsAvailable,
              activeUtteranceId = activeUtteranceId,
              onSearchChanged = viewModel::onSearchInputChanged,
              onAccentInsert = viewModel::appendAccentCharacter,
              onSubmitVerb = viewModel::submitVerb,
              onClearSearch = viewModel::clearSearch,
              onRandomVerb = viewModel::pickRandomVerb,
              onSelectTense = viewModel::selectTense,
              onToggleAllTenses = viewModel::toggleShowAllTenses,
              onToggleNegation = viewModel::toggleNegation,
              onToggleReflexive = viewModel::toggleReflexive,
              onToggleHighlightEndings = viewModel::toggleHighlightEndings,
              onToggleSlowAudio = viewModel::toggleSlowAudio,
              onToggleBookmark = viewModel::toggleBookmark,
              onSpeakText = viewModel::speakText,
              onSpeakAll = viewModel::speakTenseRows,
              onStopSpeaking = viewModel::stopSpeaking,
              onShowMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
              },
            )

            AppTab.PRACTICE -> PracticeScreen(
              practiceState = uiState.practice,
              bestQuizPercent = uiState.bestQuizPercent,
              completedQuizzes = uiState.completedQuizzes,
              flashcardsMasteredTotal = uiState.flashcardsMasteredTotal,
              ttsAvailable = ttsAvailable,
              onSelectMode = viewModel::selectPracticeMode,
              onSelectScope = viewModel::selectPracticeScope,
              onSelectOption = viewModel::answerPracticeQuestion,
              onNextQuestion = viewModel::nextPracticeQuestion,
              onSelectQuizScope = viewModel::selectQuizScope,
              onSelectQuizLength = viewModel::selectQuizLength,
              onSelectQuizInputType = viewModel::selectQuizInputType,
              onStartQuiz = viewModel::startQuizTest,
              onQuizWrittenInputChanged = viewModel::onQuizWrittenInputChanged,
              onQuizAppendAccent = viewModel::appendQuizAccent,
              onQuizSubmitMultipleChoice = viewModel::submitQuizMultipleChoice,
              onQuizSubmitWritten = viewModel::submitQuizWrittenAnswer,
              onQuizAdvanceQuestion = viewModel::advanceQuizQuestion,
              onQuizResetToSetup = viewModel::resetQuizToSetup,
              onStudyMissedInFlashcards = viewModel::startFlashcardsFromMissed,
              onSelectFlashcardDeck = viewModel::selectFlashcardDeck,
              onSelectFlashcardTense = viewModel::selectFlashcardTense,
              onFlipFlashcard = viewModel::flipFlashcard,
              onMarkFlashcardMastered = viewModel::markFlashcardMastered,
              onMarkFlashcardStillLearning = viewModel::markFlashcardStillLearning,
              onRestartFlashcards = viewModel::restartFlashcards,
              onSpeakText = viewModel::speakText,
              onOpenVerbTable = { verb -> viewModel.submitVerb(verb) },
            )

            AppTab.LIBRARY -> LibraryScreen(
              uiState = uiState,
              onSelectCategory = viewModel::selectLibraryCategory,
              onSelectSavedFilter = viewModel::selectSavedInLibrary,
              onSearchChanged = viewModel::onLibrarySearchChanged,
              onOpenVerb = { verb -> viewModel.submitVerb(verb) },
              onToggleBookmark = viewModel::toggleBookmark,
            )
          }
        }
      }
    }
  }
}
