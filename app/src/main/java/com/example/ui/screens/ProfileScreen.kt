package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BadgeTag
import com.example.ui.state.MainUiState
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onOpenPlans: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAutoPlay: (Boolean) -> Unit,
    onUpdateDataSaver: (Boolean) -> Unit,
    onCycleQuality: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val plan = profile.planEnum
    var showEditName by remember { mutableStateOf(false) }
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineLarge,
                color = AlabasterIvory
            )
        }

        // Member Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SmokedSlate,
                border = BorderStroke(1.dp, BrushedGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GoldWash,
                        border = BorderStroke(1.5.dp, BrushedGold),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = profile.displayName.take(2).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = ChampagneGold
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BadgeTag(
                            text = plan.title.uppercase(),
                            containerColor = if (plan.includesPremium) BrushedGold else GoldWash,
                            contentColor = if (plan.includesPremium) VoidObsidian else ChampagneGold
                        )
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = AlabasterIvory
                        )
                        Text(
                            text = profile.emailLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                    }
                    IconButton(
                        onClick = {
                            draftName = profile.displayName
                            showEditName = true
                        },
                        modifier = Modifier.testTag("profile_edit_name_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Name",
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    value = "${uiState.allWatchlistCount}",
                    label = "Watchlist",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = "${uiState.continueWatchingItems.size}",
                    label = "In Progress",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = "${profile.totalDemoMinutes}m",
                    label = "Demo Mins",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Membership Plans Highlight Card
        item {
            Surface(
                onClick = onOpenPlans,
                shape = RoundedCornerShape(16.dp),
                color = GoldWash,
                border = BorderStroke(1.dp, BrushedGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_manage_plans_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (plan.includesPremium) "Manage ${plan.title}" else "Upgrade to POP'S Gold",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "Max quality: ${plan.maxQuality} · Demo Billing only",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmParchment
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = ChampagneGold
                    )
                }
            }
        }

        // Admin Dashboard Demo Card
        item {
            Surface(
                onClick = onOpenAdmin,
                shape = RoundedCornerShape(16.dp),
                color = SmokedSlate,
                border = BorderStroke(1.dp, HairlineGoldSlate),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_admin_dashboard_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedCard,
                        border = BorderStroke(0.75.dp, BrushedGold.copy(alpha = 0.5f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = BrushedGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.admin_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = AlabasterIvory
                        )
                        Text(
                            text = "Add, edit, feature, or remove titles live in Room",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = WarmParchment
                    )
                }
            }
        }

        // Playback Preferences Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SmokedSlate,
                border = BorderStroke(0.75.dp, HairlineGoldSlate),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenWatchlist)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmarks,
                            contentDescription = null,
                            tint = BrushedGold
                        )
                        Text(
                            text = "Saved Watchlist",
                            style = MaterialTheme.typography.titleSmall,
                            color = AlabasterIvory,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${uiState.allWatchlistCount} titles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MutedPewter
                        )
                    }

                    HorizontalDivider(color = HairlineGoldSlate)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onCycleQuality)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HighQuality,
                            contentDescription = null,
                            tint = BrushedGold
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Preferred Stream Quality",
                                style = MaterialTheme.typography.titleSmall,
                                color = AlabasterIvory
                            )
                            Text(
                                text = "Tap to cycle local demo preference",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPewter
                            )
                        }
                        BadgeTag(
                            text = profile.preferredQuality,
                            containerColor = GoldWash,
                            contentColor = ChampagneGold
                        )
                    }

                    HorizontalDivider(color = HairlineGoldSlate)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = BrushedGold
                        )
                        Text(
                            text = "Auto-Play Next Episode",
                            style = MaterialTheme.typography.titleSmall,
                            color = AlabasterIvory,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = profile.autoPlayNext,
                            onCheckedChange = onUpdateAutoPlay,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VoidObsidian,
                                checkedTrackColor = BrushedGold
                            )
                        )
                    }

                    HorizontalDivider(color = HairlineGoldSlate)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DataSaverOn,
                            contentDescription = null,
                            tint = BrushedGold
                        )
                        Text(
                            text = "Data Saver Notice",
                            style = MaterialTheme.typography.titleSmall,
                            color = AlabasterIvory,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = profile.dataSaver,
                            onCheckedChange = onUpdateDataSaver,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VoidObsidian,
                                checkedTrackColor = BrushedGold
                            )
                        )
                    }
                }
            }
        }
    }

    if (showEditName) {
        AlertDialog(
            onDismissRequest = { showEditName = false },
            containerColor = ElevatedCard,
            title = { Text("Edit Member Name", color = AlabasterIvory) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrushedGold,
                        unfocusedBorderColor = HairlineGoldSlate,
                        focusedTextColor = AlabasterIvory,
                        unfocusedTextColor = AlabasterIvory
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.isNotBlank()) onUpdateName(draftName.trim())
                        showEditName = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrushedGold,
                        contentColor = VoidObsidian
                    )
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text(stringResource(R.string.action_cancel), color = WarmParchment)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SmokedSlate,
        border = BorderStroke(0.75.dp, HairlineGoldSlate),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedPewter
            )
        }
    }
}
