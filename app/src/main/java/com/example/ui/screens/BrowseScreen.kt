package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ContentCategory
import com.example.data.model.MediaItem
import com.example.data.model.TierFilter
import com.example.ui.components.FilterPillRow
import com.example.ui.components.PosterCard
import com.example.ui.state.MainUiState
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian

@Composable
fun BrowseScreen(
    uiState: MainUiState,
    onSelectCategory: (ContentCategory?) -> Unit,
    onSelectTier: (TierFilter) -> Unit,
    onSearchClick: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryOptions = listOf("All") + ContentCategory.entries.map { it.label }
    val selectedCatIdx = if (uiState.browseCategory == null) 0 else ContentCategory.entries.indexOf(uiState.browseCategory) + 1
    val items = uiState.filteredBrowseItems

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.browse_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = AlabasterIvory
                        )
                        Text(
                            text = "${items.size} curated titles available locally",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                    }
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("browse_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = ChampagneGold
                        )
                    }
                }
            }

            // Editorial Category Directory Tiles
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ContentCategory.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                val selected = uiState.browseCategory == cat
                                val count = uiState.itemsForCategory(cat).size
                                Surface(
                                    onClick = { onSelectCategory(if (selected) null else cat) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldWash else SmokedSlate,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) BrushedGold else HairlineGoldSlate
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(58.dp)
                                        .testTag("browse_cat_${cat.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(cat),
                                            contentDescription = null,
                                            tint = if (selected) ChampagneGold else BrushedGold.copy(alpha = 0.85f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = cat.shortLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (selected) ChampagneGold else AlabasterIvory,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "$count titles",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedPewter
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // Tier filter strip + quick pill row
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TierFilter.entries.forEach { tier ->
                            val selected = uiState.browseTierFilter == tier
                            Surface(
                                onClick = { onSelectTier(tier) },
                                shape = RoundedCornerShape(100.dp),
                                color = if (selected) BrushedGold else SmokedSlate,
                                border = BorderStroke(1.dp, if (selected) ChampagneGold else HairlineGoldSlate),
                                modifier = Modifier.testTag("browse_tier_${tier.name.lowercase()}")
                            ) {
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) VoidObsidian else AlabasterIvory,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    FilterPillRow(
                        options = categoryOptions,
                        selectedIndex = selectedCatIdx,
                        onSelect = { idx ->
                            onSelectCategory(if (idx == 0) null else ContentCategory.entries[idx - 1])
                        },
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                }
            }

            items(items, key = { "browse_${it.content.id}" }) { item ->
                PosterCard(
                    item = item,
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

fun categoryIcon(category: ContentCategory) = when (category) {
    ContentCategory.MOVIES -> Icons.Rounded.Movie
    ContentCategory.WEB_SERIES -> Icons.Rounded.Tv
    ContentCategory.LIVE_TV -> Icons.Rounded.LiveTv
    ContentCategory.REALITY_SHOWS -> Icons.Rounded.Stars
    ContentCategory.NEWS -> Icons.Rounded.Newspaper
    ContentCategory.SPORTS -> Icons.Rounded.SportsSoccer
    ContentCategory.ORIGINALS -> Icons.Rounded.AutoAwesome
}
