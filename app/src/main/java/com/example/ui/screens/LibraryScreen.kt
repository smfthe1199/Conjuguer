package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.conjugation.FrenchConjugationEngine
import com.example.domain.conjugation.FrenchVerbLexicon
import com.example.domain.model.Auxiliary
import com.example.domain.model.ConjugationLookupResult
import com.example.domain.model.VerbCategory
import com.example.domain.model.VerbGroup
import com.example.domain.model.VerbLexiconEntry
import com.example.ui.ConjuguerUiState

@Composable
fun LibraryScreen(
  uiState: ConjuguerUiState,
  onSelectCategory: (VerbCategory?) -> Unit,
  onSelectSavedFilter: () -> Unit,
  onSearchChanged: (String) -> Unit,
  onOpenVerb: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredVerbs = remember(
    uiState.selectedLibraryCategory,
    uiState.showSavedInLibrary,
    uiState.librarySearchQuery,
    uiState.savedVerbs,
  ) {
    val base: List<VerbLexiconEntry> = when {
      uiState.showSavedInLibrary -> {
        uiState.savedVerbs.sorted().map { savedVerb ->
          FrenchVerbLexicon.findExactOrAccentFolded(savedVerb) ?: run {
            val lookup = FrenchConjugationEngine.conjugate(savedVerb)
            if (lookup is ConjugationLookupResult.Success) {
              VerbLexiconEntry(
                infinitive = lookup.verb.displayInfinitive,
                english = lookup.verb.englishTranslation,
                group = lookup.verb.group,
                auxiliary = lookup.verb.auxiliary,
                defaultReflexive = lookup.verb.isReflexive,
              )
            } else {
              VerbLexiconEntry(savedVerb, "French verb", VerbGroup.GROUP_1)
            }
          }
        }
      }
      uiState.selectedLibraryCategory != null -> {
        FrenchVerbLexicon.entries.filter { uiState.selectedLibraryCategory in it.categories }
      }
      else -> FrenchVerbLexicon.entries
    }

    val q = FrenchVerbLexicon.stripAccents(uiState.librarySearchQuery.trim().lowercase())
    if (q.isEmpty()) {
      base
    } else {
      base.filter { entry ->
        FrenchVerbLexicon.stripAccents(entry.infinitive.lowercase()).contains(q) ||
          entry.english.lowercase().contains(q)
      }
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.library_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Browse essential French verbs, stem-changers, être verbs, and your saved list.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Recent lookups strip
      if (uiState.recentVerbs.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "Recent",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(uiState.recentVerbs) { recent ->
                Surface(
                  onClick = { onOpenVerb(recent) },
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerHigh,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Text(
                    text = recent,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Filter search box
      item {
        OutlinedTextField(
          value = uiState.librarySearchQuery,
          onValueChange = onSearchChanged,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("library_search_input"),
          placeholder = { Text("Filter library by French or English…") },
          leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null)
          },
          trailingIcon = {
            if (uiState.librarySearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChanged("") }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear filter")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
        )
      }

      // Category chips
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            FilterChip(
              selected = !uiState.showSavedInLibrary && uiState.selectedLibraryCategory == null,
              onClick = { onSelectCategory(null) },
              label = { Text("All (${FrenchVerbLexicon.entries.size})") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
          }
          item {
            FilterChip(
              selected = uiState.showSavedInLibrary,
              onClick = onSelectSavedFilter,
              label = { Text("Saved (${uiState.savedVerbs.size})") },
              leadingIcon = {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              modifier = Modifier.testTag("library_saved_filter"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
              ),
            )
          }
          items(VerbCategory.entries) { category ->
            FilterChip(
              selected = !uiState.showSavedInLibrary && uiState.selectedLibraryCategory == category,
              onClick = { onSelectCategory(category) },
              label = { Text(category.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            )
          }
        }
      }

      if (filteredVerbs.isEmpty()) {
        item {
          OutlinedCard(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.outlinedCardColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = if (uiState.showSavedInLibrary) "No saved verbs yet" else "No matching verbs",
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = if (uiState.showSavedInLibrary) {
                  "Tap the bookmark icon on any verb to keep it here for quick review."
                } else {
                  "Try clearing your filter or search for any French infinitive on the Conjugate tab."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredVerbs, key = { it.infinitive }) { entry ->
          val isSaved = entry.infinitive.lowercase() in uiState.savedVerbs
          OutlinedCard(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.outlinedCardColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .fillMaxWidth()
              .clip(MaterialTheme.shapes.medium)
              .clickable { onOpenVerb(entry.infinitive) }
              .testTag("library_verb_card_${entry.infinitive}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = entry.infinitive,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (entry.auxiliary == Auxiliary.ETRE) {
                      MaterialTheme.colorScheme.secondaryContainer
                    } else {
                      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    },
                  ) {
                    Text(
                      text = if (entry.auxiliary == Auxiliary.ETRE) "être" else entry.group.frenchLabel.substringBefore(" "),
                      style = MaterialTheme.typography.labelSmall,
                      color = if (entry.auxiliary == Auxiliary.ETRE) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                      } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                      },
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                  }
                }
                Text(
                  text = entry.english,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              IconButton(
                onClick = { onToggleBookmark(entry.infinitive) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                  contentDescription = stringResource(R.string.bookmark_cd),
                  tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}
