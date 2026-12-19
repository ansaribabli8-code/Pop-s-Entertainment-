package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ChannelProgramEntity
import com.example.data.model.ContentEntity
import com.example.data.model.EpisodeEntity
import com.example.data.model.RecentSearchEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WatchStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PopsDao {
    // Content Catalog
    @Query("SELECT * FROM content_items ORDER BY isFeatured DESC, viewCount DESC")
    fun observeAllContent(): Flow<List<ContentEntity>>

    @Query("SELECT COUNT(*) FROM content_items")
    suspend fun getContentCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContent(item: ContentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContents(items: List<ContentEntity>)

    @Query("DELETE FROM content_items WHERE id = :id")
    suspend fun deleteContentById(id: String)

    @Query("DELETE FROM content_items")
    suspend fun clearAllContent()

    // Episodes
    @Query("SELECT * FROM episodes WHERE contentId = :contentId ORDER BY seasonNumber ASC, episodeNumber ASC")
    fun observeEpisodesForContent(contentId: String): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes ORDER BY contentId ASC, seasonNumber ASC, episodeNumber ASC")
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEpisodes(items: List<EpisodeEntity>)

    @Query("DELETE FROM episodes WHERE contentId = :contentId")
    suspend fun deleteEpisodesForContent(contentId: String)

    @Query("DELETE FROM episodes")
    suspend fun clearAllEpisodes()

    // Watch States (Watchlist, Continue Watching, Likes, Reminders)
    @Query("SELECT * FROM watch_states")
    fun observeAllWatchStates(): Flow<List<WatchStateEntity>>

    @Query("SELECT * FROM watch_states WHERE contentId = :contentId LIMIT 1")
    suspend fun getWatchState(contentId: String): WatchStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchState(state: WatchStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWatchStates(states: List<WatchStateEntity>)

    @Query("DELETE FROM watch_states WHERE contentId = :contentId")
    suspend fun deleteWatchState(contentId: String)

    @Query("DELETE FROM watch_states")
    suspend fun clearAllWatchStates()

    // Channel Demo Schedules (EPG)
    @Query("SELECT * FROM channel_programs ORDER BY channelId ASC, sortOrder ASC")
    fun observeAllChannelPrograms(): Flow<List<ChannelProgramEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannelPrograms(items: List<ChannelProgramEntity>)

    @Query("DELETE FROM channel_programs")
    suspend fun clearAllChannelPrograms()

    // User Profile & Preferences
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    // Recent Searches
    @Query("SELECT * FROM recent_searches ORDER BY searchedAt DESC LIMIT 8")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentSearch(search: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteRecentSearch(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()
}
