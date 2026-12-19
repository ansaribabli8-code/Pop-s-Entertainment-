package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ContentCategory(val label: String, val shortLabel: String) {
    MOVIES("Movies", "Movies"),
    WEB_SERIES("Web Series", "Series"),
    LIVE_TV("Live TV", "Live TV"),
    REALITY_SHOWS("Reality Shows", "Reality"),
    NEWS("News", "News"),
    SPORTS("Sports", "Sports"),
    ORIGINALS("POP'S Originals", "Originals");

    val isBroadcastStyle: Boolean
        get() = this == LIVE_TV || this == NEWS || this == SPORTS

    val supportsEpisodes: Boolean
        get() = this == WEB_SERIES || this == REALITY_SHOWS || this == ORIGINALS
}

enum class HomeSectionFilter(val label: String, val category: ContentCategory?) {
    HOME("Home", null),
    MOVIES("Movies", ContentCategory.MOVIES),
    WEB_SERIES("Web Series", ContentCategory.WEB_SERIES),
    LIVE_TV("Live TV", ContentCategory.LIVE_TV),
    REALITY_SHOWS("Reality Shows", ContentCategory.REALITY_SHOWS),
    NEWS("News", ContentCategory.NEWS),
    SPORTS("Sports", ContentCategory.SPORTS),
    ORIGINALS("POP'S Originals", ContentCategory.ORIGINALS)
}

enum class PlanTier(
    val title: String,
    val badge: String,
    val priceLabel: String,
    val billingCycle: String,
    val maxQuality: String,
    val includesPremium: Boolean
) {
    FREE(
        title = "POP'S Free",
        badge = "FREE",
        priceLabel = "$0",
        billingCycle = "Forever · Demo",
        maxQuality = "720p HD",
        includesPremium = false
    ),
    GOLD_MONTHLY(
        title = "POP'S Gold",
        badge = "GOLD",
        priceLabel = "$9.99",
        billingCycle = "per month · Demo Billing",
        maxQuality = "1080p Full HD",
        includesPremium = true
    ),
    OBSIDIAN_ANNUAL(
        title = "POP'S Obsidian",
        badge = "OBSIDIAN",
        priceLabel = "$89.99",
        billingCycle = "per year · Save 25% · Demo",
        maxQuality = "4K Ultra HD",
        includesPremium = true
    )
}

enum class TierFilter(val label: String) {
    ALL("All"),
    FREE("Free"),
    PREMIUM("Gold")
}

enum class ArtworkKey {
    VELVET_EMPIRE,
    APEX_ARENA,
    CHRONOS_DRIFT,
    MIDNIGHT_DESK,
    NOIR_AMBER,
    ECLIPSE_SLATE,
    STADIUM_GOLD,
    STUDIO_BRONZE
}

@Entity(tableName = "content_items")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val genre: String,
    val releaseYear: Int,
    val durationMinutes: Int,
    val maturityRating: String,
    val starRating: Double,
    val isPremium: Boolean,
    val isFeatured: Boolean,
    val isOriginal: Boolean,
    val isDemoChannel: Boolean,
    val artworkKey: String,
    val synopsis: String,
    val castMembers: String,
    val director: String,
    val qualityTag: String,
    val viewCount: Int,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: ContentCategory
        get() = runCatching { ContentCategory.valueOf(category) }.getOrDefault(ContentCategory.MOVIES)

    val artworkEnum: ArtworkKey
        get() = runCatching { ArtworkKey.valueOf(artworkKey) }.getOrDefault(ArtworkKey.VELVET_EMPIRE)
}

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val contentId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val durationMinutes: Int,
    val summary: String
)

@Entity(tableName = "watch_states")
data class WatchStateEntity(
    @PrimaryKey val contentId: String,
    val isWatchlisted: Boolean = false,
    val progressSeconds: Int = 0,
    val durationSeconds: Int = 0,
    val lastEpisodeId: String? = null,
    val lastWatchedAt: Long = 0L,
    val isLiked: Boolean = false,
    val hasReminder: Boolean = false
) {
    val progressFraction: Float
        get() = if (durationSeconds > 0) (progressSeconds.toFloat() / durationSeconds).coerceIn(0f, 1f) else 0f

    val hasContinueProgress: Boolean
        get() = progressSeconds > 0 && durationSeconds > 0 && progressFraction < 0.98f
}

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Alex Mercer",
    val emailLabel: String = "member@popsentertainment.demo",
    val planTier: String = PlanTier.FREE.name,
    val preferredQuality: String = "Auto",
    val autoPlayNext: Boolean = true,
    val dataSaver: Boolean = false,
    val totalDemoMinutes: Int = 148
) {
    val planEnum: PlanTier
        get() = runCatching { PlanTier.valueOf(planTier) }.getOrDefault(PlanTier.FREE)
}

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "channel_programs")
data class ChannelProgramEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val timeSlotLabel: String,
    val programTitle: String,
    val categoryTag: String,
    val isCurrentDemoSlot: Boolean,
    val sortOrder: Int
)

data class MediaItem(
    val content: ContentEntity,
    val watchState: WatchStateEntity?
) {
    val isWatchlisted: Boolean get() = watchState?.isWatchlisted == true
    val isLiked: Boolean get() = watchState?.isLiked == true
    val hasReminder: Boolean get() = watchState?.hasReminder == true
    val progressFraction: Float get() = watchState?.progressFraction ?: 0f
    val hasContinueProgress: Boolean get() = watchState?.hasContinueProgress == true
}

data class AdminStats(
    val totalTitles: Int,
    val originalsCount: Int,
    val premiumCount: Int,
    val demoChannelsCount: Int,
    val watchlistSaves: Int,
    val totalDemoViews: Int,
    val categoryBreakdown: List<Pair<ContentCategory, Int>>
)
