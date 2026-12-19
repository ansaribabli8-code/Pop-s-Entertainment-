package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ArtworkKey
import com.example.data.model.ContentCategory
import com.example.data.model.ContentEntity
import com.example.ui.components.BadgeTag
import com.example.ui.state.MainUiState
import com.example.ui.theme.AlabasterIvory
import com.example.ui.theme.BrushedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DemoCrimson
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineGoldSlate
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.SmokedSlate
import com.example.ui.theme.SoftError
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.WarmParchment
import java.util.UUID

@Composable
fun AdminDashboardScreen(
    uiState: MainUiState,
    onSaveContent: (ContentEntity, isNew: Boolean) -> Unit,
    onDeleteContent: (String, String) -> Unit,
    onResetCatalog: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = uiState.adminStats
    var editingItem by remember { mutableStateOf<ContentEntity?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ContentEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VoidObsidian,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    isAddingNew = true
                    editingItem = ContentEntity(
                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                        title = "",
                        subtitle = "New POP'S sample premiere",
                        category = ContentCategory.MOVIES.name,
                        genre = "Thriller",
                        releaseYear = 2026,
                        durationMinutes = 95,
                        maturityRating = "PG-13",
                        starRating = 8.4,
                        isPremium = false,
                        isFeatured = false,
                        isOriginal = false,
                        isDemoChannel = false,
                        artworkKey = ArtworkKey.VELVET_EMPIRE.name,
                        synopsis = "Original sample title created inside the local Admin Dashboard Demo.",
                        castMembers = "POP'S Ensemble",
                        director = "Studio Demo",
                        qualityTag = "4K HDR",
                        viewCount = 0
                    )
                },
                containerColor = BrushedGold,
                contentColor = VoidObsidian,
                modifier = Modifier.testTag("admin_add_title_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add New Title")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = AlabasterIvory
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = AlabasterIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.admin_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedPewter
                        )
                    }
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("admin_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restore,
                            contentDescription = "Reset Sample Catalog",
                            tint = ChampagneGold
                        )
                    }
                }
            }

            // KPI Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard("Total Titles", "${stats.totalTitles}", Modifier.weight(1f))
                        AdminKpiCard("Originals", "${stats.originalsCount}", Modifier.weight(1f))
                        AdminKpiCard("Gold Tier", "${stats.premiumCount}", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminKpiCard("Demo Ch.", "${stats.demoChannelsCount}", Modifier.weight(1f))
                        AdminKpiCard("Saved", "${stats.watchlistSaves}", Modifier.weight(1f))
                        AdminKpiCard("Views", "${stats.totalDemoViews / 1000}k", Modifier.weight(1f))
                    }
                }
            }

            // Category Distribution Chart (Compose Canvas)
            item {
                val maxCount = (stats.categoryBreakdown.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SmokedSlate,
                    border = BorderStroke(0.75.dp, HairlineGoldSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Catalog Mix by Section",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        stats.categoryBreakdown.forEach { (category, count) ->
                            val ratio = count.toFloat() / maxCount.toFloat()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = category.shortLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmParchment,
                                    modifier = Modifier.width(66.dp)
                                )
                                Canvas(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                ) {
                                    drawRoundRect(
                                        color = HairlineGoldSlate,
                                        size = size,
                                        cornerRadius = CornerRadius(5.dp.toPx())
                                    )
                                    drawRoundRect(
                                        color = BrushedGold,
                                        size = Size(size.width * ratio, size.height),
                                        cornerRadius = CornerRadius(5.dp.toPx())
                                    )
                                }
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    modifier = Modifier.width(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Manage Titles (${uiState.mediaItems.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = AlabasterIvory,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(uiState.mediaItems, key = { "adm_${it.content.id}" }) { media ->
                val item = media.content
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SmokedSlate,
                    border = BorderStroke(0.75.dp, HairlineGoldSlate),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_row_${item.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BadgeTag(
                                    text = item.categoryEnum.shortLabel.uppercase(),
                                    containerColor = GoldWash,
                                    contentColor = ChampagneGold
                                )
                                if (item.isPremium) {
                                    BadgeTag(
                                        text = "GOLD",
                                        containerColor = BrushedGold,
                                        contentColor = VoidObsidian
                                    )
                                }
                                if (item.isFeatured) {
                                    BadgeTag(
                                        text = "HERO",
                                        containerColor = ElevatedCard,
                                        contentColor = ChampagneGold,
                                        borderColor = BrushedGold.copy(alpha = 0.5f)
                                    )
                                }
                                if (item.isDemoChannel) {
                                    BadgeTag(
                                        text = "DEMO",
                                        containerColor = DemoCrimson.copy(alpha = 0.3f),
                                        contentColor = AlabasterIvory
                                    )
                                }
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = AlabasterIvory,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.genre} · ${item.releaseYear} · ${item.durationMinutes}m · ★ ${item.starRating}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedPewter
                            )
                        }
                        IconButton(
                            onClick = {
                                isAddingNew = false
                                editingItem = item
                            },
                            modifier = Modifier.testTag("admin_edit_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${item.title}",
                                tint = ChampagneGold
                            )
                        }
                        IconButton(
                            onClick = { pendingDelete = item },
                            modifier = Modifier.testTag("admin_delete_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete ${item.title}",
                                tint = SoftError
                            )
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Modal Dialog
    editingItem?.let { initial ->
        AdminContentEditorDialog(
            initial = initial,
            isNew = isAddingNew,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onSaveContent(updated, isAddingNew)
                editingItem = null
            }
        )
    }

    // Delete Confirmation
    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = ElevatedCard,
            title = { Text("Delete Title?", color = AlabasterIvory) },
            text = { Text("Remove \"${target.title}\" from your local catalog?", color = WarmParchment) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteContent(target.id, target.title)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftError,
                        contentColor = VoidObsidian
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel), color = WarmParchment)
                }
            }
        )
    }

    // Reset Catalog Confirmation
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ElevatedCard,
            title = { Text("Reset Sample Catalog?", color = AlabasterIvory) },
            text = { Text("This restores the original POP'S ENTERTAINMENT sample lineup and initial demo watch progress.", color = WarmParchment) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetCatalog()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrushedGold,
                        contentColor = VoidObsidian
                    )
                ) {
                    Text(stringResource(R.string.action_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(stringResource(R.string.action_cancel), color = WarmParchment)
                }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SmokedSlate,
        border = BorderStroke(0.75.dp, HairlineGoldSlate),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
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

@Composable
private fun AdminContentEditorDialog(
    initial: ContentEntity,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (ContentEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var subtitle by remember { mutableStateOf(initial.subtitle) }
    var genre by remember { mutableStateOf(initial.genre) }
    var yearText by remember { mutableStateOf(initial.releaseYear.toString()) }
    var durationText by remember { mutableStateOf(initial.durationMinutes.toString()) }
    var synopsis by remember { mutableStateOf(initial.synopsis) }
    var category by remember { mutableStateOf(initial.categoryEnum) }
    var artwork by remember { mutableStateOf(initial.artworkEnum) }
    var isPremium by remember { mutableStateOf(initial.isPremium) }
    var isFeatured by remember { mutableStateOf(initial.isFeatured) }
    var isOriginal by remember { mutableStateOf(initial.isOriginal) }
    var isDemoChannel by remember { mutableStateOf(initial.isDemoChannel) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrushedGold,
        unfocusedBorderColor = HairlineGoldSlate,
        focusedTextColor = AlabasterIvory,
        unfocusedTextColor = AlabasterIvory
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedCard,
        title = {
            Text(
                text = if (isNew) "Add Catalog Title" else "Edit Title",
                color = AlabasterIvory
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Title *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Tagline") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Mins") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Category", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ContentCategory.entries) { cat ->
                        val selected = category == cat
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) BrushedGold else SmokedSlate,
                            border = BorderStroke(0.75.dp, if (selected) ChampagneGold else HairlineGoldSlate)
                        ) {
                            Text(
                                text = cat.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) VoidObsidian else WarmParchment,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text("Poster Style", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ArtworkKey.entries.take(4)) { key ->
                        val selected = artwork == key
                        Surface(
                            onClick = { artwork = key },
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) GoldWash else SmokedSlate,
                            border = BorderStroke(0.75.dp, if (selected) BrushedGold else HairlineGoldSlate)
                        ) {
                            Text(
                                text = key.name.replace("_", " ").lowercase().replaceFirstChar(Char::uppercase),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ChampagneGold else WarmParchment,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                ToggleRow("Gold / Premium", isPremium) { isPremium = it }
                ToggleRow("POP'S Original", isOriginal) { isOriginal = it }
                ToggleRow("Featured Hero", isFeatured) { isFeatured = it }
                ToggleRow("Demo Channel Badge", isDemoChannel) { isDemoChannel = it }

                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Synopsis") },
                    minLines = 2,
                    maxLines = 4,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                errorMsg?.let {
                    Text(it, color = SoftError, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val yr = yearText.toIntOrNull()
                    val dur = durationText.toIntOrNull()
                    when {
                        trimmedTitle.isEmpty() -> errorMsg = "Title is required."
                        yr == null || yr < 1920 || yr > 2035 -> errorMsg = "Enter a valid year."
                        dur == null || dur < 1 -> errorMsg = "Duration must be at least 1 min."
                        else -> onSave(
                            initial.copy(
                                title = trimmedTitle,
                                subtitle = subtitle.trim().ifEmpty { genre.trim() },
                                genre = genre.trim().ifEmpty { "Drama" },
                                releaseYear = yr,
                                durationMinutes = dur,
                                category = category.name,
                                artworkKey = artwork.name,
                                isPremium = isPremium,
                                isFeatured = isFeatured,
                                isOriginal = isOriginal,
                                isDemoChannel = isDemoChannel,
                                synopsis = synopsis.trim().ifEmpty { "Original sample content." }
                            )
                        )
                    }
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
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = WarmParchment)
            }
        }
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = WarmParchment)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidObsidian,
                checkedTrackColor = BrushedGold
            )
        )
    }
}
