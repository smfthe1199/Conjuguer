package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.practice.PracticeScope
import com.example.domain.study.QuizInputType
import com.example.domain.study.QuizLength
import com.example.domain.study.QuizPhase
import com.example.domain.study.QuizSessionState

private val QuizFrenchAccents = listOf("é", "è", "ê", "à", "ç", "î", "ô", "ù", "û", "'")

@Composable
fun QuizTestSection(
  quiz: QuizSessionState,
  bestQuizPercent: Int,
  completedQuizzes: Int,
  ttsAvailable: Boolean,
  onSelectScope: (PracticeScope) -> Unit,
  onSelectLength: (QuizLength) -> Unit,
  onSelectInputType: (QuizInputType) -> Unit,
  onStartQuiz: () -> Unit,
  onWrittenInputChanged: (String) -> Unit,
  onAppendAccent: (String) -> Unit,
  onSubmitMultipleChoice: (String) -> Unit,
  onSubmitWritten: () -> Unit,
  onAdvanceQuestion: () -> Unit,
  onResetToSetup: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
  onStudyMissedInFlashcards: (List<String>) -> Unit,
) {
  when (quiz.phase) {
    QuizPhase.SETUP -> QuizSetupCard(
      quiz = quiz,
      bestQuizPercent = bestQuizPercent,
      completedQuizzes = completedQuizzes,
      onSelectScope = onSelectScope,
      onSelectLength = onSelectLength,
      onSelectInputType = onSelectInputType,
      onStartQuiz = onStartQuiz,
    )

    QuizPhase.ACTIVE -> QuizActiveContent(
      quiz = quiz,
      ttsAvailable = ttsAvailable,
      onWrittenInputChanged = onWrittenInputChanged,
      onAppendAccent = onAppendAccent,
      onSubmitMultipleChoice = onSubmitMultipleChoice,
      onSubmitWritten = onSubmitWritten,
      onAdvanceQuestion = onAdvanceQuestion,
      onResetToSetup = onResetToSetup,
      onSpeakText = onSpeakText,
      onOpenVerbTable = onOpenVerbTable,
    )

    QuizPhase.RESULTS -> QuizResultsContent(
      quiz = quiz,
      onRetake = onStartQuiz,
      onResetToSetup = onResetToSetup,
      onOpenVerbTable = onOpenVerbTable,
      onStudyMissedInFlashcards = onStudyMissedInFlashcards,
    )
  }
}

@Composable
private fun QuizSetupCard(
  quiz: QuizSessionState,
  bestQuizPercent: Int,
  completedQuizzes: Int,
  onSelectScope: (PracticeScope) -> Unit,
  onSelectLength: (QuizLength) -> Unit,
  onSelectInputType: (QuizInputType) -> Unit,
  onStartQuiz: () -> Unit,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "French Verb Quiz Test",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Test your recall with scored questions and full answer review.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (completedQuizzes > 0) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
          ) {
            Text(
              text = "Best $bestQuizPercent%",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Quiz Length",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          QuizLength.entries.forEach { len ->
            FilterChip(
              selected = quiz.length == len,
              onClick = { onSelectLength(len) },
              label = { Text(len.label) },
              modifier = Modifier.testTag("quiz_length_${len.count}"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Question Format",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QuizInputType.entries.forEach { type ->
            FilterChip(
              selected = quiz.inputType == type,
              onClick = { onSelectInputType(type) },
              label = { Text(type.label) },
              modifier = Modifier.testTag("quiz_format_${type.name.lowercase()}"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Verb & Tense Focus",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PracticeScope.entries.forEach { scope ->
            FilterChip(
              selected = quiz.scope == scope,
              onClick = { onSelectScope(scope) },
              label = { Text(scope.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
              ),
            )
          }
        }
      }

      Button(
        onClick = onStartQuiz,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("start_quiz_button"),
        shape = MaterialTheme.shapes.medium,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Start ${quiz.length.count}-Question Quiz")
      }
    }
  }
}

@Composable
private fun QuizActiveContent(
  quiz: QuizSessionState,
  ttsAvailable: Boolean,
  onWrittenInputChanged: (String) -> Unit,
  onAppendAccent: (String) -> Unit,
  onSubmitMultipleChoice: (String) -> Unit,
  onSubmitWritten: () -> Unit,
  onAdvanceQuestion: () -> Unit,
  onResetToSetup: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
) {
  val question = quiz.currentQuestion ?: return
  val feedback = quiz.currentFeedback
  val isAnswered = feedback != null
  val total = quiz.questions.size.coerceAtLeast(1)
  val progress = (quiz.currentIndex + if (isAnswered) 1 else 0).toFloat() / total.toFloat()
  val keyboardController = LocalSoftwareKeyboardController.current

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Progress header
    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Question ${quiz.currentIndex + 1} of $total",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "Score ${quiz.scoreCount}/${quiz.records.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            TextButton(onClick = onResetToSetup) {
              Text("Quit")
            }
          }
        }
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        )
      }
    }

    // Question prompt card
    OutlinedCard(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
              Text(
                text = if (quiz.isCurrentWritten) "Type answer" else "Choose",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }

          TextButton(
            onClick = { onOpenVerbTable(question.infinitive) },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text("Inspect")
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
              text = "Conjugate for: ${question.subjectLabel}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // Input Area (Written vs Multiple Choice)
    if (quiz.isCurrentWritten) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = quiz.writtenInput,
          onValueChange = onWrittenInputChanged,
          enabled = !isAnswered,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_written_input"),
          placeholder = {
            Text("Type full form (e.g. ${question.subjectLabel.substringBefore(" /")} …)")
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(
            onDone = {
              keyboardController?.hide()
              if (!isAnswered) onSubmitWritten()
            },
          ),
        )

        if (!isAnswered) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            QuizFrenchAccents.forEach { accent ->
              Surface(
                onClick = { onAppendAccent(accent) },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = accent,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }

          Button(
            onClick = {
              keyboardController?.hide()
              onSubmitWritten()
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("quiz_check_answer_button"),
            shape = MaterialTheme.shapes.medium,
          ) {
            Text("Check Answer")
          }
        }
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.forEachIndexed { idx, option ->
          val isCorrectOpt = option == question.correctAnswer
          val isChosen = feedback?.userAnswer == option

          val bg by animateColorAsState(
            targetValue = when {
              !isAnswered -> MaterialTheme.colorScheme.surface
              isCorrectOpt -> MaterialTheme.colorScheme.tertiaryContainer
              isChosen -> MaterialTheme.colorScheme.errorContainer
              else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "quiz_opt_bg",
          )
          val border by animateColorAsState(
            targetValue = when {
              !isAnswered -> MaterialTheme.colorScheme.outline
              isCorrectOpt -> MaterialTheme.colorScheme.tertiary
              isChosen -> MaterialTheme.colorScheme.error
              else -> MaterialTheme.colorScheme.outlineVariant
            },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "quiz_opt_border",
          )

          Surface(
            shape = MaterialTheme.shapes.medium,
            color = bg,
            border = BorderStroke(if (isAnswered && (isCorrectOpt || isChosen)) 2.dp else 1.dp, border),
            modifier = Modifier
              .fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .clickable(enabled = !isAnswered) { onSubmitMultipleChoice(option) }
              .testTag("quiz_option_$idx"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = option,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              if (isAnswered && isCorrectOpt) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Correct",
                  tint = MaterialTheme.colorScheme.tertiary,
                )
              } else if (isAnswered && isChosen) {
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

    // Feedback & Next
    AnimatedVisibility(visible = feedback != null) {
      if (feedback != null) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = if (feedback.isCorrect) {
              MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
            } else {
              MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
            },
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (feedback.isCorrect) {
                    "Exact ! (${question.correctAnswer})"
                  } else {
                    "Correct answer: ${question.correctAnswer}"
                  },
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                if (ttsAvailable) {
                  IconButton(
                    onClick = { onSpeakText(question.correctAnswer, "quiz_fb_${quiz.currentIndex}") },
                    modifier = Modifier.size(36.dp),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                      contentDescription = stringResource(R.string.speak_cd),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
              if (feedback.accentHint != null) {
                Text(
                  text = feedback.accentHint,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
              Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Button(
            onClick = onAdvanceQuestion,
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("quiz_next_button"),
            shape = MaterialTheme.shapes.medium,
          ) {
            val isLast = quiz.currentIndex + 1 >= quiz.questions.size
            Text(if (isLast) "Finish & See Results" else "Next Question")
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
}

@Composable
private fun QuizResultsContent(
  quiz: QuizSessionState,
  onRetake: () -> Unit,
  onResetToSetup: () -> Unit,
  onOpenVerbTable: (String) -> Unit,
  onStudyMissedInFlashcards: (List<String>) -> Unit,
) {
  val total = quiz.records.size.coerceAtLeast(1)
  val score = quiz.scoreCount
  val pct = (score * 100) / total
  val missedVerbs = quiz.records.filter { !it.isCorrect }.map { it.question.infinitive }.distinct()

  val praise = when {
    pct >= 90 -> "Magnifique ! Mastery level!"
    pct >= 70 -> "Très bien ! Solid progress."
    pct >= 50 -> "Bon effort ! Review the tricky stems."
    else -> "Courage ! Practice makes fluent."
  }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    ElevatedCard(
      shape = MaterialTheme.shapes.large,
      colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.EmojiEvents,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(44.dp),
        )
        Text(
          text = "$score / $total ($pct%)",
          style = MaterialTheme.typography.displayMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = praise,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onResetToSetup,
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
          ) {
            Text("Settings")
          }
          Button(
            onClick = onRetake,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("retake_quiz_button"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retake")
          }
        }

        if (missedVerbs.isNotEmpty()) {
          OutlinedButton(
            onClick = { onStudyMissedInFlashcards(missedVerbs) },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Review ${missedVerbs.size} Missed Verb(s) in Flashcards")
          }
        }
      }
    }

    Text(
      text = "Answer Breakdown",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    quiz.records.forEachIndexed { idx, rec ->
      OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
          1.dp,
          if (rec.isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenVerbTable(rec.question.infinitive) },
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "${idx + 1}. ${rec.question.infinitive} • ${rec.question.tense.frenchName}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Expected: ${rec.question.correctAnswer}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (!rec.isCorrect) {
              Text(
                text = "Your answer: ${rec.userAnswer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
              )
            }
          }
          Icon(
            imageVector = if (rec.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
            contentDescription = if (rec.isCorrect) "Correct" else "Incorrect",
            tint = if (rec.isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}
