package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.FrenchTense
import com.example.domain.practice.PracticeScope
import com.example.domain.study.FlashcardDeckFilter
import com.example.domain.study.PracticeMode
import com.example.domain.study.QuizInputType
import com.example.domain.study.QuizLength
import com.example.ui.PracticeUiState

@Composable
fun PracticeScreen(
  practiceState: PracticeUiState,
  bestQuizPercent: Int,
  completedQuizzes: Int,
  flashcardsMasteredTotal: Int,
  ttsAvailable: Boolean,
  onSelectMode: (PracticeMode) -> Unit,
  onSelectScope: (PracticeScope) -> Unit,
  onSelectOption: (String) -> Unit,
  onNextQuestion: () -> Unit,
  onSelectQuizScope: (PracticeScope) -> Unit,
  onSelectQuizLength: (QuizLength) -> Unit,
  onSelectQuizInputType: (QuizInputType) -> Unit,
  onStartQuiz: () -> Unit,
  onQuizWrittenInputChanged: (String) -> Unit,
  onQuizAppendAccent: (String) -> Unit,
  onQuizSubmitMultipleChoice: (String) -> Unit,
  onQuizSubmitWritten: () -> Unit,
  onQuizAdvanceQuestion: () -> Unit,
  onQuizResetToSetup: () -> Unit,
  onStudyMissedInFlashcards: (List<String>) -> Unit,
  onSelectFlashcardDeck: (FlashcardDeckFilter) -> Unit,
  onSelectFlashcardTense: (FrenchTense?) -> Unit,
  onFlipFlashcard: () -> Unit,
  onMarkFlashcardMastered: () -> Unit,
  onMarkFlashcardStillLearning: () -> Unit,
  onRestartFlashcards: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Illustrated Header Banner with Offline Badge & Study Stats
      item {
        ElevatedCard(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(148.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_study_banner_1796933300175),
              contentDescription = stringResource(R.string.study_banner_cd),
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      Color(0x55161E2E),
                      Color(0xDF161E2E),
                    ),
                  ),
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White.copy(alpha = 0.18f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.OfflinePin,
                      contentDescription = null,
                      tint = Color(0xFF8AD4B1),
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "100% Offline",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White,
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White.copy(alpha = 0.18f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.LocalFireDepartment,
                      contentDescription = null,
                      tint = Color(0xFFFFB4A1),
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = "Mastered $flashcardsMasteredTotal • Best $bestQuizPercent%",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White,
                    )
                  }
                }
              }

              Column {
                Text(
                  text = stringResource(R.string.practice_title),
                  style = MaterialTheme.typography.headlineMedium,
                  color = Color.White,
                )
                Text(
                  text = "Quiz tests, interactive flashcards, and quick conjugation drills",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color.White.copy(alpha = 0.85f),
                )
              }
            }
          }
        }
      }

      // Mode Switcher (Quiz Test | Flashcards | Quick Drill)
      item {
        SingleChoiceSegmentedButtonRow(
          modifier = Modifier.fillMaxWidth(),
        ) {
          PracticeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
              selected = practiceState.mode == mode,
              onClick = { onSelectMode(mode) },
              shape = SegmentedButtonDefaults.itemShape(
                index = index,
                count = PracticeMode.entries.size,
              ),
              modifier = Modifier.testTag("practice_mode_${mode.name.lowercase()}"),
              label = {
                Text(
                  text = mode.label,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
            )
          }
        }
      }

      // Mode Content
      when (practiceState.mode) {
        PracticeMode.QUIZ_TEST -> {
          item {
            QuizTestSection(
              quiz = practiceState.quiz,
              bestQuizPercent = bestQuizPercent,
              completedQuizzes = completedQuizzes,
              ttsAvailable = ttsAvailable,
              onSelectScope = onSelectQuizScope,
              onSelectLength = onSelectQuizLength,
              onSelectInputType = onSelectQuizInputType,
              onStartQuiz = onStartQuiz,
              onWrittenInputChanged = onQuizWrittenInputChanged,
              onAppendAccent = onQuizAppendAccent,
              onSubmitMultipleChoice = onQuizSubmitMultipleChoice,
              onSubmitWritten = onQuizSubmitWritten,
              onAdvanceQuestion = onQuizAdvanceQuestion,
              onResetToSetup = onQuizResetToSetup,
              onSpeakText = onSpeakText,
              onOpenVerbTable = onOpenVerbTable,
              onStudyMissedInFlashcards = onStudyMissedInFlashcards,
            )
          }
        }

        PracticeMode.FLASHCARDS -> {
          item {
            FlashcardsSection(
              state = practiceState.flashcards,
              ttsAvailable = ttsAvailable,
              onSelectDeck = onSelectFlashcardDeck,
              onSelectTense = onSelectFlashcardTense,
              onFlipCard = onFlipFlashcard,
              onMarkMastered = onMarkFlashcardMastered,
              onMarkStillLearning = onMarkFlashcardStillLearning,
              onRestartDeck = onRestartFlashcards,
              onSpeakText = onSpeakText,
              onOpenVerbTable = onOpenVerbTable,
            )
          }
        }

        PracticeMode.QUICK_DRILL -> {
          item {
            QuickDrillSection(
              practiceState = practiceState,
              ttsAvailable = ttsAvailable,
              onSelectScope = onSelectScope,
              onSelectOption = onSelectOption,
              onNextQuestion = onNextQuestion,
              onSpeakText = onSpeakText,
              onOpenVerbTable = onOpenVerbTable,
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun QuickDrillSection(
  practiceState: PracticeUiState,
  ttsAvailable: Boolean,
  onSelectScope: (PracticeScope) -> Unit,
  onSelectOption: (String) -> Unit,
  onNextQuestion: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
) {
  val question = practiceState.currentQuestion
  val accuracy = if (practiceState.answeredCount == 0) {
    "—"
  } else {
    "${(practiceState.correctCount * 100) / practiceState.answeredCount}%"
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Streak ${practiceState.streak} • Accuracy $accuracy",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(PracticeScope.entries) { scope ->
        FilterChip(
          selected = practiceState.scope == scope,
          onClick = { onSelectScope(scope) },
          label = { Text(scope.label) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
        )
      }
    }

    OutlinedCard(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.outlinedCardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = question.tense.frenchName,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }

          TextButton(
            onClick = { onOpenVerbTable(question.infinitive) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text("Inspect verb")
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        Text(
          text = question.infinitive,
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = question.englishTranslation,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Subject: ${question.subjectLabel}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    question.options.forEachIndexed { index, option ->
      val isAnswered = practiceState.isAnswered
      val isCorrectOption = option == question.correctAnswer
      val isChosen = option == practiceState.selectedOption

      val targetBg = when {
        !isAnswered -> MaterialTheme.colorScheme.surface
        isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
        isChosen -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
      }
      val targetBorder = when {
        !isAnswered -> MaterialTheme.colorScheme.outline
        isCorrectOption -> MaterialTheme.colorScheme.tertiary
        isChosen -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outlineVariant
      }

      val animatedBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "option_bg",
      )
      val animatedBorder by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "option_border",
      )

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = animatedBg,
        border = BorderStroke(if (isAnswered && (isCorrectOption || isChosen)) 2.dp else 1.dp, animatedBorder),
        modifier = Modifier
          .fillMaxWidth()
          .clip(MaterialTheme.shapes.medium)
          .clickable(enabled = !isAnswered) { onSelectOption(option) }
          .testTag("practice_option_$index"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = option,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )

          if (isAnswered) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (ttsAvailable && isCorrectOption) {
                IconButton(
                  onClick = { onSpeakText(option, "practice_correct") },
                  modifier = Modifier.size(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.speak_cd),
                    tint = MaterialTheme.colorScheme.tertiary,
                  )
                }
              }
              if (isCorrectOption) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Correct",
                  tint = MaterialTheme.colorScheme.tertiary,
                )
              } else if (isChosen) {
                Icon(
                  imageVector = Icons.Rounded.Cancel,
                  contentDescription = "Incorrect",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = practiceState.isAnswered) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = if (practiceState.isCorrect) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
          } else {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
          },
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = if (practiceState.isCorrect) "Très bien !" else "Not quite — keep going!",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = question.explanation,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Button(
          onClick = onNextQuestion,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("next_question_button"),
          shape = MaterialTheme.shapes.medium,
        ) {
          Text("Next Question")
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
