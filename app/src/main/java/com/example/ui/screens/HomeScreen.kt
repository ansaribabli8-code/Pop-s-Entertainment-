package com.example.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ContentCategory
import com.example.data.model.HomeSectionFilter
import com.example.data.model.MediaItem
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.FilterPillRow
import com.example.ui.components.HeroBannerCarousel
import com.example.ui.components.MediaCarouselRow
import com.example.ui.components.PlanStatusChip
import com.example.ui.components.PopsBrandWordmark
import com.example.ui.components.PosterCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.MainUiState
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.MutedPewter

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onSelectSection: (HomeSectionFilter) -> Unit,
    onSearchClick: () -> Unit,
    onPlanClick: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onWatchClick: (MediaItem) -> Unit,
    onWatchlistClick: (MediaItem) -> Unit,
    onRemoveContinue: (MediaItem) -> Unit,
    onSeeAllCategory: (ContentCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSection = uiState.homeSectionFilter
    val sectionLabels = HomeSectionFilter.entries.map { it.label }
    val selectedIndex = HomeSectionFilter.entries.indexOf(activeSection).coerceAtLeast(0)

    val heroItems = if (activeSection.category == null) {
        uiState.featuredItems
    } else {
        uiState.itemsForCategory(activeSection.category).take(4)
            .ifEmpty { uiState.featuredItems }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Brand Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PopsBrandWordmark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PlanStatusChip(
                        planTier = uiState.profile.planEnum,
                        onClick = onPlanClick
                    )
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.action_search),
                            tint = AlabasterIvory
                        )
                    }
                }
            }
        }

        // All 8 Sections Horizontal Switcher
        item {
            FilterPillRow(
                options = sectionLabels,
                selectedIndex = selectedIndex,
                onSelect = { onSelectSection(HomeSectionFilter.entries[it]) },
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        // Hero Carousel Banner
        item {
            HeroBannerCarousel(
                items = heroItems,
                hasPremiumAccess = uiState.hasPremiumAccess,
                onWatchClick = onWatchClick,
                onWatchlistClick = onWatchlistClick,
                onDetailClick = onItemClick
            )
            Spacer(modifier = Modifier.height(22.dp))
        }

        if (activeSection.category == null) {
            // Continue Watching
            if (uiState.continueWatchingItems.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = stringResource(R.string.section_continue_watching))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                uiState.continueWatchingItems,
                                key = { "cw_${it.content.id}" }
                            ) { item ->
                                ContinueWatchingCard(
                                    item = item,
                                    onResumeClick = { onWatchClick(item) },
                                    onRemoveClick = { onRemoveContinue(item) }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // POP'S Originals
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_originals),
                    items = uiState.itemsForCategory(ContentCategory.ORIGINALS),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.ORIGINALS) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Trending Now
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_trending),
                    items = uiState.trendingItems,
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Movies
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_movies),
                    items = uiState.itemsForCategory(ContentCategory.MOVIES),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.MOVIES) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Web Series
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_web_series),
                    items = uiState.itemsForCategory(ContentCategory.WEB_SERIES),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.WEB_SERIES) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Live TV Previews (Demo)
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_live_tv),
                    items = uiState.itemsForCategory(ContentCategory.LIVE_TV),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.LIVE_TV) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Reality Shows
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_reality),
                    items = uiState.itemsForCategory(ContentCategory.REALITY_SHOWS),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.REALITY_SHOWS) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Sports Highlights
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_sports),
                    items = uiState.itemsForCategory(ContentCategory.SPORTS),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.SPORTS) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // News Bulletins
            item {
                MediaCarouselRow(
                    title = stringResource(R.string.section_news),
                    items = uiState.itemsForCategory(ContentCategory.NEWS),
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onItemClick = onItemClick,
                    onSeeAllClick = { onSeeAllCategory(ContentCategory.NEWS) }
                )
            }
        } else {
            // Focused Section View when user selects any of the 7 category pills on Home
            val category = activeSection.category
            val filtered = uiState.itemsForCategory(category)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = category.label,
                        actionLabel = "Full Catalog",
                        onActionClick = { onSeeAllCategory(category) }
                    )
                    if (category.isBroadcastStyle) {
                        Text(
                            text = stringResource(R.string.live_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    filtered.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { item ->
                                PosterCard(
                                    item = item,
                                    hasPremiumAccess = uiState.hasPremiumAccess,
                                    onClick = { onItemClick(item) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
