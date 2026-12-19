package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ContentCategory
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.BrowseScreen
import com.example.ui.screens.DemoPlayerScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.state.AppOverlay
import com.example.ui.state.BottomTab
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.PopsEntertainmentTheme
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.VoidObsidian

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            PopsEntertainmentTheme {
                PopsEntertainmentApp()
            }
        }
    }
}

@Composable
private fun PopsEntertainmentApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { event ->
            val result = snackbarHostState.showSnackbar(
                message = event.message,
                actionLabel = event.undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                event.onUndo?.invoke()
            }
        }
    }

    val overlay = uiState.activeOverlay
    val isFullScreenPlayer = overlay is AppOverlay.Player

    // Proper Back Navigation for every secondary overlay screen
    BackHandler(enabled = overlay != null) {
        viewModel.popOverlay()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        val useNavRail = maxWidth >= 600.dp && !isFullScreenPlayer

        Scaffold(
            containerColor = VoidObsidian,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = if (!useNavRail && !isFullScreenPlayer) Modifier.padding(bottom = 6.dp) else Modifier.navigationBarsPadding()
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedCard,
                        contentColor = AlabasterIvory,
                        actionColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && !isFullScreenPlayer && overlay == null) {
                    PopsBottomNavBar(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrushedGold)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && overlay == null) {
                        PopsNavRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (overlay == null) {
                            MainTabContent(uiState = uiState, viewModel = viewModel)
                        } else {
                            OverlayContent(overlay = overlay, uiState = uiState, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    Crossfade(targetState = uiState.activeTab, label = "tab_crossfade") { tab ->
        when (tab) {
            BottomTab.HOME -> HomeScreen(
                uiState = uiState,
                onSelectSection = viewModel::selectHomeSection,
                onSearchClick = viewModel::openSearch,
                onPlanClick = viewModel::openPlans,
                onItemClick = { viewModel.openDetail(it.content.id) },
                onWatchClick = { viewModel.openPlayer(it.content.id, it.watchState?.lastEpisodeId) },
                onWatchlistClick = { viewModel.toggleWatchlist(it.content.id, it.content.title) },
                onRemoveContinue = { viewModel.removeContinueWatching(it.content.id, it.content.title) },
                onSeeAllCategory = { cat ->
                    if (cat == ContentCategory.LIVE_TV) viewModel.selectTab(BottomTab.LIVE)
                    else viewModel.openBrowseCategory(cat)
                }
            )
            BottomTab.BROWSE -> BrowseScreen(
                uiState = uiState,
                onSelectCategory = viewModel::selectBrowseCategory,
                onSelectTier = viewModel::selectBrowseTier,
                onSearchClick = viewModel::openSearch,
                onItemClick = { viewModel.openDetail(it.content.id) }
            )
            BottomTab.LIVE -> LiveTvScreen(
                uiState = uiState,
                onWatchChannel = { viewModel.openPlayer(it.content.id) },
                onChannelDetail = { viewModel.openDetail(it.content.id) },
                onToggleReminder = { viewModel.toggleReminder(it.content.id, it.content.title) }
            )
            BottomTab.WATCHLIST -> WatchlistScreen(
                uiState = uiState,
                onSelectCategory = viewModel::selectWatchlistCategory,
                onItemClick = { viewModel.openDetail(it.content.id) },
                onWatchClick = { viewModel.openPlayer(it.content.id, it.watchState?.lastEpisodeId) },
                onRemoveClick = { viewModel.toggleWatchlist(it.content.id, it.content.title) },
                onExploreClick = { viewModel.selectTab(BottomTab.BROWSE) }
            )
            BottomTab.PROFILE -> ProfileScreen(
                uiState = uiState,
                onOpenPlans = viewModel::openPlans,
                onOpenAdmin = viewModel::openAdmin,
                onOpenWatchlist = { viewModel.selectTab(BottomTab.WATCHLIST) },
                onUpdateName = { viewModel.updatePreferences(displayName = it) },
                onUpdateAutoPlay = { viewModel.updatePreferences(autoPlayNext = it) },
                onUpdateDataSaver = { viewModel.updatePreferences(dataSaver = it) },
                onCycleQuality = {
                    val options = listOf("Auto", "720p HD", "1080p HD", "4K UHD")
                    val current = uiState.profile.preferredQuality
                    val next = options[(options.indexOf(current) + 1) % options.size]
                    viewModel.updatePreferences(preferredQuality = next)
                }
            )
        }
    }
}

@Composable
private fun OverlayContent(
    overlay: AppOverlay,
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    when (overlay) {
        is AppOverlay.Search -> SearchScreen(
            uiState = uiState,
            onQueryChange = viewModel::updateSearchQuery,
            onSubmitQuery = viewModel::submitSearch,
            onSelectCategory = viewModel::updateSearchCategory,
            onRemoveRecent = viewModel::removeRecentSearch,
            onClearAllRecent = viewModel::clearRecentSearches,
            onItemClick = { viewModel.openDetail(it.content.id) },
            onBackClick = viewModel::popOverlay
        )
        is AppOverlay.Detail -> {
            val item = uiState.itemById(overlay.contentId)
            if (item == null) {
                LaunchedEffect(Unit) { viewModel.popOverlay() }
            } else {
                val episodes = uiState.episodesByContent[item.content.id].orEmpty()
                val schedule = uiState.programsByChannel[item.content.id].orEmpty()
                val related = uiState.mediaItems
                    .filter { it.content.id != item.content.id && it.content.categoryEnum == item.content.categoryEnum }
                    .ifEmpty { uiState.trendingItems.filter { it.content.id != item.content.id } }
                    .take(8)

                DetailScreen(
                    item = item,
                    episodes = episodes,
                    channelSchedule = schedule,
                    relatedItems = related,
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onBackClick = viewModel::popOverlay,
                    onWatchClick = { epId -> viewModel.openPlayer(item.content.id, epId) },
                    onWatchlistClick = { viewModel.toggleWatchlist(item.content.id, item.content.title) },
                    onLikeClick = { viewModel.toggleLike(item.content.id) },
                    onReminderClick = { viewModel.toggleReminder(item.content.id, item.content.title) },
                    onShareClick = {
                        viewModel.emitMessage("Demo share link copied for \"${item.content.title}\"")
                    },
                    onRelatedClick = { rel -> viewModel.openDetail(rel.content.id) }
                )
            }
        }
        is AppOverlay.Player -> {
            val item = uiState.itemById(overlay.contentId)
            if (item == null) {
                LaunchedEffect(Unit) { viewModel.popOverlay() }
            } else {
                val activeEpisode = uiState.episodesByContent[item.content.id]
                    ?.firstOrNull { it.id == overlay.episodeId }
                DemoPlayerScreen(
                    item = item,
                    activeEpisode = activeEpisode,
                    hasPremiumAccess = uiState.hasPremiumAccess,
                    onSaveProgress = { progress, duration, epId, mins ->
                        viewModel.savePlayerProgress(item.content.id, progress, duration, epId, mins)
                    },
                    onUpgradeClick = viewModel::openPlans,
                    onBackClick = viewModel::popOverlay
                )
            }
        }
        is AppOverlay.Plans -> PlansScreen(
            activePlan = uiState.profile.planEnum,
            onSelectPlan = viewModel::selectPlan,
            onBackClick = viewModel::popOverlay
        )
        is AppOverlay.Admin -> AdminDashboardScreen(
            uiState = uiState,
            onSaveContent = viewModel::saveAdminContent,
            onDeleteContent = viewModel::deleteAdminContent,
            onResetCatalog = viewModel::resetCatalogToDefaults,
            onBackClick = viewModel::popOverlay
        )
    }
}

@Composable
private fun PopsBottomNavBar(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = VelvetCharcoal,
        contentColor = AlabasterIvory,
        tonalElevation = 0.dp
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tabFilledIcon(tab) else tabOutlinedIcon(tab),
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = GoldWash,
                    unselectedIconColor = MutedPewter,
                    unselectedTextColor = MutedPewter
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun PopsNavRail(
    activeTab: BottomTab,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        containerColor = VelvetCharcoal,
        contentColor = AlabasterIvory,
        modifier = modifier
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tabFilledIcon(tab) else tabOutlinedIcon(tab),
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ChampagneGold,
                    selectedTextColor = ChampagneGold,
                    indicatorColor = GoldWash,
                    unselectedIconColor = MutedPewter,
                    unselectedTextColor = MutedPewter
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
            )
        }
    }
}

private fun tabFilledIcon(tab: BottomTab) = when (tab) {
    BottomTab.HOME -> Icons.Rounded.Home
    BottomTab.BROWSE -> Icons.Rounded.Explore
    BottomTab.LIVE -> Icons.Rounded.LiveTv
    BottomTab.WATCHLIST -> Icons.Rounded.Bookmark
    BottomTab.PROFILE -> Icons.Rounded.Person
}

private fun tabOutlinedIcon(tab: BottomTab) = when (tab) {
    BottomTab.HOME -> Icons.Outlined.Home
    BottomTab.BROWSE -> Icons.Outlined.Explore
    BottomTab.LIVE -> Icons.Outlined.LiveTv
    BottomTab.WATCHLIST -> Icons.Outlined.BookmarkBorder
    BottomTab.PROFILE -> Icons.Outlined.Person
}
