package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PopsDatabase
import com.example.data.model.AdminStats
import com.example.data.model.ChannelProgramEntity
import com.example.data.model.ContentCategory
import com.example.data.model.ContentEntity
import com.example.data.model.EpisodeEntity
import com.example.data.model.HomeSectionFilter
import com.example.data.model.MediaItem
import com.example.data.model.PlanTier
import com.example.data.model.RecentSearchEntity
import com.example.data.model.TierFilter
import com.example.data.model.UserProfileEntity
import com.example.data.repository.EntertainmentRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BottomTab(val label: String) {
    HOME("Home"),
    BROWSE("Browse"),
    LIVE("Live TV"),
    WATCHLIST("Watchlist"),
    PROFILE("Profile")
}

sealed interface AppOverlay {
    data class Detail(val contentId: String) : AppOverlay
    data class Player(val contentId: String, val episodeId: String? = null) : AppOverlay
    data object Search : AppOverlay
    data object Plans : AppOverlay
    data object Admin : AppOverlay
}

data class SnackbarEvent(
    val message: String,
    val undoLabel: String? = null,
    val onUndo: (() -> Unit)? = null
)

data class MainUiState(
    val isLoading: Boolean = true,
    val mediaItems: List<MediaItem> = emptyList(),
    val episodesByContent: Map<String, List<EpisodeEntity>> = emptyMap(),
    val programsByChannel: Map<String, List<ChannelProgramEntity>> = emptyMap(),
    val profile: UserProfileEntity = UserProfileEntity(),
    val recentSearches: List<RecentSearchEntity> = emptyList(),
    val activeTab: BottomTab = BottomTab.HOME,
    val homeSectionFilter: HomeSectionFilter = HomeSectionFilter.HOME,
    val browseCategory: ContentCategory? = null,
    val browseTierFilter: TierFilter = TierFilter.ALL,
    val watchlistCategory: ContentCategory? = null,
    val searchQuery: String = "",
    val searchCategory: ContentCategory? = null,
    val backStack: List<AppOverlay> = emptyList()
) {
    val activeOverlay: AppOverlay? get() = backStack.lastOrNull()
    val hasPremiumAccess: Boolean get() = profile.planEnum.includesPremium

    val featuredItems: List<MediaItem>
        get() = mediaItems.filter { it.content.isFeatured }.ifEmpty { mediaItems.take(3) }

    val continueWatchingItems: List<MediaItem>
        get() = mediaItems
            .filter { it.hasContinueProgress }
            .sortedByDescending { it.watchState?.lastWatchedAt ?: 0L }

    val watchlistItems: List<MediaItem>
        get() = mediaItems
            .filter { it.isWatchlisted }
            .filter { watchlistCategory == null || it.content.categoryEnum == watchlistCategory }

    val allWatchlistCount: Int
        get() = mediaItems.count { it.isWatchlisted }

    val trendingItems: List<MediaItem>
        get() = mediaItems.sortedByDescending { it.content.viewCount }.take(10)

    val liveChannels: List<MediaItem>
        get() = mediaItems.filter {
            it.content.isDemoChannel || it.content.categoryEnum == ContentCategory.LIVE_TV
        }

    fun itemsForCategory(category: ContentCategory): List<MediaItem> =
        mediaItems.filter { it.content.categoryEnum == category }

    val filteredBrowseItems: List<MediaItem>
        get() = mediaItems
            .filter { browseCategory == null || it.content.categoryEnum == browseCategory }
            .filter {
                when (browseTierFilter) {
                    TierFilter.ALL -> true
                    TierFilter.FREE -> !it.content.isPremium
                    TierFilter.PREMIUM -> it.content.isPremium
                }
            }

    val searchResults: List<MediaItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return mediaItems
                .filter { searchCategory == null || it.content.categoryEnum == searchCategory }
                .filter { item ->
                    if (q.isEmpty()) true else {
                        val c = item.content
                        c.title.lowercase().contains(q) ||
                            c.genre.lowercase().contains(q) ||
                            c.synopsis.lowercase().contains(q) ||
                            c.castMembers.lowercase().contains(q) ||
                            c.director.lowercase().contains(q) ||
                            c.categoryEnum.label.lowercase().contains(q) ||
                            c.releaseYear.toString().contains(q)
                    }
                }
        }

    val adminStats: AdminStats
        get() {
            val breakdown = ContentCategory.entries.map { cat ->
                cat to mediaItems.count { it.content.categoryEnum == cat }
            }
            return AdminStats(
                totalTitles = mediaItems.size,
                originalsCount = mediaItems.count { it.content.isOriginal },
                premiumCount = mediaItems.count { it.content.isPremium },
                demoChannelsCount = mediaItems.count { it.content.isDemoChannel },
                watchlistSaves = mediaItems.count { it.isWatchlisted },
                totalDemoViews = mediaItems.sumOf { it.content.viewCount },
                categoryBreakdown = breakdown
            )
        }

    fun itemById(id: String): MediaItem? = mediaItems.firstOrNull { it.content.id == id }
}

private data class LocalNavState(
    val activeTab: BottomTab = BottomTab.HOME,
    val homeSectionFilter: HomeSectionFilter = HomeSectionFilter.HOME,
    val browseCategory: ContentCategory? = null,
    val browseTierFilter: TierFilter = TierFilter.ALL,
    val watchlistCategory: ContentCategory? = null,
    val searchQuery: String = "",
    val searchCategory: ContentCategory? = null,
    val backStack: List<AppOverlay> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = PopsDatabase.getInstance(application).popsDao()
    private val repository = EntertainmentRepository(dao)

    private val navState = MutableStateFlow(LocalNavState())
    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val catalogFlow = combine(
        repository.allContent,
        repository.allWatchStates,
        repository.allEpisodes,
        repository.allChannelPrograms
    ) { contents, watchStates, episodes, programs ->
        val stateMap = watchStates.associateBy { it.contentId }
        val mediaItems = contents.map { MediaItem(it, stateMap[it.id]) }
        Triple(mediaItems, episodes.groupBy { it.contentId }, programs.groupBy { it.channelId })
    }

    private val metaFlow = combine(
        repository.userProfile,
        repository.recentSearches,
        navState
    ) { profile, searches, nav ->
        Triple(profile ?: UserProfileEntity(), searches, nav)
    }

    val uiState: StateFlow<MainUiState> = combine(catalogFlow, metaFlow) { catalog, meta ->
        val (items, episodesMap, programsMap) = catalog
        val (profile, searches, nav) = meta
        MainUiState(
            isLoading = false,
            mediaItems = items,
            episodesByContent = episodesMap,
            programsByChannel = programsMap,
            profile = profile,
            recentSearches = searches,
            activeTab = nav.activeTab,
            homeSectionFilter = nav.homeSectionFilter,
            browseCategory = nav.browseCategory,
            browseTierFilter = nav.browseTierFilter,
            watchlistCategory = nav.watchlistCategory,
            searchQuery = nav.searchQuery,
            searchCategory = nav.searchCategory,
            backStack = nav.backStack
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isLoading = true)
    )

    // Navigation Controls
    fun selectTab(tab: BottomTab) {
        navState.value = navState.value.copy(activeTab = tab, backStack = emptyList())
    }

    fun selectHomeSection(section: HomeSectionFilter) {
        navState.value = navState.value.copy(homeSectionFilter = section)
    }

    fun openBrowseCategory(category: ContentCategory?) {
        navState.value = navState.value.copy(
            activeTab = BottomTab.BROWSE,
            browseCategory = category,
            backStack = emptyList()
        )
    }

    fun selectBrowseCategory(category: ContentCategory?) {
        navState.value = navState.value.copy(browseCategory = category)
    }

    fun selectBrowseTier(tierFilter: TierFilter) {
        navState.value = navState.value.copy(browseTierFilter = tierFilter)
    }

    fun selectWatchlistCategory(category: ContentCategory?) {
        navState.value = navState.value.copy(watchlistCategory = category)
    }

    fun openDetail(contentId: String) {
        val current = navState.value.backStack
        navState.value = navState.value.copy(backStack = current + AppOverlay.Detail(contentId))
    }

    fun openSearch() {
        val current = navState.value.backStack
        if (current.lastOrNull() != AppOverlay.Search) {
            navState.value = navState.value.copy(backStack = current + AppOverlay.Search)
        }
    }

    fun openPlans() {
        val current = navState.value.backStack
        if (current.lastOrNull() != AppOverlay.Plans) {
            navState.value = navState.value.copy(backStack = current + AppOverlay.Plans)
        }
    }

    fun openAdmin() {
        val current = navState.value.backStack
        if (current.lastOrNull() != AppOverlay.Admin) {
            navState.value = navState.value.copy(backStack = current + AppOverlay.Admin)
        }
    }

    fun openPlayer(contentId: String, episodeId: String? = null) {
        val item = uiState.value.itemById(contentId) ?: return
        if (item.content.isPremium && !uiState.value.hasPremiumAccess) {
            _snackbarEvents.tryEmit(
                SnackbarEvent("Upgrade to POP'S Gold to unlock \"${item.content.title}\"")
            )
            openPlans()
            return
        }
        viewModelScope.launch {
            repository.incrementDemoView(item.content)
        }
        navState.value = navState.value.copy(
            backStack = navState.value.backStack + AppOverlay.Player(contentId, episodeId)
        )
    }

    fun popOverlay() {
        val stack = navState.value.backStack
        if (stack.isNotEmpty()) {
            navState.value = navState.value.copy(backStack = stack.dropLast(1))
        }
    }

    // Search
    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun updateSearchCategory(category: ContentCategory?) {
        navState.value = navState.value.copy(searchCategory = category)
    }

    fun submitSearch(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
        viewModelScope.launch { repository.saveRecentSearch(query) }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { repository.removeRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearAllSearches() }
    }

    // Watchlist, Likes, Reminders, Continue Watching
    fun toggleWatchlist(contentId: String, title: String) {
        viewModelScope.launch {
            val saved = repository.toggleWatchlist(contentId)
            _snackbarEvents.tryEmit(
                if (saved) {
                    SnackbarEvent("Added \"$title\" to Watchlist")
                } else {
                    SnackbarEvent(
                        message = "Removed \"$title\" from Watchlist",
                        undoLabel = "Undo",
                        onUndo = {
                            viewModelScope.launch { repository.setWatchlist(contentId, true) }
                        }
                    )
                }
            )
        }
    }

    fun toggleLike(contentId: String) {
        viewModelScope.launch {
            val liked = repository.toggleLike(contentId)
            _snackbarEvents.tryEmit(
                SnackbarEvent(if (liked) "Saved to your Favorites" else "Removed from Favorites")
            )
        }
    }

    fun toggleReminder(contentId: String, title: String) {
        viewModelScope.launch {
            val set = repository.toggleReminder(contentId)
            _snackbarEvents.tryEmit(
                SnackbarEvent(
                    if (set) "Demo reminder set for $title"
                    else "Reminder removed for $title"
                )
            )
        }
    }

    fun savePlayerProgress(
        contentId: String,
        progressSeconds: Int,
        durationSeconds: Int,
        episodeId: String?,
        minutesAdded: Int
    ) {
        viewModelScope.launch {
            repository.savePlaybackProgress(
                contentId = contentId,
                progressSeconds = progressSeconds,
                durationSeconds = durationSeconds,
                episodeId = episodeId,
                minutesAdded = minutesAdded
            )
        }
    }

    fun removeContinueWatching(contentId: String, title: String) {
        viewModelScope.launch {
            repository.clearContinueProgress(contentId)
            _snackbarEvents.tryEmit(SnackbarEvent("Removed \"$title\" from Continue Watching"))
        }
    }

    // Profile & Plans
    fun selectPlan(planTier: PlanTier) {
        viewModelScope.launch {
            repository.updatePlan(planTier)
            _snackbarEvents.tryEmit(
                SnackbarEvent("Demo Billing: Switched to ${planTier.title}")
            )
        }
    }

    fun updatePreferences(
        displayName: String? = null,
        preferredQuality: String? = null,
        autoPlayNext: Boolean? = null,
        dataSaver: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updatePreferences(displayName, preferredQuality, autoPlayNext, dataSaver)
        }
    }

    // Admin CRUD
    fun saveAdminContent(item: ContentEntity, isNew: Boolean) {
        viewModelScope.launch {
            repository.upsertContentItem(item)
            _snackbarEvents.tryEmit(
                SnackbarEvent(
                    if (isNew) "Added \"${item.title}\" to catalog"
                    else "Updated \"${item.title}\""
                )
            )
        }
    }

    fun deleteAdminContent(contentId: String, title: String) {
        viewModelScope.launch {
            repository.deleteContentItem(contentId)
            _snackbarEvents.tryEmit(SnackbarEvent("Deleted \"$title\" from catalog"))
        }
    }

    fun resetCatalogToDefaults() {
        viewModelScope.launch {
            repository.resetCatalogToDefaults()
            _snackbarEvents.tryEmit(SnackbarEvent("Catalog reset to default sample lineup"))
        }
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(SnackbarEvent(message))
    }
}
