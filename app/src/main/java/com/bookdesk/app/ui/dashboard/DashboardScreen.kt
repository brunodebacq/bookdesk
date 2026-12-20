package com.bookdesk.app.ui.dashboard

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.QueuePlayNext
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.components.BookCoverArtwork
import com.bookdesk.app.ui.components.ConfidentialBadge
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme
import com.bookdesk.app.ui.theme.InstagramMagenta
import com.bookdesk.app.ui.theme.SuccessMoss
import kotlin.math.roundToInt

data class DashboardUiState(
    val primaryBook: Book?,
    val secondaryReadingBooks: List<Book>,
    val libraryPrimaryCandidates: List<Book> = emptyList(),
    val reviewQueueCount: Int,
    val betaFeedbackQueueCount: Int,
    val latestInstagramSnapshot: InstagramMetricSnapshot?,
    val instagram30dGrowth: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onOpenBookDetail: (String) -> Unit,
    onUpdateProgress: (Book, Int) -> Unit,
    onSaveQuickNote: (Book, String) -> Unit,
    onMoveToQueue: (Book) -> Unit,
    onPromoteSecondaryToPrimary: (Book) -> Unit,
    onOpenLibrary: () -> Unit = {},
    onOpenReviewQueue: () -> Unit,
    onOpenInstagramStats: () -> Unit,
    onAddViaIsbnScanner: () -> Unit,
    onAddViaDatabaseSearch: () -> Unit,
    onAddManually: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddBookSheet by remember { mutableStateOf(false) }
    var showLibraryPickerSheet by remember { mutableStateOf(false) }
    var noteEditorBook by remember { mutableStateOf<Book?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddBookSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Outlined.Add, contentDescription = "Boek toevoegen") },
                text = { Text("Boek toevoegen") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Warme redactionele begroeting
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Jouw Leeswerkplek",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Welkom terug op BookDesk",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // 2. Snelle Overzichts-Widgets: Recensiewachtrij + Instagram-volgers & groei
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OverviewStatWidget(
                        title = "Recensiewachtrij",
                        primaryValue = "${state.reviewQueueCount + state.betaFeedbackQueueCount}",
                        subtitle = if (state.betaFeedbackQueueCount > 0) {
                            "${state.reviewQueueCount} recensies • ${state.betaFeedbackQueueCount} proeflees"
                        } else {
                            "Klaar om te schrijven"
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.RateReview,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        badgeText = "Open wachtrij",
                        badgeColor = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenReviewQueue,
                        modifier = Modifier.weight(1f)
                    )

                    val followers = state.latestInstagramSnapshot?.followersCount ?: 4482
                    val growthPrefix = if (state.instagram30dGrowth >= 0) "+" else ""
                    OverviewStatWidget(
                        title = "Instagram",
                        primaryValue = formatDutchNumber(followers),
                        subtitle = "Volgers (laatste 30d)",
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.TrendingUp,
                                contentDescription = null,
                                tint = InstagramMagenta,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        badgeText = "$growthPrefix${state.instagram30dGrowth} deze maand",
                        badgeColor = SuccessMoss,
                        onClick = onOpenInstagramStats,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Prominente "Nu aan het lezen" Hero-Card voor het primaire focusboek
            item {
                if (state.primaryBook != null) {
                    PrimaryReadingHeroCard(
                        book = state.primaryBook,
                        onOpenDetail = { onOpenBookDetail(state.primaryBook.id) },
                        onProgressChange = { newPage -> onUpdateProgress(state.primaryBook, newPage) },
                        onQuickNoteClick = { noteEditorBook = state.primaryBook },
                        onMoveToQueueClick = { onMoveToQueue(state.primaryBook) }
                    )
                } else {
                    EmptyPrimaryBookCard(
                        onPickFromLibrary = { showLibraryPickerSheet = true },
                        onAddBook = { showAddBookSheet = true }
                    )
                }
            }

            // 4. Horizontale rij voor secundaire boeken die tegelijkertijd worden gelezen
            if (state.secondaryReadingBooks.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ook aan het lezen",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${state.secondaryReadingBooks.size} secundair",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(state.secondaryReadingBooks, key = { it.id }) { secondaryBook ->
                                SecondaryReadingBookCard(
                                    book = secondaryBook,
                                    onClick = { onOpenBookDetail(secondaryBook.id) },
                                    onPromoteToPrimary = { onPromoteSecondaryToPrimary(secondaryBook) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Snelle actie Bottom Sheet voor Boek Toevoegen (ISBN-scanner / Open DB / Handmatig)
    if (showAddBookSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddBookSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Nieuw boek of manuscript toevoegen",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Kies hoe je het boek op je boekenplank wilt plaatsen:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                QuickAddOptionCard(
                    title = "Scan ISBN-barcode",
                    description = "Gebruik de camera om titel, auteur en omslag direct op te halen.",
                    icon = { Icon(Icons.Outlined.CameraAlt, contentDescription = null) },
                    onClick = {
                        showAddBookSheet = false
                        onAddViaIsbnScanner()
                    }
                )
                QuickAddOptionCard(
                    title = "Zoek in open boekendatabase",
                    description = "Zoek op titel of auteur via Google Books / Open Library.",
                    icon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    onClick = {
                        showAddBookSheet = false
                        onAddViaDatabaseSearch()
                    }
                )
                QuickAddOptionCard(
                    title = "Handmatig of Proeflees-manuscript",
                    description = "Ideaal voor ARCs zonder ISBN of vertrouwelijke manuscripten van auteurs.",
                    icon = { Icon(Icons.Outlined.EditNote, contentDescription = null) },
                    onClick = {
                        showAddBookSheet = false
                        onAddManually()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Bottom Sheet: Kies een aanwezig boek uit je Bibliotheek (TBR / Secundair lezen) als Primair Focusboek
    if (showLibraryPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLibraryPickerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Kies je primaire focusboek",
                    style = MaterialTheme.typography.titleLarge
                )
                if (state.libraryPrimaryCandidates.isEmpty()) {
                    Text(
                        text = "Er staan momenteel geen boeken klaar op je TBR-plank. Open de Bibliotheek of voeg een nieuw boek toe.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = {
                                showLibraryPickerSheet = false
                                onOpenLibrary()
                            }
                        ) {
                            Text("Open Bibliotheek")
                        }
                        Button(
                            onClick = {
                                showLibraryPickerSheet = false
                                showAddBookSheet = true
                            }
                        ) {
                            Text("Nieuw boek toevoegen")
                        }
                    }
                } else {
                    Text(
                        text = "Selecteer een boek van je plank om direct als primair focusboek te starten:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    state.libraryPrimaryCandidates.take(6).forEach { candidate ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onPromoteSecondaryToPrimary(candidate)
                                    showLibraryPickerSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverArtwork(book = candidate, width = 46.dp, height = 68.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = candidate.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${candidate.authorsDisplay} • ${candidate.workflowStatus.labelNl}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Kies",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showLibraryPickerSheet = false
                            onOpenLibrary()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open volledige Bibliotheek")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Snelle Notitie Bottom Sheet zodat de lezer in de context blijft
    noteEditorBook?.let { targetBook ->
        var noteText by remember(targetBook.id) { mutableStateOf(targetBook.notes) }
        ModalBottomSheet(
            onDismissRequest = { noteEditorBook = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Leesnotitie — ${targetBook.title}",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Quote, invalshoek voor recensie of indruk") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            onSaveQuickNote(targetBook, noteText)
                            noteEditorBook = null
                        }
                    ) {
                        Text("Notitie opslaan")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PrimaryReadingHeroCard(
    book: Book,
    onOpenDetail: () -> Unit,
    onProgressChange: (Int) -> Unit,
    onQuickNoteClick: () -> Unit,
    onMoveToQueueClick: () -> Unit
) {
    var sliderPage by remember(book.id, book.currentPage) {
        mutableFloatStateOf(book.currentPage.toFloat())
    }
    val livePercent = if (book.pageCount > 0) {
        ((sliderPage / book.pageCount.toFloat()).coerceIn(0f, 1f) * 100f).roundToInt()
    } else 0
    val animatedProgress by animateFloatAsState(
        targetValue = if (book.pageCount > 0) (sliderPage / book.pageCount.toFloat()).coerceIn(0f, 1f) else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "heroReadingProgress"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Nu aan het lezen • Primair focusboek",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "$livePercent%",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (book.isConfidential) {
                ConfidentialBadge()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCoverArtwork(
                    book = book,
                    width = 114.dp,
                    height = 170.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = book.authorsDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val metaParts = listOfNotNull(book.publisher, book.genre, book.format.labelNl)
                    Text(
                        text = metaParts.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Pagina ${sliderPage.roundToInt()} van ${book.pageCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Vloeiende leesvoortgang-slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                if (book.pageCount > 0) {
                    Slider(
                        value = sliderPage,
                        onValueChange = { sliderPage = it },
                        onValueChangeFinished = { onProgressChange(sliderPage.roundToInt()) },
                        valueRange = 0f..book.pageCount.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        )
                    )
                }
            }

            // Snelle actieknoppen onderaan de Hero-Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onQuickNoteClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (book.isBetaRead) "Correctie" else "Notitie")
                }

                Button(
                    onClick = onMoveToQueueClick,
                    modifier = Modifier.weight(1.15f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoveToInbox,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (book.isBetaRead) "Naar Feedback" else "Naar Wachtrij")
                }
            }
        }
    }
}

@Composable
private fun SecondaryReadingBookCard(
    book: Book,
    onClick: () -> Unit,
    onPromoteToPrimary: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCoverArtwork(
                    book = book,
                    width = 64.dp,
                    height = 96.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = book.authorsDisplay,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${book.progressPercent}% • p. ${book.currentPage}/${book.pageCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { book.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            OutlinedButton(
                onClick = onPromoteToPrimary,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.QueuePlayNext,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Maak primair focusboek", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun OverviewStatWidget(
    title: String,
    primaryValue: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    badgeText: String,
    badgeColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                icon()
            }
            Text(
                text = primaryValue,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = badgeColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun EmptyPrimaryBookCard(
    onPickFromLibrary: () -> Unit,
    onAddBook: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Geen primair focusboek geselecteerd",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Selecteer een aanwezig boek uit je Bibliotheek (TBR / Aan het lezen) of voeg een nieuw boek toe.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(onClick = onPickFromLibrary) {
                    Text("Kies uit Bibliotheek")
                }
                FilledTonalButton(onClick = onAddBook) {
                    Text("Nieuw boek")
                }
            }
        }
    }
}

@Composable
private fun QuickAddOptionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    icon()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatDutchNumber(value: Int): String =
    value.toString().reversed().chunked(3).joinToString(".").reversed()

@Preview(name = "Dashboard - Licht (Crème & Bosgroen)", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Dashboard - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun DashboardScreenPreview() {
    BookDeskTheme {
        DashboardScreen(
            state = DashboardUiState(
                primaryBook = PreviewSeedData.primaryReadingBook,
                secondaryReadingBooks = listOf(
                    PreviewSeedData.betaReadManuscript,
                    PreviewSeedData.secondaryAudiobook
                ),
                reviewQueueCount = 2,
                betaFeedbackQueueCount = 1,
                latestInstagramSnapshot = PreviewSeedData.instagramSnapshots.last(),
                instagram30dGrowth = 187
            ),
            onOpenBookDetail = {},
            onUpdateProgress = { _, _ -> },
            onSaveQuickNote = { _, _ -> },
            onMoveToQueue = {},
            onPromoteSecondaryToPrimary = {},
            onOpenReviewQueue = {},
            onOpenInstagramStats = {},
            onAddViaIsbnScanner = {},
            onAddViaDatabaseSearch = {},
            onAddManually = {}
        )
    }
}
