package com.bookdesk.app.ui.settings

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAndPlatformScreen(
    platforms: List<Platform>,
    useDynamicColor: Boolean,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSavePlatform: (Platform?, String, PlatformCategory, String?) -> Unit,
    onArchiveOrDeletePlatform: (Platform) -> Unit,
    onRestorePlatform: (Platform) -> Unit,
    onSyncMicrosoftTodo: () -> Unit,
    onSyncInstagram: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingPlatform by remember { mutableStateOf<Platform?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Beheer & Koppelingen",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Instellingen & Platformbeheer",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        // 1. Publicatieplatformen CRUD-beheer
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Publicatieplatformen (CRUD)",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Beheer waar jij recenseert. Gebruikte platformen worden veilig gearchiveerd zodat statistieken behouden blijven.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                editingPlatform = null
                                showEditorSheet = true
                            }
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nieuw")
                        }
                    }
                }
            }
        }

        items(platforms, key = { it.id }) { platform ->
            PlatformManageRow(
                platform = platform,
                onEdit = {
                    editingPlatform = platform
                    showEditorSheet = true
                },
                onArchiveOrDelete = { onArchiveOrDeletePlatform(platform) },
                onRestore = { onRestorePlatform(platform) }
            )
        }

        // 2. Externe Koppelingen (Instagram Graph API & Microsoft To Do Graph API)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Externe Synchronisatie",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Microsoft To Do (2-wegs Wishlist)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Lijst: 'Boeken Wishlist' via Microsoft Graph API",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onSyncMicrosoftTodo) {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Instagram Creator / Graph API", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Dagelijkse snapshot van volgers, bereik & gekoppelde recensie-posts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onSyncInstagram) {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Snapshot")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Material You Dynamic Color", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Uit = Warm BookDesk-palet (crème, bosgroen & terracotta)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = useDynamicColor, onCheckedChange = onToggleDynamicColor)
                    }
                }
            }
        }
    }

    // Bottom Sheet voor Toevoegen / Bewerken van een Publicatieplatform
    if (showEditorSheet) {
        var name by remember(editingPlatform) { mutableStateOf(editingPlatform?.name.orEmpty()) }
        var category by remember(editingPlatform) {
            mutableStateOf(editingPlatform?.category ?: PlatformCategory.BOOKSTORE)
        }
        var baseUrl by remember(editingPlatform) { mutableStateOf(editingPlatform?.baseUrl.orEmpty()) }

        ModalBottomSheet(
            onDismissRequest = { showEditorSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (editingPlatform == null) "Nieuw publicatieplatform" else "Platform wijzigen",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Naam (bijv. Bol.com, Substack, StoryGraph)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Basis-URL (optioneel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Categorie:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlatformCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.labelNl) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        enabled = name.isNotBlank(),
                        onClick = {
                            onSavePlatform(editingPlatform, name, category, baseUrl)
                            showEditorSheet = false
                        }
                    ) {
                        Text("Opslaan")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PlatformManageRow(
    platform: Platform,
    onEdit: () -> Unit,
    onArchiveOrDelete: () -> Unit,
    onRestore: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (platform.isActive) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (platform.isActive) platform.name else "${platform.name} (Gearchiveerd)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = listOfNotNull(platform.category.labelNl, platform.baseUrl).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Wijzig ${platform.name}")
                }
                if (platform.isActive) {
                    IconButton(onClick = onArchiveOrDelete) {
                        Icon(
                            Icons.Outlined.Archive,
                            contentDescription = "Archiveer of verwijder ${platform.name}",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                } else {
                    IconButton(onClick = onRestore) {
                        Icon(
                            Icons.Outlined.Unarchive,
                            contentDescription = "Herstel ${platform.name}",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Instellingen & Platformbeheer - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Instellingen & Platformbeheer - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun SettingsScreenPreview() {
    BookDeskTheme {
        SettingsAndPlatformScreen(
            platforms = PreviewSeedData.platforms,
            useDynamicColor = false,
            onToggleDynamicColor = {},
            onSavePlatform = { _, _, _, _ -> },
            onArchiveOrDeletePlatform = {},
            onRestorePlatform = {},
            onSyncMicrosoftTodo = {},
            onSyncInstagram = {}
        )
    }
}
