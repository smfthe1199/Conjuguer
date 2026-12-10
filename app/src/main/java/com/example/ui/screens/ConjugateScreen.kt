package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Auxiliary
import com.example.domain.model.ConjugatedVerb
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.ConjugationRow
import com.example.domain.model.FrenchTense
import com.example.ui.ConjuguerUiState

private val FrenchAccents = listOf("é", "è", "ê", "à", "ç", "î", "ô", "ù", "û", "'")
private val QuickStarterVerbs = listOf("parler", "être", "avoir", "aller", "faire", "prendre", "finir", "se lever")

@Composable
fun ConjugateScreen(
  uiState: ConjuguerUiState,
  ttsAvailable: Boolean,
  activeUtteranceId: String?,
  onSearchChanged: (String) -> Unit,
  onAccentInsert: (String) -> Unit,
  onSubmitVerb: (String) -> Unit,
  onClearSearch: () -> Unit,
  onRandomVerb: () -> Unit,
  onSelectTense: (FrenchTense) -> Unit,
  onToggleAllTenses: () -> Unit,
  onToggleNegation: () -> Unit,
  onToggleReflexive: () -> Unit,
  onToggleHighlightEndings: () -> Unit,
  onToggleSlowAudio: () -> Unit,
  onToggleBookmark: (String) -> Unit,
  onSpeakText: (String, String) -> Unit,
  onSpeakAll: (List<Pair<String, String>>) -> Unit,
  onStopSpeaking: () -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val clipboardManager = LocalClipboardManager.current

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
      // Editorial top header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(width = 12.dp, height = 4.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
              )
              Box(
                modifier = Modifier
                  .size(width = 12.dp, height = 4.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.outline),
              )
              Box(
                modifier = Modifier
                  .size(width = 12.dp, height = 4.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.secondary),
              )
              Text(
                text = "FRENCH CONJUGATOR",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            IconButton(
              onClick = {
                keyboardController?.hide()
                onRandomVerb()
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("random_verb_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = stringResource(R.string.random_verb_cd),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      // Verb Search Input + Accent Strip + Suggestions
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = uiState.searchInput,
            onValueChange = onSearchChanged,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("verb_search_input"),
            placeholder = {
              Text(
                text = stringResource(R.string.search_hint),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (uiState.searchInput.isNotEmpty()) {
                IconButton(
                  onClick = onClearSearch,
                  modifier = Modifier.testTag("clear_search_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Clear,
                    contentDescription = stringResource(R.string.search_clear_cd),
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
              onSearch = {
                keyboardController?.hide()
                onSubmitVerb(uiState.searchInput)
              },
            ),
          )

          // French accent quick-insert bar
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Accents:",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(end = 2.dp),
            )
            FrenchAccents.forEach { accent ->
              Surface(
                onClick = { onAccentInsert(accent) },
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

          // Autocomplete suggestions card
          AnimatedVisibility(visible = uiState.showSuggestions && uiState.suggestions.isNotEmpty()) {
            ElevatedCard(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface,
              ),
              elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                uiState.suggestions.forEachIndexed { idx, entry ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        keyboardController?.hide()
                        onSubmitVerb(entry.infinitive)
                      }
                      .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = entry.infinitive,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = entry.english,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    ) {
                      Text(
                        text = entry.group.frenchLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                  if (idx < uiState.suggestions.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                  }
                }
              }
            }
          }

          // Quick starter chips
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(QuickStarterVerbs) { verb ->
              val isSelected = uiState.activeVerbQuery.equals(verb, ignoreCase = true)
              FilterChip(
                selected = isSelected,
                onClick = {
                  keyboardController?.hide()
                  onSubmitVerb(verb)
                },
                label = { Text(verb) },
                modifier = Modifier.testTag("quick_verb_$verb"),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
              )
            }
          }
        }
      }

      // Main Result Area
      when (val result = uiState.lookupResult) {
        is ConjugationLookupResult.NotFound -> {
          item {
            NotFoundVerbCard(
              query = result.query,
              suggestions = result.suggestions,
              onSelectVerb = {
                keyboardController?.hide()
                onSubmitVerb(it)
              },
            )
          }
        }

        is ConjugationLookupResult.Success -> {
          val verb = result.verb
          val isSaved = verb.displayInfinitive.lowercase() in uiState.savedVerbs ||
            verb.infinitive.lowercase() in uiState.savedVerbs

          item {
            VerbHeroCard(
              verb = verb,
              isSaved = isSaved,
              ttsAvailable = ttsAvailable,
              isSpeakingHeader = activeUtteranceId == "hero_${verb.displayInfinitive}",
              onToggleBookmark = { onToggleBookmark(verb.displayInfinitive) },
              onToggleReflexive = onToggleReflexive,
              onSpeakInfinitive = {
                onSpeakText(verb.displayInfinitive, "hero_${verb.displayInfinitive}")
              },
            )
          }

          // Learner convenience toggles
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = uiState.isNegative,
                onClick = onToggleNegation,
                label = { Text(stringResource(R.string.negation_label)) },
                leadingIcon = if (uiState.isNegative) {
                  { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else {
                  null
                },
                modifier = Modifier.testTag("negation_toggle"),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
              )
              FilterChip(
                selected = uiState.highlightEndings,
                onClick = onToggleHighlightEndings,
                label = { Text(stringResource(R.string.highlight_endings_label)) },
                leadingIcon = {
                  Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("highlight_endings_toggle"),
              )
              FilterChip(
                selected = uiState.showAllTenses,
                onClick = onToggleAllTenses,
                label = { Text("All tenses") },
                leadingIcon = {
                  Icon(Icons.Rounded.ViewAgenda, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("all_tenses_toggle"),
              )
              if (ttsAvailable) {
                FilterChip(
                  selected = uiState.slowAudio,
                  onClick = onToggleSlowAudio,
                  label = { Text(stringResource(R.string.slow_speech_label)) },
                  leadingIcon = {
                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                  },
                )
              }
            }
          }

          // Tense selector strip (single-tense mode)
          if (!uiState.showAllTenses) {
            item {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(verb.tenses.keys.toList()) { tense ->
                  val selected = tense == uiState.selectedTense
                  FilterChip(
                    selected = selected,
                    onClick = { onSelectTense(tense) },
                    label = { Text(tense.frenchName) },
                    modifier = Modifier.testTag("tense_chip_${tense.name}"),
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                  )
                }
              }
            }

            item {
              AnimatedContent(
                targetState = Triple(verb.displayInfinitive, uiState.selectedTense, uiState.isNegative),
                transitionSpec = {
                  fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith fadeOut()
                },
                label = "conjugation_table_transition",
              ) { (_, tense, isNeg) ->
                val rows = verb.tenses[tense].orEmpty()
                ConjugationTableCard(
                  tense = tense,
                  rows = rows,
                  isNegative = isNeg,
                  highlightEndings = uiState.highlightEndings,
                  ttsAvailable = ttsAvailable,
                  activeUtteranceId = activeUtteranceId,
                  onRowSpeak = { row, text ->
                    onSpeakText(text, "row_${tense.name}_${row.personIndex}")
                  },
                  onRowCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    onShowMessage("Copied “$text”")
                  },
                  onListenAll = {
                    val items = rows.map { row ->
                      val text = if (isNeg) row.fullNegative else row.fullAffirmative
                      "row_${tense.name}_${row.personIndex}" to text
                    }
                    onSpeakAll(items)
                  },
                  onStopSpeaking = onStopSpeaking,
                )
              }
            }
          } else {
            // All Tenses Overview
            items(verb.tenses.entries.toList(), key = { it.key.name }) { (tense, rows) ->
              ConjugationTableCard(
                tense = tense,
                rows = rows,
                isNegative = uiState.isNegative,
                highlightEndings = uiState.highlightEndings,
                ttsAvailable = ttsAvailable,
                activeUtteranceId = activeUtteranceId,
                onRowSpeak = { row, text ->
                  onSpeakText(text, "row_${tense.name}_${row.personIndex}")
                },
                onRowCopy = { text ->
                  clipboardManager.setText(AnnotatedString(text))
                  onShowMessage("Copied “$text”")
                },
                onListenAll = {
                  val items = rows.map { row ->
                    val text = if (uiState.isNegative) row.fullNegative else row.fullAffirmative
                    "row_${tense.name}_${row.personIndex}" to text
                  }
                  onSpeakAll(items)
                },
                onStopSpeaking = onStopSpeaking,
              )
            }
          }

          // Participles & Example Sentence Card
          item {
            ParticiplesAndExampleCard(
              verb = verb,
              ttsAvailable = ttsAvailable,
              isSpeakingExample = activeUtteranceId == "example_${verb.displayInfinitive}",
              onSpeakExample = {
                onSpeakText(verb.exampleFrench, "example_${verb.displayInfinitive}")
              },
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
private fun VerbHeroCard(
  verb: ConjugatedVerb,
  isSaved: Boolean,
  ttsAvailable: Boolean,
  isSpeakingHeader: Boolean,
  onToggleBookmark: () -> Unit,
  onToggleReflexive: () -> Unit,
  onSpeakInfinitive: () -> Unit,
) {
  ElevatedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = verb.displayInfinitive,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = verb.englishTranslation,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (ttsAvailable) {
            IconButton(
              onClick = onSpeakInfinitive,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = if (isSpeakingHeader) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.speak_cd),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("bookmark_verb_button"),
          ) {
            Icon(
              imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.bookmark_cd),
              tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Badges Row
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = verb.group.frenchLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }

        val isEtre = verb.auxiliary == Auxiliary.ETRE
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isEtre) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
          Text(
            text = "aux: ${verb.auxiliary.label}",
            style = MaterialTheme.typography.labelMedium,
            color = if (isEtre) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }

        if (verb.canToggleReflexive) {
          AssistChip(
            onClick = onToggleReflexive,
            label = { Text(if (verb.isReflexive) "Reflexive: ON" else "Make reflexive (se)") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("reflexive_toggle"),
            colors = AssistChipDefaults.assistChipColors(
              containerColor = if (verb.isReflexive) {
                MaterialTheme.colorScheme.tertiaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceContainer
              },
            ),
          )
        }
      }

      // Learner Tip Banner
      if (verb.learnerTip.isNotBlank()) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Lightbulb,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
            )
            Text(
              text = verb.learnerTip,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ConjugationTableCard(
  tense: FrenchTense,
  rows: List<ConjugationRow>,
  isNegative: Boolean,
  highlightEndings: Boolean,
  ttsAvailable: Boolean,
  activeUtteranceId: String?,
  onRowSpeak: (ConjugationRow, String) -> Unit,
  onRowCopy: (String) -> Unit,
  onListenAll: () -> Unit,
  onStopSpeaking: () -> Unit,
) {
  val isSpeakingThisTense = activeUtteranceId?.startsWith("row_${tense.name}_") == true

  OutlinedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.outlinedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Card Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceContainerLow)
          .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = tense.frenchName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = tense.englishHint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (ttsAvailable && rows.isNotEmpty()) {
          TextButton(
            onClick = if (isSpeakingThisTense) onStopSpeaking else onListenAll,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = if (isSpeakingThisTense) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isSpeakingThisTense) "Stop" else stringResource(R.string.speak_all_label))
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      rows.forEachIndexed { idx, row ->
        val displayText = if (isNegative) row.fullNegative else row.fullAffirmative
        val utteranceId = "row_${tense.name}_${row.personIndex}"
        val isRowSpeaking = activeUtteranceId == utteranceId
        val rowBg = if (isRowSpeaking) {
          MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else if (idx % 2 == 1) {
          MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
        } else {
          MaterialTheme.colorScheme.surface
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable {
              if (ttsAvailable) {
                onRowSpeak(row, displayText)
              } else {
                onRowCopy(displayText)
              }
            }
            .padding(horizontal = 18.dp, vertical = 13.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val styledForm = buildStyledConjugation(
            row = row,
            isNegative = isNegative,
            highlightEndings = highlightEndings,
            stemColor = MaterialTheme.colorScheme.onSurface,
            endingColor = MaterialTheme.colorScheme.secondary,
            negationColor = MaterialTheme.colorScheme.primary,
          )

          Text(
            text = styledForm,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
          )

          if (ttsAvailable) {
            IconButton(
              onClick = { onRowSpeak(row, displayText) },
              modifier = Modifier.size(36.dp),
            ) {
              Icon(
                imageVector = if (isRowSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.speak_cd),
                tint = if (isRowSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
        if (idx < rows.lastIndex) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        }
      }
    }
  }
}

@Composable
private fun buildStyledConjugation(
  row: ConjugationRow,
  isNegative: Boolean,
  highlightEndings: Boolean,
  stemColor: androidx.compose.ui.graphics.Color,
  endingColor: androidx.compose.ui.graphics.Color,
  negationColor: androidx.compose.ui.graphics.Color,
): AnnotatedString {
  if (!highlightEndings) {
    return AnnotatedString(if (isNegative) row.fullNegative else row.fullAffirmative)
  }
  return if (!isNegative) {
    buildAnnotatedString {
      withStyle(SpanStyle(color = stemColor)) {
        append(row.affirmativeStemPart)
      }
      if (row.affirmativeEndingPart.isNotEmpty()) {
        withStyle(SpanStyle(color = endingColor, fontWeight = FontWeight.Bold)) {
          append(row.affirmativeEndingPart)
        }
      }
    }
  } else {
    val full = row.fullNegative
    buildAnnotatedString {
      val neIdx = full.indexOf(" ne ")
      val nPrimeIdx = full.indexOf(" n'")
      val pasIdx = full.lastIndexOf(" pas")
      if (pasIdx >= 0 && (neIdx >= 0 || nPrimeIdx >= 0 || full.startsWith("ne ") || full.startsWith("n'"))) {
        val startNeg = when {
          full.startsWith("ne ") -> 0
          full.startsWith("n'") -> 0
          neIdx >= 0 -> neIdx + 1
          else -> nPrimeIdx + 1
        }
        val negTokenLen = if (full.substring(startNeg).startsWith("n'")) 2 else 2
        withStyle(SpanStyle(color = stemColor)) {
          append(full.substring(0, startNeg))
        }
        withStyle(SpanStyle(color = negationColor, fontWeight = FontWeight.Bold)) {
          append(full.substring(startNeg, startNeg + negTokenLen))
        }
        withStyle(SpanStyle(color = stemColor)) {
          append(full.substring(startNeg + negTokenLen, pasIdx))
        }
        withStyle(SpanStyle(color = negationColor, fontWeight = FontWeight.Bold)) {
          append(full.substring(pasIdx, pasIdx + 4))
        }
        withStyle(SpanStyle(color = stemColor)) {
          append(full.substring(pasIdx + 4))
        }
      } else {
        append(full)
      }
    }
  }
}

@Composable
private fun ParticiplesAndExampleCard(
  verb: ConjugatedVerb,
  ttsAvailable: Boolean,
  isSpeakingExample: Boolean,
  onSpeakExample: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "Participles & Usage",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ParticiplePill(
          label = "Participe présent",
          value = verb.presentParticiple,
          modifier = Modifier.weight(1f),
        )
        ParticiplePill(
          label = "Participe passé",
          value = verb.pastParticiple,
          modifier = Modifier.weight(1f),
        )
        ParticiplePill(
          label = "Gérondif",
          value = verb.gerund,
          modifier = Modifier.weight(1f),
        )
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "“${verb.exampleFrench}”",
              style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = verb.exampleEnglish,
              style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (ttsAvailable) {
            IconButton(
              onClick = onSpeakExample,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                imageVector = if (isSpeakingExample) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.speak_cd),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ParticiplePill(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun NotFoundVerbCard(
  query: String,
  suggestions: List<com.example.domain.model.VerbLexiconEntry>,
  onSelectVerb: (String) -> Unit,
) {
  OutlinedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.outlinedCardColors(
      containerColor = MaterialTheme.colorScheme.surface,
    ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_study_banner_1796933300175),
        contentDescription = stringResource(R.string.study_banner_cd),
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp),
        contentScale = ContentScale.Crop,
      )

      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = if (query.isBlank()) {
            stringResource(R.string.empty_conjugate_title)
          } else {
            "Try a French infinitive (-er, -ir, -re, -oir)"
          },
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.empty_conjugate_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (suggestions.isNotEmpty()) {
          Text(
            text = "Did you mean:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
          ) {
            items(suggestions) { entry ->
              AssistChip(
                onClick = { onSelectVerb(entry.infinitive) },
                label = { Text("${entry.infinitive} (${entry.english.substringBefore(",")})") },
              )
            }
          }
        }
      }
    }
  }
}
