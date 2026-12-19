package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EpisodeEntity
import com.example.data.model.MediaItem
import com.example.ui.components.BadgeTag
import com.example.ui.components.CinematicArtwork
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DemoCrimson
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun DemoPlayerScreen(
    item: MediaItem,
    activeEpisode: EpisodeEntity?,
    hasPremiumAccess: Boolean,
    onSaveProgress: (progressSeconds: Int, durationSeconds: Int, episodeId: String?, minutesAdded: Int) -> Unit,
    onUpgradeClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val content = item.content
    val totalDurationSeconds = ((activeEpisode?.durationMinutes ?: content.durationMinutes).coerceAtLeast(1)) * 60
    val initialProgress = if (item.watchState?.lastEpisodeId == activeEpisode?.id && item.hasContinueProgress) {
        (item.watchState?.progressSeconds ?: 0).coerceIn(0, totalDurationSeconds)
    } else 0

    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var progressSeconds by remember { mutableIntStateOf(initialProgress) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var selectedQuality by remember { mutableStateOf(if (hasPremiumAccess) "1080p HD" else "720p HD") }
    var selectedSubtitle by remember { mutableStateOf("English") }
    var secondsListened by remember { mutableIntStateOf(0) }

    var showQualityDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }

    // Smooth Ken Burns + Equalizer Pulse
    val infiniteTransition = rememberInfiniteTransition(label = "demo_player_motion")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val eqPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq"
    )

    // Simulated Playback Coroutine Ticker
    LaunchedEffect(isPlaying, playbackSpeed) {
        while (isPlaying && progressSeconds < totalDurationSeconds) {
            delay((1000L / playbackSpeed).toLong().coerceAtLeast(250L))
            progressSeconds = (progressSeconds + 1).coerceAtMost(totalDurationSeconds)
            secondsListened += 1
        }
    }

    // Persist progress when leaving player
    DisposableEffect(Unit) {
        onDispose {
            onSaveProgress(
                progressSeconds,
                totalDurationSeconds,
                activeEpisode?.id,
                (secondsListened / 30).coerceAtLeast(if (secondsListened >= 5) 1 else 0)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { showControls = !showControls }
    ) {
        // Animated Cinematic Background Stage
        CinematicArtwork(
            artworkKey = content.artworkEnum,
            contentDescription = content.title,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val activeScale = if (isPlaying) kenBurnsScale else 1.04f
                    scaleX = activeScale
                    scaleY = activeScale
                },
            bottomScrimStrength = 0.85f
        )

        // Subtle Center Ambient Golden Wave Visualizer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, VoidObsidian.copy(alpha = 0.72f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(horizontal = 32.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(180.dp)
                        .height(42.dp)
                ) {
                    val barCount = 16
                    val gap = 6.dp.toPx()
                    val barWidth = (size.width - gap * (barCount - 1)) / barCount
                    for (i in 0 until barCount) {
                        val amp = if (isPlaying && !isMuted) {
                            (0.25f + 0.75f * ((sin(eqPhase + i * 0.55f) + 1f) / 2f))
                        } else 0.14f
                        val h = size.height * amp
                        drawRoundRect(
                            color = ChampagneGold.copy(alpha = 0.78f),
                            topLeft = Offset(i * (barWidth + gap), (size.height - h) / 2f),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(barWidth / 2f)
                        )
                    }
                }
                if (selectedSubtitle != "Off") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = VoidObsidian.copy(alpha = 0.72f)
                    ) {
                        Text(
                            text = if (content.isDemoChannel) {
                                "[DEMO] Sample broadcast slate · \"${content.subtitle}\""
                            } else {
                                "[DEMO] \"${activeEpisode?.summary ?: content.subtitle}\""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmParchment,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Player Controls Overlay
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidObsidian.copy(alpha = 0.42f))
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            onSaveProgress(
                                progressSeconds,
                                totalDurationSeconds,
                                activeEpisode?.id,
                                (secondsListened / 30).coerceAtLeast(if (secondsListened >= 5) 1 else 0)
                            )
                            onBackClick()
                        },
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = AlabasterIvory
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = content.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = AlabasterIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeEpisode?.let { "S${it.seasonNumber} E${it.episodeNumber} · ${it.title}" }
                                ?: content.categoryEnum.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter,
                            maxLines = 1
                        )
                    }
                    BadgeTag(
                        text = if (content.isDemoChannel) "DEMO CHANNEL" else stringResource(R.string.badge_demo_player),
                        containerColor = DemoCrimson.copy(alpha = 0.85f),
                        contentColor = AlabasterIvory,
                        showDot = true
                    )
                }

                // Center Transport Controls
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    IconButton(
                        onClick = { progressSeconds = (progressSeconds - 10).coerceAtLeast(0) },
                        modifier = Modifier.testTag("player_rewind_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay10,
                            contentDescription = "Rewind 10 seconds",
                            tint = AlabasterIvory,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Surface(
                        onClick = { isPlaying = !isPlaying },
                        shape = CircleShape,
                        color = BrushedGold,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("player_play_pause_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = VoidObsidian,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { progressSeconds = (progressSeconds + 10).coerceAtMost(totalDurationSeconds) },
                        modifier = Modifier.testTag("player_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forward10,
                            contentDescription = "Forward 10 seconds",
                            tint = AlabasterIvory,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Bottom Scrubber & Settings Strip
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Slider(
                        value = progressSeconds.toFloat(),
                        onValueChange = { progressSeconds = it.toInt() },
                        valueRange = 0f..totalDurationSeconds.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = ChampagneGold,
                            activeTrackColor = BrushedGold,
                            inactiveTrackColor = HairlineGoldSlate
                        ),
                        modifier = Modifier.testTag("player_scrubber_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatClock(progressSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmParchment
                        )
                        Text(
                            text = formatClock(totalDurationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedPewter
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerSettingChip(
                            icon = Icons.Rounded.HighQuality,
                            label = selectedQuality,
                            onClick = { showQualityDialog = true },
                            testTag = "player_quality_button"
                        )
                        PlayerSettingChip(
                            icon = Icons.Rounded.Speed,
                            label = "${playbackSpeed}x",
                            onClick = { showSpeedDialog = true },
                            testTag = "player_speed_button"
                        )
                        PlayerSettingChip(
                            icon = Icons.Rounded.Subtitles,
                            label = if (selectedSubtitle == "Off") "CC Off" else "CC On",
                            onClick = { showSubtitleDialog = true },
                            testTag = "player_subtitle_button"
                        )
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.testTag("player_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = AlabasterIvory
                            )
                        }
                    }
                }
            }
        }
    }

    // Quality Dialog (4K gated behind Gold/Obsidian)
    if (showQualityDialog) {
        val options = listOf("Auto", "720p HD", "1080p HD", "4K Ultra HD")
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = ElevatedCard,
            title = { Text("Playback Quality (Demo)", color = AlabasterIvory) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { q ->
                        val requiresGold = q == "1080p HD" || q == "4K Ultra HD"
                        val locked = requiresGold && !hasPremiumAccess
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (locked) {
                                        showQualityDialog = false
                                        onUpgradeClick()
                                    } else {
                                        selectedQuality = q
                                        showQualityDialog = false
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedQuality == q,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = BrushedGold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(q, color = AlabasterIvory, modifier = Modifier.weight(1f))
                            if (locked) {
                                BadgeTag(
                                    text = "GOLD",
                                    containerColor = GoldWash,
                                    contentColor = ChampagneGold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Close", color = ChampagneGold)
                }
            }
        )
    }

    if (showSpeedDialog) {
        val speeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = ElevatedCard,
            title = { Text("Playback Speed", color = AlabasterIvory) },
            text = {
                Column {
                    speeds.forEach { sp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackSpeed = sp
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = playbackSpeed == sp,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = BrushedGold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${sp}x", color = AlabasterIvory)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text("Close", color = ChampagneGold)
                }
            }
        )
    }

    if (showSubtitleDialog) {
        val tracks = listOf("Off", "English", "Hindi (Demo)", "Spanish (Demo)")
        AlertDialog(
            onDismissRequest = { showSubtitleDialog = false },
            containerColor = ElevatedCard,
            title = { Text("Subtitles (Demo)", color = AlabasterIvory) },
            text = {
                Column {
                    tracks.forEach { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedSubtitle = track
                                    showSubtitleDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedSubtitle == track,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = BrushedGold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(track, color = AlabasterIvory)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubtitleDialog = false }) {
                    Text("Close", color = ChampagneGold)
                }
            }
        )
    }
}

@Composable
private fun PlayerSettingChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = VoidObsidian.copy(alpha = 0.72f),
        border = BorderStroke(0.75.dp, HairlineGoldSlate),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AlabasterIvory
            )
        }
    }
}

private fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
