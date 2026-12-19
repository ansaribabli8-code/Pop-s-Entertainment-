package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MediaItem
import com.example.data.model.PlanTier
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DemoCrimson
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VelvetCharcoal
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun PopsBrandWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = VoidObsidian,
            border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.55f)),
            modifier = Modifier.size(34.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_pops_logo),
                contentDescription = "POP'S logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = stringResource(R.string.brand_wordmark),
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                letterSpacing = 2.4.sp,
                color = ChampagneGold
            )
            Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 2.2.sp,
                color = MutedPewter,
                fontSize = 8.sp
            )
        }
    }
}

@Composable
fun PlanStatusChip(
    planTier: PlanTier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = if (planTier.includesPremium) GoldWash else SmokedSlate,
        border = BorderStroke(
            1.dp,
            if (planTier.includesPremium) BrushedGold else HairlineGoldSlate
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("plan_status_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = if (planTier.includesPremium) ChampagneGold else MutedPewter,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = planTier.badge,
                style = MaterialTheme.typography.labelSmall,
                color = if (planTier.includesPremium) ChampagneGold else WarmParchment
            )
        }
    }
}

@Composable
fun BadgeTag(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    showDot: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(0.75.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(contentColor)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(BrushedGold)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = AlabasterIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.testTag("see_all_${title.lowercase().replace(" ", "_")}")
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun HeroBannerCarousel(
    items: List<MediaItem>,
    hasPremiumAccess: Boolean,
    onWatchClick: (MediaItem) -> Unit,
    onWatchlistClick: (MediaItem) -> Unit,
    onDetailClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
        ) { page ->
            val item = items[page]
            val content = item.content
            val isLocked = content.isPremium && !hasPremiumAccess

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onDetailClick(item) }
                    .testTag("hero_banner_${content.id}")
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
                                0.0f to VoidObsidian.copy(alpha = 0.6f),
                                0.35f to Color.Transparent,
                                0.72f to VoidObsidian.copy(alpha = 0.72f),
                                1.0f to VoidObsidian
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (content.isOriginal) {
                            BadgeTag(
                                text = stringResource(R.string.badge_original),
                                containerColor = GoldWash.copy(alpha = 0.92f),
                                contentColor = ChampagneGold,
                                borderColor = BrushedGold.copy(alpha = 0.7f)
                            )
                        }
                        if (content.isDemoChannel) {
                            BadgeTag(
                                text = "DEMO CHANNEL",
                                containerColor = DemoCrimson.copy(alpha = 0.22f),
                                contentColor = Color(0xFFFFB4AB),
                                borderColor = DemoCrimson.copy(alpha = 0.65f),
                                showDot = true
                            )
                        }
                        if (content.isPremium) {
                            BadgeTag(
                                text = stringResource(R.string.badge_premium),
                                containerColor = BrushedGold,
                                contentColor = VoidObsidian
                            )
                        }
                    }

                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.displayMedium,
                        color = AlabasterIvory,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${content.genre}  ·  ${content.releaseYear}  ·  ${content.maturityRating}  ·  ★ ${content.starRating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmParchment
                    )

                    Text(
                        text = content.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedPewter,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onWatchClick(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrushedGold,
                                contentColor = VoidObsidian
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("hero_watch_button")
                        ) {
                            Icon(
                                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isLocked -> stringResource(R.string.action_unlock_gold)
                                    item.hasContinueProgress -> stringResource(R.string.action_resume)
                                    else -> stringResource(R.string.action_watch_now)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = { onWatchlistClick(item) },
                            border = BorderStroke(1.dp, if (item.isWatchlisted) BrushedGold else WarmParchment.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = VoidObsidian.copy(alpha = 0.55f),
                                contentColor = if (item.isWatchlisted) ChampagneGold else AlabasterIvory
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("hero_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (item.isWatchlisted) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (item.isWatchlisted) stringResource(R.string.action_saved) else stringResource(R.string.action_add_watchlist),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Elegant Dot Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(items.size) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(5.dp)
                        .width(if (selected) 22.dp else 6.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (selected) BrushedGold else HairlineGoldSlate)
                )
            }
        }
    }
}

@Composable
fun PosterCard(
    item: MediaItem,
    hasPremiumAccess: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val content = item.content
    val isLocked = content.isPremium && !hasPremiumAccess

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = VelvetCharcoal,
        border = BorderStroke(
            width = 0.75.dp,
            color = if (content.isOriginal) BrushedGold.copy(alpha = 0.35f) else HairlineGoldSlate
        ),
        modifier = modifier
            .aspectRatio(0.68f)
            .testTag("poster_card_${content.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CinematicArtwork(
                artworkKey = content.artworkEnum,
                contentDescription = content.title,
                modifier = Modifier.fillMaxSize(),
                bottomScrimStrength = 0.94f
            )

            // Top Badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    content.isDemoChannel -> BadgeTag(
                        text = "DEMO",
                        containerColor = DemoCrimson.copy(alpha = 0.85f),
                        contentColor = AlabasterIvory,
                        showDot = true
                    )
                    content.isOriginal -> BadgeTag(
                        text = "ORIGINAL",
                        containerColor = VoidObsidian.copy(alpha = 0.8f),
                        contentColor = ChampagneGold,
                        borderColor = BrushedGold.copy(alpha = 0.55f)
                    )
                    else -> Spacer(modifier = Modifier.width(1.dp))
                }

                if (content.isPremium) {
                    Surface(
                        shape = CircleShape,
                        color = if (isLocked) BrushedGold else GoldWash,
                        border = BorderStroke(0.75.dp, BrushedGold),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.WorkspacePremium,
                                contentDescription = "Premium",
                                tint = if (isLocked) VoidObsidian else ChampagneGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Meta
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AlabasterIvory,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${content.starRating}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "· ${content.releaseYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPewter,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    item: MediaItem,
    onResumeClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val content = item.content
    val watchState = item.watchState
    val remainingMins = if (watchState != null && watchState.durationSeconds > 0) {
        ((watchState.durationSeconds - watchState.progressSeconds) / 60).coerceAtLeast(1)
    } else content.durationMinutes

    Surface(
        onClick = onResumeClick,
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCard,
        border = BorderStroke(0.75.dp, HairlineGoldSlate),
        modifier = modifier
            .width(236.dp)
            .testTag("continue_card_${content.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                CinematicArtwork(
                    artworkKey = content.artworkEnum,
                    contentDescription = content.title,
                    modifier = Modifier.fillMaxSize(),
                    bottomScrimStrength = 0.7f
                )
                Surface(
                    shape = CircleShape,
                    color = VoidObsidian.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, BrushedGold),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Resume",
                            tint = ChampagneGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onRemoveClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("remove_continue_${content.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(VoidObsidian.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove from Continue Watching",
                            tint = WarmParchment,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { item.progressFraction },
                    color = BrushedGold,
                    trackColor = HairlineGoldSlate.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.5.dp)
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AlabasterIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${remainingMins}m left · ${content.categoryEnum.shortLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedPewter,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MediaCarouselRow(
    title: String,
    items: List<MediaItem>,
    hasPremiumAccess: Boolean,
    onItemClick: (MediaItem) -> Unit,
    onSeeAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionHeader(
            title = title,
            actionLabel = if (onSeeAllClick != null) stringResource(R.string.action_see_all) else null,
            onActionClick = onSeeAllClick
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "${title}_${it.content.id}" }) { item ->
                PosterCard(
                    item = item,
                    hasPremiumAccess = hasPremiumAccess,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.width(142.dp)
                )
            }
        }
    }
}

@Composable
fun FilterPillRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options.size) { index ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(100.dp),
                color = if (selected) BrushedGold else SmokedSlate,
                border = BorderStroke(
                    1.dp,
                    if (selected) ChampagneGold else HairlineGoldSlate
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("filter_pill_${options[index].lowercase().replace(" ", "_")}")
            ) {
                Text(
                    text = options[index],
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) VoidObsidian else WarmParchment,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}
