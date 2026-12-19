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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
fun LiveTvScreen(
    uiState: MainUiState,
    onWatchChannel: (MediaItem) -> Unit,
    onChannelDetail: (MediaItem) -> Unit,
    onToggleReminder: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = listOf("All Demos", "Live TV", "Sports", "News")
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) }

    val channels = when (selectedFilter) {
        1 -> uiState.liveChannels.filter { it.content.categoryEnum == ContentCategory.LIVE_TV }
        2 -> uiState.liveChannels.filter { it.content.categoryEnum == ContentCategory.SPORTS }
        3 -> uiState.liveChannels.filter { it.content.categoryEnum == ContentCategory.NEWS }
        else -> uiState.liveChannels
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.live_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = AlabasterIvory
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DemoCrimson.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, DemoCrimson.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Color(0xFFFFB4AB),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.live_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmParchment
                        )
                    }
                }
            }
        }

        item {
            FilterPillRow(
                options = filters,
                selectedIndex = selectedFilter,
                onSelect = { selectedFilter = it }
            )
        }

        items(channels, key = { "live_${it.content.id}" }) { item ->
            val content = item.content
            val schedule = uiState.programsByChannel[content.id].orEmpty()
            val isLocked = content.isPremium && !uiState.hasPremiumAccess

            Surface(
                onClick = { onChannelDetail(item) },
                shape = RoundedCornerShape(16.dp),
                color = SmokedSlate,
                border = BorderStroke(0.75.dp, HairlineGoldSlate),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("live_channel_card_${content.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        CinematicArtwork(
                            artworkKey = content.artworkEnum,
                            contentDescription = content.title,
                            modifier = Modifier.fillMaxSize(),
                            bottomScrimStrength = 0.92f
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BadgeTag(
                                text = stringResource(R.string.badge_demo_channel),
                                containerColor = DemoCrimson.copy(alpha = 0.85f),
                                contentColor = AlabasterIvory,
                                showDot = true
                            )
                            if (content.isPremium) {
                                BadgeTag(
                                    text = "GOLD",
                                    containerColor = BrushedGold,
                                    contentColor = VoidObsidian
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleReminder(item) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .testTag("live_remind_${content.id}")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VoidObsidian.copy(alpha = 0.72f),
                                border = BorderStroke(0.75.dp, if (item.hasReminder) BrushedGold else HairlineGoldSlate),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (item.hasReminder) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                        contentDescription = "Toggle Demo Reminder",
                                        tint = if (item.hasReminder) ChampagneGold else WarmParchment,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = content.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = AlabasterIvory
                            )
                            Text(
                                text = "${content.genre} · ${content.qualityTag}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold
                            )
                        }
                    }

                    // Demo EPG Schedule Rows
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        schedule.take(2).forEach { slot ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = slot.timeSlotLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (slot.isCurrentDemoSlot) ChampagneGold else MutedPewter
                                    )
                                    Text(
                                        text = slot.programTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmParchment,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BadgeTag(
                                    text = slot.categoryTag,
                                    containerColor = GoldWash,
                                    contentColor = ChampagneGold
                                )
                            }
                        }

                        HorizontalDivider(color = HairlineGoldSlate)

                        Button(
                            onClick = { onWatchChannel(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrushedGold,
                                contentColor = VoidObsidian
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("live_play_${content.id}")
                        ) {
                            Icon(
                                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLocked) "Unlock Gold Demo Feed" else "Open Demo Player",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
