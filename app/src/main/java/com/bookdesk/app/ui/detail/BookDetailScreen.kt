package com.bookdesk.app.ui.detail

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdesk.app.domain.model.BetaReadFeedback
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.InstagramPostCandidate
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.domain.model.toAuthorMarkdownReport
import com.bookdesk.app.ui.components.AnimatedPlatformToggleChip
import com.bookdesk.app.ui.components.BookCoverArtwork
import com.bookdesk.app.ui.components.ConfidentialBadge
import com.bookdesk.app.ui.components.StarRatingRow
import com.bookdesk.app.ui.components.WorkflowStatusPill
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme
import com.bookdesk.app.ui.theme.InstagramMagenta
import kotlin.math.roundToInt

data class BookDetailUiState(
    val book: Book,
    val activePlatforms: List<Platform>,
    val platformStatuses: List<ReviewPlatformStatus>,
    val betaFeedbackItems: List<BetaReadFeedback>,
    val recentInstagramPosts: List<InstagramPostCandidate>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookDetailScreen(
    state: BookDetailUiState,
    onNavigateBack: () -> Unit,
    onUpdateBook: (Book) -> Unit,
    onPromoteToPrimary: () -> Unit = {},
    onUpdateProgress: (Int) -> Unit,
    onChangeWorkflowStatus: (WorkflowStatus) -> Unit,
    onTogglePlatform: (Platform, ReviewPlatformStatus?) -> Unit,
    onLinkInstagramPost: (InstagramPostCandidate) -> Unit,
    onAddBetaFeedback: (FeedbackCategory, String, String) -> Unit,
    onToggleFeedbackResolved: (BetaReadFeedback) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val book = state.book
    var selectedTab by remember(book.id) {
        mutableIntStateOf(if (book.isBetaRead) 1 else 0)
    }
    var showStatusSheet by remember { mutableStateOf(false) }
    var showAddFeedbackSheet by remember { mutableStateOf(false) }
    var showMarkdownPreviewSheet by remember { mutableStateOf(false) }
    var showInstagramLinkerSheet by remember { mutableStateOf(false) }

    val markdownReport = remember(book, state.betaFeedbackItems) {
        state.betaFeedbackItems.toAuthorMarkdownReport(book)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Boekdetails",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Terug"
                        )
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = { showStatusSheet = true },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Status", style = MaterialTheme.typography.labelMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Grote boekomslag + kernmetadata header
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (book.isConfidential) {
                            ConfidentialBadge()
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            BookCoverArtwork(
                                book = book,
                                width = 112.dp,
                                height = 166.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WorkflowStatusPill(status = book.workflowStatus)
                                Text(
                                    text = book.title,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = book.authorsDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = listOfNotNull(
                                        book.publisher,
                                        book.genre,
                                        book.format.labelNl
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!book.isbn.isNullOrBlank()) {
                                    Text(
                                        text = "ISBN ${book.isbn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!book.authorContact.isNullOrBlank()) {
                                    Text(
                                        text = "Auteur: ${book.authorContact}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Beoordeling & Vertrouwelijk Manuscript-schakelaar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Jouw beoordeling",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                StarRatingRow(
                                    rating = book.rating,
                                    onRatingChanged = { newRating ->
                                        onUpdateBook(book.copy(rating = newRating))
                                    }
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Embargo / NDA",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Switch(
                                    checked = book.isConfidential,
                                    onCheckedChange = { confidential ->
                                        onUpdateBook(book.copy(isConfidential = confidential))
                                    }
                                )
                            }
                        }

                        if (book.workflowStatus == WorkflowStatus.READING && book.isPrimaryRead) {
                            FilledTonalButton(
                                onClick = { onUpdateBook(book.copy(isPrimaryRead = false)) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Actief primair focusboek (tik om op secundair te zetten)")
                            }
                        } else {
                            FilledTonalButton(
                                onClick = onPromoteToPrimary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Start als primair focusboek op Dashboard")
                            }
                        }
                    }
                }
            }

            // 2. Tabbladen: Overzicht & Publicatie vs. Proeflezen / Beta Reading
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Recensie & Platformen") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text("Proeflezen (${state.betaFeedbackItems.size})")
                        }
                    )
                }
            }

            if (selectedTab == 0) {
                // Leesvoortgang sectie
                item {
                    var sliderPage by remember(book.id, book.currentPage) {
                        mutableFloatStateOf(book.currentPage.toFloat())
                    }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Leesvoortgang",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Pagina ${sliderPage.roundToInt()} / ${book.pageCount} (${book.progressPercent}%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (book.pageCount > 0) {
                                Slider(
                                    value = sliderPage,
                                    onValueChange = { sliderPage = it },
                                    onValueChangeFinished = { onUpdateProgress(sliderPage.roundToInt()) },
                                    valueRange = 0f..book.pageCount.toFloat()
                                )
                            }
                        }
                    }
                }

                // Publicatie-toggles & Instagram-koppeling (verborgen of gewaarschuwd indien onder NDA)
                item {
                    val statusByPlatform = remember(state.platformStatuses) {
                        state.platformStatuses.associateBy { it.platformId }
                    }
                    val igPlatform = state.activePlatforms.firstOrNull {
                        it.name.equals("Instagram", ignoreCase = true)
                    }
                    val igStatus = igPlatform?.let { statusByPlatform[it.id] }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Publicatieplatformen",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (book.isConfidential) {
                                Text(
                                    text = "Let op: dit werk staat gemarkeerd als vertrouwelijk manuscript (NDA). Publiceer pas na vrijgave door de auteur of uitgeverij.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.activePlatforms.forEach { platform ->
                                    val existing = statusByPlatform[platform.id]
                                    AnimatedPlatformToggleChip(
                                        name = platform.name,
                                        isPosted = existing?.isPosted == true,
                                        onClick = { onTogglePlatform(platform, existing) }
                                    )
                                }
                            }

                            if (!book.isConfidential) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Instagram Engagement Tracking",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = InstagramMagenta
                                        )
                                        Text(
                                            text = if (igStatus?.externalMediaId != null) {
                                                "Gekoppeld: ♥ ${igStatus.likesCount ?: 0} • 🔖 ${igStatus.savesCount ?: 0} saves • 💬 ${igStatus.commentsCount ?: 0}"
                                            } else {
                                                "Koppel je recensie-post om likes & saves te meten."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    FilledTonalButton(onClick = { showInstagramLinkerSheet = true }) {
                                        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (igStatus?.externalMediaId != null) "Wijzig" else "Koppel")
                                    }
                                }
                            }
                        }
                    }
                }

                // Recensienotities & favoriete quotes
                item {
                    var draftNotes by remember(book.id, book.notes) { mutableStateOf(book.notes) }
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Recensie-invalshoek & Quotes",
                                style = MaterialTheme.typography.titleMedium
                            )
                            OutlinedTextField(
                                value = draftNotes,
                                onValueChange = { draftNotes = it },
                                minLines = 4,
                                placeholder = { Text("Noteer hier je favoriete citaten en kernpunten voor je recensie...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { onUpdateBook(book.copy(notes = draftNotes)) }
                                ) {
                                    Text("Notities bewaren")
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 2: Proeflezen / Beta Reading (Gestructureerde correctienotities + Markdown Export)
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Proeflees- & Correctiewerkplek",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Verzamel gestructureerde feedback per hoofdstuk of pagina en exporteer als strak Markdown-rapport voor de auteur.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showAddFeedbackSheet = true },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.AddComment, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Nieuwe opmerking")
                                }

                                OutlinedButton(
                                    onClick = { showMarkdownPreviewSheet = true },
                                    enabled = state.betaFeedbackItems.isNotEmpty(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Exporteer (MD)")
                                }
                            }
                        }
                    }
                }

                if (state.betaFeedbackItems.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Nog geen correctienotities toegevoegd",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Tik op 'Nieuwe opmerking' om taalfouten, plotgaten of stijlsuggesties met hoofdstuk/paginanummer vast te leggen.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.betaFeedbackItems, key = { it.id }) { item ->
                        BetaFeedbackItemCard(
                            item = item,
                            onToggleResolved = { onToggleFeedbackResolved(item) }
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheet 1: Workflow-status wijzigen
    if (showStatusSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStatusSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Verplaats in BookDesk-workflow",
                    style = MaterialTheme.typography.titleLarge
                )
                WorkflowStatus.entries.forEach { status ->
                    val isCurrent = status == book.workflowStatus
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onChangeWorkflowStatus(status)
                                showStatusSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = status.labelNl,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                            if (isCurrent) {
                                Text(
                                    text = "Huidig",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Bottom Sheet 2: Nieuwe gestructureerde Beta-Read correctienotitie toevoegen
    if (showAddFeedbackSheet) {
        var selectedCategory by remember { mutableStateOf(FeedbackCategory.PLOT_CONTINUITY) }
        var locationRef by remember { mutableStateOf("p. ${book.currentPage}") }
        var commentText by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAddFeedbackSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Correctienotitie toevoegen",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Type opmerking:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeedbackCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.labelNl) }
                        )
                    }
                }
                OutlinedTextField(
                    value = locationRef,
                    onValueChange = { locationRef = it },
                    label = { Text("Hoofdstuk / Pagina (bijv. Hfdst. 4, p. 62)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Opmerking of suggestie voor de auteur") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        enabled = commentText.isNotBlank(),
                        onClick = {
                            onAddBetaFeedback(selectedCategory, locationRef, commentText)
                            showAddFeedbackSheet = false
                        }
                    ) {
                        Text("Toevoegen aan rapport")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Bottom Sheet 3: Markdown Export-preview & Delen met Auteur via Android Share Sheet
    if (showMarkdownPreviewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMarkdownPreviewSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Markdown-export voor Auteur",
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = markdownReport,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 14,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/markdown"
                            putExtra(Intent.EXTRA_SUBJECT, "Proefleesrapport: ${book.title}")
                            putExtra(Intent.EXTRA_TEXT, markdownReport)
                        }
                        context.startActivity(
                            Intent.createChooser(sendIntent, "Deel proefleesrapport met auteur")
                        )
                        showMarkdownPreviewSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verstuur Markdown naar auteur")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Bottom Sheet 4: Instagram-post koppelen vanuit detailpagina
    if (showInstagramLinkerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInstagramLinkerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Koppel Instagram-post",
                    style = MaterialTheme.typography.titleLarge
                )
                state.recentInstagramPosts.forEach { post ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onLinkInstagramPost(post)
                                showInstagramLinkerSheet = false
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = post.captionPreview, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "♥ ${post.likesCount} likes • 🔖 ${post.savesCount} saves",
                                style = MaterialTheme.typography.labelSmall,
                                color = InstagramMagenta
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BetaFeedbackItemCard(
    item: BetaReadFeedback,
    onToggleResolved: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleResolved)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (item.isResolved) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = "Markeer als besproken",
                tint = if (item.isResolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(top = 2.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.category.badgeShort,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = item.chapterOrPage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = item.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (item.isResolved) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isResolved) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Preview(name = "Boekdetail (Proeflees Manuscript) - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Boekdetail (Proeflees Manuscript) - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun BookDetailBetaReadPreview() {
    BookDeskTheme {
        BookDetailScreen(
            state = BookDetailUiState(
                book = PreviewSeedData.betaReadManuscript,
                activePlatforms = PreviewSeedData.platforms,
                platformStatuses = emptyList(),
                betaFeedbackItems = PreviewSeedData.betaFeedbackSamples.filter {
                    it.bookId == PreviewSeedData.betaReadManuscript.id
                },
                recentInstagramPosts = PreviewSeedData.recentInstagramPosts
            ),
            onNavigateBack = {},
            onUpdateBook = {},
            onUpdateProgress = {},
            onChangeWorkflowStatus = {},
            onTogglePlatform = { _, _ -> },
            onLinkInstagramPost = {},
            onAddBetaFeedback = { _, _, _ -> },
            onToggleFeedbackResolved = {}
        )
    }
}

@Preview(name = "Boekdetail (Recensie & Platformen) - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun BookDetailRegularReviewPreview() {
    BookDeskTheme {
        BookDetailScreen(
            state = BookDetailUiState(
                book = PreviewSeedData.queueBook1,
                activePlatforms = PreviewSeedData.platforms,
                platformStatuses = PreviewSeedData.reviewPlatformStatuses.filter {
                    it.bookId == PreviewSeedData.queueBook1.id
                },
                betaFeedbackItems = emptyList(),
                recentInstagramPosts = PreviewSeedData.recentInstagramPosts
            ),
            onNavigateBack = {},
            onUpdateBook = {},
            onUpdateProgress = {},
            onChangeWorkflowStatus = {},
            onTogglePlatform = { _, _ -> },
            onLinkInstagramPost = {},
            onAddBetaFeedback = { _, _, _ -> },
            onToggleFeedbackResolved = {}
        )
    }
}
