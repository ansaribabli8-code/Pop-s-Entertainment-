package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PlanTier
import com.example.ui.components.BadgeTag
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun PlansScreen(
    activePlan: PlanTier,
    onSelectPlan: (PlanTier) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("plans_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = AlabasterIvory
                )
            }
            Text(
                text = stringResource(R.string.plans_title),
                style = MaterialTheme.typography.headlineLarge,
                color = AlabasterIvory
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldWash,
                    border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.55f)),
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
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.badge_demo_billing)} — Switching plans updates your local Room profile instantly to preview unlocked POP'S Originals & 4K player options.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmParchment
                        )
                    }
                }
            }

            items(PlanTier.entries) { tier ->
                val isCurrent = activePlan == tier
                val features = when (tier) {
                    PlanTier.FREE -> listOf(
                        "Free Movies, Web Series & Reality Shows",
                        "Sample Live TV, News & Sports demo feeds",
                        "Up to 720p HD demo player quality",
                        "Persistent Watchlist & Continue Watching"
                    )
                    PlanTier.GOLD_MONTHLY -> listOf(
                        "Unlocks all POP'S Originals & Gold titles",
                        "Up to 1080p Full HD demo player option",
                        "Gold Arena & Horizon demo channels unlocked",
                        "No demo ad break labels"
                    )
                    PlanTier.OBSIDIAN_ANNUAL -> listOf(
                        "Everything in POP'S Gold Monthly",
                        "4K Ultra HD + Dolby label selector unlocked",
                        "Priority early-access Original demo slates",
                        "Save 25% vs monthly demo rate"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isCurrent) GoldWash else SmokedSlate,
                    border = BorderStroke(
                        width = if (isCurrent || tier == PlanTier.OBSIDIAN_ANNUAL) 1.5.dp else 0.75.dp,
                        color = when {
                            isCurrent -> BrushedGold
                            tier == PlanTier.OBSIDIAN_ANNUAL -> ChampagneGold.copy(alpha = 0.65f)
                            else -> HairlineGoldSlate
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_card_${tier.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (tier.includesPremium) ChampagneGold else MutedPewter
                                )
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AlabasterIvory
                                )
                            }
                            if (isCurrent) {
                                BadgeTag(
                                    text = "ACTIVE",
                                    containerColor = BrushedGold,
                                    contentColor = VoidObsidian
                                )
                            } else if (tier == PlanTier.OBSIDIAN_ANNUAL) {
                                BadgeTag(
                                    text = "BEST VALUE",
                                    containerColor = GoldWash,
                                    contentColor = ChampagneGold,
                                    borderColor = BrushedGold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = tier.priceLabel,
                                style = MaterialTheme.typography.displayMedium,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = tier.billingCycle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPewter,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            features.forEach { perk ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (tier.includesPremium) BrushedGold else MutedPewter,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = perk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmParchment
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (isCurrent) {
                            OutlinedButton(
                                onClick = {},
                                enabled = false,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Current Demo Plan", color = ChampagneGold)
                            }
                        } else {
                            Button(
                                onClick = { onSelectPlan(tier) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrushedGold,
                                    contentColor = VoidObsidian
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("select_plan_${tier.name.lowercase()}")
                            ) {
                                Text(
                                    text = "Activate ${tier.badge} (Demo)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
