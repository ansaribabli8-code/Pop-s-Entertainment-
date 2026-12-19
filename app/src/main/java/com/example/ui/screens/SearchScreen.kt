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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ContentCategory
import com.example.data.model.MediaItem
import com.example.ui.components.BadgeTag
import com.example.ui.components.CinematicArtwork
import com.example.ui.components.FilterPillRow
import com.example.ui.state.MainUiState
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DemoCrimson
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun SearchScreen(
    uiState: MainUiState,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onSelectCategory: (ContentCategory?) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearAllRecent: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val results = uiState.searchResults
    val categoryLabels = listOf("All") + ContentCategory.entries.map { it.shortLabel }
    val selectedCatIdx = if (uiState.searchCategory == null) 0 else ContentCategory.entries.indexOf(uiState.searchCategory) + 1
    val trendingTags = listOf("Velvet Empire", "Sci-Fi", "Football", "Jazz", "Originals", "News")

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Search Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("search_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = AlabasterIvory
                )
            }
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        color = MutedPewter,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = BrushedGold
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_clear),
                                tint = WarmParchment
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SmokedSlate,
                    unfocusedContainerColor = SmokedSlate,
                    focusedBorderColor = BrushedGold,
                    unfocusedBorderColor = HairlineGoldSlate,
                    focusedTextColor = AlabasterIvory,
                    unfocusedTextColor = AlabasterIvory,
                    cursorColor = ChampagneGold
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSubmitQuery(uiState.searchQuery)
                        focusManager.clearFocus()
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("search_input_field")
            )
        }

        FilterPillRow(
            options = categoryLabels,
            selectedIndex = selectedCatIdx,
            onSelect = { idx ->
                onSelectCategory(if (idx == 0) null else ContentCategory.entries[idx - 1])
            },
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Trending Queries + Recent Searches when blank
            if (uiState.searchQuery.isBlank() && uiState.searchCategory == null) {
                if (uiState.recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.titleMedium,
                                color = AlabasterIvory
                            )
                            TextButton(onClick = onClearAllRecent) {
                                Text("Clear All", color = ChampagneGold)
                            }
                        }
                    }
                    items(uiState.recentSearches, key = { "rec_${it.query}" }) { search ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSubmitQuery(search.query) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MutedPewter,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = search.query,
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmParchment,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onRemoveRecent(search.query) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Remove search",
                                    tint = MutedPewter,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Trending Topics",
                        style = MaterialTheme.typography.titleMedium,
                        color = AlabasterIvory,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        trendingTags.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { tag ->
                                    Surface(
                                        onClick = { onSubmitQuery(tag) },
                                        shape = RoundedCornerShape(100.dp),
                                        color = GoldWash,
                                        border = BorderStroke(0.75.dp, BrushedGold.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ChampagneGold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Popular Across POP'S",
                        style = MaterialTheme.typography.titleMedium,
                        color = AlabasterIvory
                    )
                }
            }

            if (results.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = BrushedGold.copy(alpha = 0.7f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = stringResource(R.string.search_empty_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = AlabasterIvory
                        )
                        Text(
                            text = stringResource(R.string.search_empty_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedPewter
                        )
                        Button(
                            onClick = {
                                onQueryChange("")
                                onSelectCategory(null)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrushedGold,
                                contentColor = VoidObsidian
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Reset Search")
                        }
                    }
                }
            } else {
                items(results, key = { "sr_${it.content.id}" }) { item ->
                    val content = item.content
                    Surface(
                        onClick = {
                            if (uiState.searchQuery.isNotBlank()) onSubmitQuery(uiState.searchQuery)
                            onItemClick(item)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SmokedSlate,
                        border = BorderStroke(0.75.dp, HairlineGoldSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_result_${content.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(110.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(10.dp)) {
                                    CinematicArtwork(
                                        artworkKey = content.artworkEnum,
                                        contentDescription = content.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BadgeTag(
                                        text = content.categoryEnum.shortLabel.uppercase(),
                                        containerColor = GoldWash,
                                        contentColor = ChampagneGold
                                    )
                                    if (content.isDemoChannel) {
                                        BadgeTag(
                                            text = "DEMO",
                                            containerColor = DemoCrimson.copy(alpha = 0.25f),
                                            contentColor = AlabasterIvory,
                                            showDot = true
                                        )
                                    } else if (content.isPremium) {
                                        BadgeTag(
                                            text = "GOLD",
                                            containerColor = BrushedGold,
                                            contentColor = VoidObsidian
                                        )
                                    }
                                }
                                Text(
                                    text = content.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AlabasterIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${content.genre} · ${content.releaseYear} · ${content.durationMinutes}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedPewter
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${content.starRating} · ${content.qualityTag}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmParchment,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
