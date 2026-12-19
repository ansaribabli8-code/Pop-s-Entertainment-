package com.example.data.repository

import com.example.data.local.PopsDao
import com.example.data.local.SampleCatalog
import com.example.data.model.ChannelProgramEntity
import com.example.data.model.ContentEntity
import com.example.data.model.EpisodeEntity
import com.example.data.model.PlanTier
import com.example.data.model.RecentSearchEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WatchStateEntity
import kotlinx.coroutines.flow.Flow

class EntertainmentRepository(private val dao: PopsDao) {

    val allContent: Flow<List<ContentEntity>> = dao.observeAllContent()
    val allEpisodes: Flow<List<EpisodeEntity>> = dao.observeAllEpisodes()
    val allWatchStates: Flow<List<WatchStateEntity>> = dao.observeAllWatchStates()
    val allChannelPrograms: Flow<List<ChannelProgramEntity>> = dao.observeAllChannelPrograms()
    val userProfile: Flow<UserProfileEntity?> = dao.observeUserProfile()
    val recentSearches: Flow<List<RecentSearchEntity>> = dao.observeRecentSearches()

    fun episodesFor(contentId: String): Flow<List<EpisodeEntity>> =
        dao.observeEpisodesForContent(contentId)

    suspend fun ensureSeeded() {
        if (dao.getContentCount() == 0) {
            dao.upsertContents(SampleCatalog.contents)
            dao.upsertEpisodes(SampleCatalog.episodes)
            dao.upsertChannelPrograms(SampleCatalog.channelPrograms)
            dao.upsertWatchStates(SampleCatalog.initialWatchStates)
            SampleCatalog.initialSearches.forEach { dao.upsertRecentSearch(it) }
        }
        if (dao.getUserProfile() == null) {
            dao.upsertUserProfile(SampleCatalog.defaultProfile)
        }
    }

    suspend fun resetCatalogToDefaults() {
        dao.clearAllContent()
        dao.clearAllEpisodes()
        dao.clearAllChannelPrograms()
        dao.clearAllWatchStates()
        dao.upsertContents(SampleCatalog.contents)
        dao.upsertEpisodes(SampleCatalog.episodes)
        dao.upsertChannelPrograms(SampleCatalog.channelPrograms)
        dao.upsertWatchStates(SampleCatalog.initialWatchStates)
    }

    suspend fun toggleWatchlist(contentId: String): Boolean {
        val current = dao.getWatchState(contentId) ?: WatchStateEntity(contentId = contentId)
        val newValue = !current.isWatchlisted
        dao.upsertWatchState(current.copy(isWatchlisted = newValue))
        return newValue
    }

    suspend fun setWatchlist(contentId: String, watchlisted: Boolean) {
        val current = dao.getWatchState(contentId) ?: WatchStateEntity(contentId = contentId)
        dao.upsertWatchState(current.copy(isWatchlisted = watchlisted))
    }

    suspend fun toggleLike(contentId: String): Boolean {
        val current = dao.getWatchState(contentId) ?: WatchStateEntity(contentId = contentId)
        val newValue = !current.isLiked
        dao.upsertWatchState(current.copy(isLiked = newValue))
        return newValue
    }

    suspend fun toggleReminder(contentId: String): Boolean {
        val current = dao.getWatchState(contentId) ?: WatchStateEntity(contentId = contentId)
        val newValue = !current.hasReminder
        dao.upsertWatchState(current.copy(hasReminder = newValue))
        return newValue
    }

    suspend fun savePlaybackProgress(
        contentId: String,
        progressSeconds: Int,
        durationSeconds: Int,
        episodeId: String?,
        minutesAdded: Int
    ) {
        val current = dao.getWatchState(contentId) ?: WatchStateEntity(contentId = contentId)
        dao.upsertWatchState(
            current.copy(
                progressSeconds = progressSeconds.coerceIn(0, durationSeconds.coerceAtLeast(1)),
                durationSeconds = durationSeconds.coerceAtLeast(1),
                lastEpisodeId = episodeId ?: current.lastEpisodeId,
                lastWatchedAt = System.currentTimeMillis()
            )
        )
        if (minutesAdded > 0) {
            val profile = dao.getUserProfile() ?: SampleCatalog.defaultProfile
            dao.upsertUserProfile(profile.copy(totalDemoMinutes = profile.totalDemoMinutes + minutesAdded))
        }
    }

    suspend fun clearContinueProgress(contentId: String) {
        val current = dao.getWatchState(contentId) ?: return
        dao.upsertWatchState(current.copy(progressSeconds = 0, lastWatchedAt = 0L))
    }

    suspend fun updatePlan(planTier: PlanTier) {
        val profile = dao.getUserProfile() ?: SampleCatalog.defaultProfile
        dao.upsertUserProfile(profile.copy(planTier = planTier.name))
    }

    suspend fun updatePreferences(
        displayName: String? = null,
        preferredQuality: String? = null,
        autoPlayNext: Boolean? = null,
        dataSaver: Boolean? = null
    ) {
        val profile = dao.getUserProfile() ?: SampleCatalog.defaultProfile
        dao.upsertUserProfile(
            profile.copy(
                displayName = displayName ?: profile.displayName,
                preferredQuality = preferredQuality ?: profile.preferredQuality,
                autoPlayNext = autoPlayNext ?: profile.autoPlayNext,
                dataSaver = dataSaver ?: profile.dataSaver
            )
        )
    }

    suspend fun saveRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.upsertRecentSearch(RecentSearchEntity(query = trimmed, searchedAt = System.currentTimeMillis()))
        }
    }

    suspend fun removeRecentSearch(query: String) {
        dao.deleteRecentSearch(query)
    }

    suspend fun clearAllSearches() {
        dao.clearRecentSearches()
    }

    suspend fun upsertContentItem(item: ContentEntity) {
        dao.upsertContent(item)
    }

    suspend fun deleteContentItem(contentId: String) {
        dao.deleteContentById(contentId)
        dao.deleteEpisodesForContent(contentId)
        dao.deleteWatchState(contentId)
    }

    suspend fun incrementDemoView(content: ContentEntity) {
        dao.upsertContent(content.copy(viewCount = content.viewCount + 1))
    }
}
