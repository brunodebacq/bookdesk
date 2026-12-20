package com.bookdesk.app.ui.library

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.bookdesk.app.domain.model.BookFormat
import com.bookdesk.app.domain.model.BookSourceType
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.components.BookCoverArtwork
import com.bookdesk.app.ui.components.WorkflowStatusPill
import com.bookdesk.app.ui.preview.PreviewSeedData
import com.bookdesk.app.ui.theme.BookDeskTheme
import java.time.LocalDate

enum class AddBookSheetMode {
    MANUAL,
    DATABASE_SEARCH
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    books: List<Book>,
    searchResults: List<Book>,
    initialAddMode: AddBookSheetMode? = null,
    onClearInitialAddMode: () -> Unit = {},
    onOpenBookDetail: (String) -> Unit,
    onSearchOpenDatabase: (String) -> Unit,
    onAddBook: (Book) -> Unit,
    onOpenIsbnScanner: () -> Unit,
    onMoveWishlistToReceived: (Book) -> Unit,
    onPromoteToPrimary: (Book) -> Unit = {},
    onSyncMicrosoftTodo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var activeAddMode by remember(initialAddMode) { mutableStateOf(initialAddMode) }

    val tabs = listOf("Alle", "Ontvangen (TBR)", "Verwacht", "Proeflezen", "Wishlist (To Do)", "Archief")

    val filteredBooks = remember(books, selectedTab, searchQuery) {
        books.filter { book ->
            val matchesTab = when (selectedTab) {
                1 -> book.workflowStatus == WorkflowStatus.RECEIVED_TBR || book.workflowStatus == WorkflowStatus.READING
                2 -> book.workflowStatus == WorkflowStatus.EXPECTED
                3 -> book.isBetaRead
                4 -> book.workflowStatus == WorkflowStatus.WISHLIST
                5 -> book.workflowStatus == WorkflowStatus.PUBLISHED || book.workflowStatus == WorkflowStatus.COMPLETED_INTERNAL
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                book.title.contains(searchQuery, ignoreCase = true) ||
                book.authorsDisplay.contains(searchQuery, ignoreCase = true) ||
                book.publisher?.contains(searchQuery, ignoreCase = true) == true
            matchesTab && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { activeAddMode = AddBookSheetMode.MANUAL },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Boek toevoegen")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Digitale Boekenplank",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Bibliotheek & Wishlist",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenIsbnScanner) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ISBN")
                        }
                        OutlinedButton(onClick = { activeAddMode = AddBookSheetMode.DATABASE_SEARCH }) {
                            Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Online DB")
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Filter je plank op titel, auteur of uitgeverij...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    tabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) }
                        )
                    }
                }
            }

            // Microsoft To Do 2-wegs sync banner op het Wishlist-tabblad
            if (selectedTab == 4) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "2-wegs Microsoft To Do Sync actief",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Boeken verplaatsen naar 'Ontvangen' vinkt de taak automatisch af in Microsoft To Do.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = onSyncMicrosoftTodo) {
                                Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync nu")
                            }
                        }
                    }
                }
            }

            items(filteredBooks, key = { it.id }) { book ->
                val isPrimary = book.workflowStatus == WorkflowStatus.READING && book.isPrimaryRead
                val canStartPrimary = !isPrimary && book.workflowStatus in setOf(
                    WorkflowStatus.RECEIVED_TBR,
                    WorkflowStatus.READING,
                    WorkflowStatus.EXPECTED
                )
                LibraryBookRowCard(
                    book = book,
                    onClick = { onOpenBookDetail(book.id) },
                    onMarkWishlistReceived = if (book.workflowStatus == WorkflowStatus.WISHLIST) {
                        { onMoveWishlistToReceived(book) }
                    } else null,
                    onStartPrimary = if (canStartPrimary) {
                        { onPromoteToPrimary(book) }
                    } else null
                )
            }
        }
    }

    // Bottom Sheet: Open Database Zoeken OF Volledig Handmatig / Manuscript-invoerformulier
    activeAddMode?.let { mode ->
        ModalBottomSheet(
            onDismissRequest = {
                activeAddMode = null
                onClearInitialAddMode()
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            if (mode == AddBookSheetMode.DATABASE_SEARCH) {
                var dbQuery by remember { mutableStateOf("") }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Zoek in Google Books / Open Library",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = dbQuery,
                            onValueChange = { dbQuery = it },
                            placeholder = { Text("Titel, auteur of ISBN...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { onSearchOpenDatabase(dbQuery) }) {
                            Text("Zoek")
                        }
                    }

                    searchResults.take(5).forEach { candidate ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAddBook(candidate)
                                    activeAddMode = null
                                    onClearInitialAddMode()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCoverArtwork(book = candidate, width = 46.dp, height = 68.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = candidate.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${candidate.authorsDisplay} • ${candidate.publisher ?: "Onbekend"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "+ Toevoegen",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            } else {
                var title by remember { mutableStateOf("") }
                var author by remember { mutableStateOf("") }
                var publisher by remember { mutableStateOf("") }
                var genre by remember { mutableStateOf("Literaire Fictie") }
                var pagesText by remember { mutableStateOf("320") }
                var pubDateText by remember { mutableStateOf("2027-02-15") }
                var initialStatus by remember { mutableStateOf(WorkflowStatus.RECEIVED_TBR) }
                var isBetaManuscript by remember { mutableStateOf(false) }
                var isConfidential by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Handmatig boek of manuscript toevoegen",
                        style = MaterialTheme.typography.titleLarge
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titel (of werktitel) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Auteur(s) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = publisher,
                            onValueChange = { publisher = it },
                            label = { Text("Uitgeverij") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { genre = it },
                            label = { Text("Genre") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = pagesText,
                            onValueChange = { pagesText = it.filter(Char::isDigit) },
                            label = { Text("Aantal pagina's") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pubDateText,
                            onValueChange = { pubDateText = it },
                            label = { Text("Publicatiedatum (JJJJ-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Startstatus:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            WorkflowStatus.RECEIVED_TBR,
                            WorkflowStatus.EXPECTED,
                            WorkflowStatus.WISHLIST,
                            WorkflowStatus.READING
                        ).forEach { st ->
                            FilterChip(
                                selected = initialStatus == st,
                                onClick = { initialStatus = st },
                                label = { Text(st.labelNl) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Proeflees-manuscript (Beta Read)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Activeert gestructureerde correctienotities & auteur-export",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isBetaManuscript,
                            onCheckedChange = {
                                isBetaManuscript = it
                                if (it) isConfidential = true
                            }
                        )
                    }

                    if (isBetaManuscript) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Vertrouwelijk onder Embargo (NDA)", style = MaterialTheme.typography.titleSmall)
                            Switch(checked = isConfidential, onCheckedChange = { isConfidential = it })
                        }
                    }

                    Button(
                        enabled = title.isNotBlank() && author.isNotBlank(),
                        onClick = {
                            val parsedDate = runCatching { LocalDate.parse(pubDateText) }.getOrNull()
                            onAddBook(
                                Book(
                                    title = title.trim(),
                                    authors = author.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    publisher = publisher.takeIf { it.isNotBlank() },
                                    genre = genre.takeIf { it.isNotBlank() },
                                    pageCount = pagesText.toIntOrNull() ?: 300,
                                    publicationDate = parsedDate,
                                    format = if (isBetaManuscript) BookFormat.MANUSCRIPT else BookFormat.PAPERBACK,
                                    sourceType = if (isBetaManuscript) BookSourceType.BETA_READ else BookSourceType.REVIEW_COPY,
                                    isConfidential = isConfidential,
                                    workflowStatus = initialStatus,
                                    coverAccentHex = if (isBetaManuscript) "#8E2A3A" else "#234A38"
                                )
                            )
                            activeAddMode = null
                            onClearInitialAddMode()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Opslaan op boekenplank")
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun LibraryBookRowCard(
    book: Book,
    onClick: () -> Unit,
    onMarkWishlistReceived: (() -> Unit)? = null,
    onStartPrimary: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverArtwork(book = book, width = 62.dp, height = 94.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WorkflowStatusPill(status = book.workflowStatus)
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(book.authorsDisplay, book.publisher).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.msTodoTaskId != null && book.workflowStatus == WorkflowStatus.WISHLIST) {
                    Text(
                        text = "Gekoppeld aan Microsoft To Do",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (onMarkWishlistReceived != null) {
                    OutlinedButton(onClick = onMarkWishlistReceived) {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ontvangen")
                    }
                }
                if (onStartPrimary != null) {
                    OutlinedButton(onClick = onStartPrimary) {
                        Text("Start primair", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Preview(name = "Bibliotheek & Wishlist - Licht", showBackground = true, widthDp = 412, heightDp = 915)
@Preview(
    name = "Bibliotheek & Wishlist - Donker",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    widthDp = 412,
    heightDp = 915
)
@Composable
private fun LibraryScreenPreview() {
    BookDeskTheme {
        LibraryScreen(
            books = PreviewSeedData.allBooks,
            searchResults = emptyList(),
            onOpenBookDetail = {},
            onSearchOpenDatabase = {},
            onAddBook = {},
            onOpenIsbnScanner = {},
            onMoveWishlistToReceived = {},
            onSyncMicrosoftTodo = {}
        )
    }
}
