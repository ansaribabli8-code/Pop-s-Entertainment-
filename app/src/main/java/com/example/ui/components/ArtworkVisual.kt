package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.model.ArtworkKey
import com.example.ui.theme.AntiqueAmber
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.InfoSlate
import com.example.ui.theme.VoidObsidian

@DrawableRes
fun artworkDrawableFor(key: ArtworkKey): Int = when (key) {
    ArtworkKey.VELVET_EMPIRE, ArtworkKey.NOIR_AMBER -> R.drawable.img_hero_velvet_empire
    ArtworkKey.APEX_ARENA, ArtworkKey.STADIUM_GOLD -> R.drawable.img_banner_apex_arena
    ArtworkKey.CHRONOS_DRIFT, ArtworkKey.ECLIPSE_SLATE -> R.drawable.img_poster_chronos_drift
    ArtworkKey.MIDNIGHT_DESK, ArtworkKey.STUDIO_BRONZE -> R.drawable.img_poster_midnight_desk
}

@Composable
fun CinematicArtwork(
    artworkKey: ArtworkKey,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    bottomScrimStrength: Float = 0.85f
) {
    val gradeColor = when (artworkKey) {
        ArtworkKey.VELVET_EMPIRE -> Color.Transparent
        ArtworkKey.NOIR_AMBER -> AntiqueAmber.copy(alpha = 0.22f)
        ArtworkKey.APEX_ARENA -> Color.Transparent
        ArtworkKey.STADIUM_GOLD -> BrushedGold.copy(alpha = 0.16f)
        ArtworkKey.CHRONOS_DRIFT -> Color.Transparent
        ArtworkKey.ECLIPSE_SLATE -> InfoSlate.copy(alpha = 0.18f)
        ArtworkKey.MIDNIGHT_DESK -> Color.Transparent
        ArtworkKey.STUDIO_BRONZE -> AntiqueAmber.copy(alpha = 0.24f)
    }

    Box(modifier = modifier.background(VoidObsidian)) {
        Image(
            painter = painterResource(id = artworkDrawableFor(artworkKey)),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (gradeColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradeColor)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to VoidObsidian.copy(alpha = 0.25f),
                        0.45f to Color.Transparent,
                        1.0f to VoidObsidian.copy(alpha = bottomScrimStrength)
                    )
                )
        )
    }
}
