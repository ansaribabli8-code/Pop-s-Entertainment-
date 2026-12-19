package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChannelProgramEntity
import com.example.data.model.EpisodeEntity
import com.example.data.model.MediaItem
import com.example.ui.components.BadgeTag
import com.example.ui.components.CinematicArtwork
import com.example.ui.components.MediaCarouselRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DemoCrimson
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun DetailScreen(
    item: MediaItem,
    episodes: List<EpisodeEntity>,
    channelSchedule: List<ChannelProgramEntity>,
    relatedItems: List<MediaItem>,
    hasPremiumAccess: Boolean,
    onBackClick: () -> Unit,
    onWatchClick: (String?) -> Unit,
    onWatchlistClick: () -> Unit,
    onLikeClick: () -> Unit,
    onReminderClick: () -> Unit,
    onShareClick: () -> Unit,
    onRelatedClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val content = item.content
    val isLocked = content.isPremium && !hasPremiumAccess

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // Full-Bleed Header Artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                CinematicArtwork(
                    artworkKey = content.artworkEnum,
                    contentDescription = content.title,
                    modifier = Modifier.fillMaxSize(),
                    bottomScrimStrength = 0.96f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to VoidObsidian.copy(alpha = 0.65f),
                                0.35f to Color.Transparent,
                                1.0f to VoidObsidian
                            )
                        )
                )

                // Back button safe area
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(10.dp)
                        .testTag("detail_back_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = VoidObsidian.copy(alpha = 0.7f),
                        border = BorderStroke(0.75.dp, HairlineGoldSlate),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = AlabasterIvory,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Bottom Overlay Info
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (content.isOriginal) {
                            BadgeTag(
                                text = stringResource(R.string.badge_original),
                                containerColor = GoldWash,
                                contentColor = ChampagneGold,
                                borderColor = BrushedGold.copy(alpha = 0.6f)
                            )
                        }
                        if (content.isDemoChannel) {
                            BadgeTag(
                                text = stringResource(R.string.badge_demo_channel),
                                containerColor = DemoCrimson.copy(alpha = 0.25f),
                                contentColor = Color(0xFFFFB4AB),
                                borderColor = DemoCrimson.copy(alpha = 0.7f),
                                showDot = true
                            )
                        }
                        BadgeTag(
                            text = if (content.isPremium) "GOLD" else "FREE",
                            containerColor = if (content.isPremium) BrushedGold else SmokedSlate,
                            contentColor = if (content.isPremium) VoidObsidian else WarmParchment
                        )
                    }
                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = AlabasterIvory
                    )
                    Text(
                        text = content.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ChampagneGold.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Metadata Strip & Primary Actions
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${content.starRating}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold
                    )
                    Text(
                        text = "·  ${content.releaseYear}  ·  ${content.durationMinutes} min  ·  ${content.maturityRating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmParchment
                    )
                }

                // Tech Badges
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BadgeTag(
                        text = content.categoryEnum.label.uppercase(),
                        containerColor = SmokedSlate,
                        contentColor = WarmParchment,
                        borderColor = HairlineGoldSlate
                    )
                    BadgeTag(
                        text = content.qualityTag,
                        containerColor = SmokedSlate,
                        contentColor = ChampagneGold,
                        borderColor = HairlineGoldSlate
                    )
                }

                // Progress bar if resuming
                if (item.hasContinueProgress) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = { item.progressFraction },
                            color = BrushedGold,
                            trackColor = HairlineGoldSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                        Text(
                            text = "${(item.progressFraction * 100).toInt()}% watched · Resume from saved position",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                    }
                }

                // Primary Watch / Unlock CTA
                Button(
                    onClick = { onWatchClick(item.watchState?.lastEpisodeId) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrushedGold,
                        contentColor = VoidObsidian
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_watch_button")
                ) {
                    Icon(
                        imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isLocked -> stringResource(R.string.action_unlock_gold)
                            item.hasContinueProgress -> stringResource(R.string.action_resume) + " Demo Player"
                            content.isDemoChannel -> "Open Demo Channel"
                            else -> stringResource(R.string.action_play_demo)
                        },
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                // Quick Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DetailQuickAction(
                        icon = if (item.isWatchlisted) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        label = if (item.isWatchlisted) "Saved" else "Watchlist",
                        active = item.isWatchlisted,
                        onClick = onWatchlistClick,
                        testTag = "detail_watchlist_button"
                    )
                    DetailQuickAction(
                        icon = if (item.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = if (item.isLiked) "Liked" else "Favorite",
                        active = item.isLiked,
                        onClick = onLikeClick,
                        testTag = "detail_like_button"
                    )
                    if (content.isDemoChannel) {
                        DetailQuickAction(
                            icon = if (item.hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                            label = if (item.hasReminder) "Reminded" else "Remind",
                            active = item.hasReminder,
                            onClick = onReminderClick,
                            testTag = "detail_remind_button"
                        )
                    }
                    DetailQuickAction(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        active = false,
                        onClick = onShareClick,
                        testTag = "detail_share_button"
                    )
                }

                HorizontalDivider(color = HairlineGoldSlate)

                // Synopsis & Credits
                Text(
                    text = content.synopsis,
                    style = MaterialTheme.typography.bodyLarge,
                    color = WarmParchment
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Cast: ${content.castMembers}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPewter
                    )
                    Text(
                        text = "Director / Desk: ${content.director}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPewter
                    )
                    Text(
                        text = "Genre: ${content.genre}  ·  Demo Views: ${"%,d".format(content.viewCount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPewter
                    )
                }
            }
        }

        // Episodes List (for Series / Originals / Reality Shows)
        if (episodes.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(title = stringResource(R.string.section_episodes))
                Spacer(modifier = Modifier.height(10.dp))
            }
            items(episodes, key = { it.id }) { ep ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SmokedSlate,
                    border = BorderStroke(0.75.dp, HairlineGoldSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clickable { onWatchClick(ep.id) }
                        .testTag("episode_row_${ep.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = GoldWash,
                            border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.6f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${ep.episodeNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "S${ep.seasonNumber} E${ep.episodeNumber} · ${ep.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlabasterIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ep.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPewter,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play episode",
                                tint = ChampagneGold
                            )
                            Text(
                                text = "${ep.durationMinutes}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedPewter
                            )
                        }
                    }
                }
            }
        }

        // Demo Channel Schedule
        if (channelSchedule.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionHeader(title = stringResource(R.string.badge_demo_schedule))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.live_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedPewter,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            items(channelSchedule, key = { it.id }) { slot ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (slot.isCurrentDemoSlot) ElevatedCard else SmokedSlate,
                    border = BorderStroke(
                        0.75.dp,
                        if (slot.isCurrentDemoSlot) BrushedGold.copy(alpha = 0.65f) else HairlineGoldSlate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = slot.timeSlotLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (slot.isCurrentDemoSlot) ChampagneGold else MutedPewter
                            )
                            Text(
                                text = slot.programTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = AlabasterIvory
                            )
                        }
                        BadgeTag(
                            text = slot.categoryTag,
                            containerColor = GoldWash,
                            contentColor = ChampagneGold
                        )
                    }
                }
            }
        }

        // Related Titles
        if (relatedItems.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(28.dp))
                MediaCarouselRow(
                    title = stringResource(R.string.section_more_like_this),
                    items = relatedItems,
                    hasPremiumAccess = hasPremiumAccess,
                    onItemClick = onRelatedClick
                )
            }
        }
    }
}

@Composable
private fun DetailQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = if (active) GoldWash else SmokedSlate,
            border = BorderStroke(1.dp, if (active) BrushedGold else HairlineGoldSlate),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) ChampagneGold else WarmParchment,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) ChampagneGold else MutedPewter
        )
    }
}
