package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun WatchlistScreen(
    uiState: MainUiState,
    onSelectCategory: (ContentCategory?) -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onWatchClick: (MediaItem) -> Unit,
    onRemoveClick: (MediaItem) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryOptions = listOf("All") + ContentCategory.entries.map { it.shortLabel }
    val selectedIdx = if (uiState.watchlistCategory == null) 0 else ContentCategory.entries.indexOf(uiState.watchlistCategory) + 1
    val items = uiState.watchlistItems

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.nav_watchlist),
                style = MaterialTheme.typography.headlineLarge,
                color = AlabasterIvory
            )
            Text(
                text = "${uiState.allWatchlistCount} saved titles on this device",
                style = MaterialTheme.typography.bodySmall,
                color = MutedPewter
            )
        }

        FilterPillRow(
            options = categoryOptions,
            selectedIndex = selectedIdx,
            onSelect = { idx ->
                onSelectCategory(if (idx == 0) null else ContentCategory.entries[idx - 1])
            },
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldWash,
                        border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.45f)),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmarks,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.watchlist_empty_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = AlabasterIvory,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.watchlist_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedPewter,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onExploreClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrushedGold,
                            contentColor = VoidObsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("watchlist_explore_button")
                    ) {
                        Text("Explore Catalog", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { "wl_${it.content.id}" }) { item ->
                    val content = item.content
                    Surface(
                        onClick = { onItemClick(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = SmokedSlate,
                        border = BorderStroke(0.75.dp, HairlineGoldSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("watchlist_item_${content.id}")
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
                                    .height(112.dp)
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
                                    if (content.isPremium) {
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${content.starRating} · ${content.releaseYear} · ${content.durationMinutes}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedPewter
                                    )
                                }
                                if (item.hasContinueProgress) {
                                    LinearProgressIndicator(
                                        progress = { item.progressFraction },
                                        color = BrushedGold,
                                        trackColor = HairlineGoldSlate,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onWatchClick(item) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BrushedGold,
                                            contentColor = VoidObsidian
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (item.hasContinueProgress) "Resume" else "Play",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    IconButton(
                                        onClick = { onRemoveClick(item) },
                                        modifier = Modifier.testTag("watchlist_remove_${content.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.BookmarkRemove,
                                            contentDescription = "Remove from Watchlist",
                                            tint = WarmParchment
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
}
