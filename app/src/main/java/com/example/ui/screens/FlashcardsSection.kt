package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.FrenchTense
import com.example.domain.study.FlashcardDeckFilter
import com.example.domain.study.FlashcardItem
import com.example.domain.study.FlashcardSessionState

private val FlashcardTenses = listOf<FrenchTense?>(
  null,
  FrenchTense.PRESENT,
  FrenchTense.PASSE_COMPOSE,
  FrenchTense.IMPARFAIT,
  FrenchTense.FUTUR_SIMPLE,
  FrenchTense.SUBJONCTIF,
)

@Composable
fun FlashcardsSection(
  state: FlashcardSessionState,
  ttsAvailable: Boolean,
  onSelectDeck: (FlashcardDeckFilter) -> Unit,
  onSelectTense: (FrenchTense?) -> Unit,
  onFlipCard: () -> Unit,
  onMarkMastered: () -> Unit,
  onMarkStillLearning: () -> Unit,
  onRestartDeck: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Deck filter chips
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(FlashcardDeckFilter.entries) { filter ->
        FilterChip(
          selected = state.deckFilter == filter,
          onClick = { onSelectDeck(filter) },
          label = { Text(filter.label) },
          modifier = Modifier.testTag("flashcard_deck_${filter.name.lowercase()}"),
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
          ),
        )
      }
    }

    // Tense focus chips
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(FlashcardTenses) { tense ->
        FilterChip(
          selected = state.tenseFilter == tense,
          onClick = { onSelectTense(tense) },
          label = { Text(tense?.frenchName ?: "Mixed Tenses") },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
          ),
        )
      }
    }

    // Deck progress bar
    val totalUnique = state.cards.map { it.infinitive }.distinct().size.coerceAtLeast(1)
    val masteredCount = state.masteredIds.size
    val progress = (masteredCount.toFloat() / state.cards.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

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
            text = if (state.isComplete) {
              "Deck mastered! ($masteredCount cards)"
            } else {
              "Card ${state.currentIndex + 1} of ${state.cards.size} • $masteredCount mastered"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          IconButton(
            onClick = onRestartDeck,
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Shuffle,
              contentDescription = "Shuffle deck",
              tint = MaterialTheme.colorScheme.primary,
            )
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

    if (state.isComplete || state.currentCard == null) {
      ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(46.dp),
          )
          Text(
            text = "Bravo ! Deck Complete",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "You mastered $masteredCount flashcard(s) across $totalUnique verb(s) in ${state.reviewedCount} reviews.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Button(
            onClick = onRestartDeck,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("flashcard_restart_button"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Shuffle & Study Again")
          }
        }
      }
    } else {
      val card = state.currentCard!!
      FlippingFlashcard(
        card = card,
        isFlipped = state.isFlipped,
        ttsAvailable = ttsAvailable,
        onFlip = onFlipCard,
        onSpeakText = onSpeakText,
        onOpenVerbTable = onOpenVerbTable,
      )

      // Interactive Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onMarkStillLearning,
          modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .testTag("flashcard_still_learning"),
          shape = MaterialTheme.shapes.medium,
        ) {
          Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Still Learning")
        }

        Button(
          onClick = onMarkMastered,
          modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .testTag("flashcard_know_it"),
          shape = MaterialTheme.shapes.medium,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
          ),
        ) {
          Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Know It")
        }
      }

      TextButton(
        onClick = onFlipCard,
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("flashcard_flip_button"),
      ) {
        Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (state.isFlipped) "Show Front Prompt" else "Tap Card or Here to Flip")
      }
    }
  }
}

@Composable
private fun FlippingFlashcard(
  card: FlashcardItem,
  isFlipped: Boolean,
  ttsAvailable: Boolean,
  onFlip: () -> Unit,
  onSpeakText: (String, String) -> Unit,
  onOpenVerbTable: (String) -> Unit,
) {
  val rotation by animateFloatAsState(
    targetValue = if (isFlipped) 180f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioLowBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "flashcard_flip_rotation",
  )
  val density = LocalDensity.current.density

  ElevatedCard(
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.elevatedCardColors(
      containerColor = if (rotation <= 90f) {
        MaterialTheme.colorScheme.surface
      } else {
        MaterialTheme.colorScheme.surfaceContainerLow
      },
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 310.dp)
      .graphicsLayer {
        rotationY = rotation
        cameraDistance = 14f * density
      }
      .clip(MaterialTheme.shapes.extraLarge)
      .clickable { onFlip() }
      .testTag("flashcard_card"),
  ) {
    if (rotation <= 90f) {
      // Front Face
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 310.dp)
          .padding(22.dp),
        verticalArrangement = Arrangement.SpaceBetween,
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
                text = card.tense.frenchName,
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
                text = "aux: ${card.auxiliaryLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }

          if (ttsAvailable) {
            IconButton(
              onClick = { onSpeakText(card.infinitive, "fc_front_${card.id}") },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.speak_cd),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = card.infinitive,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = card.english,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = "Conjugate for: ${card.promptSubject}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Flip,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Tap to reveal answer & full tense",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    } else {
      // Back Face (counter-rotated 180° so text is readable)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 310.dp)
          .graphicsLayer { rotationY = 180f }
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${card.infinitive} • ${card.tense.frenchName}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (ttsAvailable) {
              IconButton(
                onClick = { onSpeakText(card.targetForm, "fc_back_${card.id}") },
                modifier = Modifier.size(36.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = stringResource(R.string.speak_cd),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
            TextButton(onClick = { onOpenVerbTable(card.infinitive) }) {
              Text("Inspect")
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.tertiaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = card.targetForm,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          )
        }

        // Compact all-person reference inside card back
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            card.allTenseRows.forEachIndexed { idx, row ->
              val isTarget = row.fullAffirmative == card.targetForm
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(
                    if (isTarget) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surface,
                  )
                  .padding(horizontal = 6.dp, vertical = 3.dp),
              ) {
                Text(
                  text = row.fullAffirmative,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isTarget) FontWeight.Bold else FontWeight.Normal,
                  ),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              if (idx < card.allTenseRows.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
              }
            }
          }
        }

        if (card.exampleFrench.isNotBlank()) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "“${card.exampleFrench}”",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = card.exampleEnglish,
              style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
