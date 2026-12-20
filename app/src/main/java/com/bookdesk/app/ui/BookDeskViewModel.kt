package com.bookdesk.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookdesk.app.data.repository.BookDeskRepository
import com.bookdesk.app.domain.model.BetaReadFeedback
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.InstagramPostCandidate
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import com.bookdesk.app.ui.preview.PreviewSeedData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookDeskAppState(
    val books: List<Book> = PreviewSeedData.allBooks,
    val platforms: List<Platform> = PreviewSeedData.platforms,
    val reviewStatuses: List<ReviewPlatformStatus> = PreviewSeedData.reviewPlatformStatuses,
    val allFeedback: List<BetaReadFeedback> = PreviewSeedData.betaFeedbackSamples,
    val instagramSnapshots: List<InstagramMetricSnapshot> = PreviewSeedData.instagramSnapshots,
    val recentInstagramPosts: List<InstagramPostCandidate> = PreviewSeedData.recentInstagramPosts
) {
    val activePlatforms: List<Platform>
        get() = platforms.filter { it.isActive }.sortedBy { it.sortOrder }

    val primaryBook: Book?
        get() = books.firstOrNull { it.workflowStatus == WorkflowStatus.READING && it.isPrimaryRead }

    val primaryCandidatesFromLibrary: List<Book>
        get() = books.filter {
            !(it.workflowStatus == WorkflowStatus.READING && it.isPrimaryRead) &&
                it.workflowStatus in setOf(
                    WorkflowStatus.RECEIVED_TBR,
                    WorkflowStatus.READING,
                    WorkflowStatus.EXPECTED
                )
        }

    val secondaryReadingBooks: List<Book>
        get() {
            val primaryId = primaryBook?.id
            return books.filter { it.workflowStatus == WorkflowStatus.READING && it.id != primaryId }
        }

    val reviewQueueBooks: List<Book>
        get() = books
            .filter { it.workflowStatus == WorkflowStatus.REVIEW_QUEUE || it.workflowStatus == WorkflowStatus.REVIEW_SCHEDULED }
            .sortedWith(compareBy<Book> { it.reviewDeadline == null }.thenBy { it.reviewDeadline })

    val betaFeedbackBooks: List<Book>
        get() = books.filter { it.workflowStatus == WorkflowStatus.BETA_FEEDBACK }

    val instagram30dGrowth: Int
        get() {
            if (instagramSnapshots.size < 2) return 187
            val latest = instagramSnapshots.last().followersCount
            val previous = instagramSnapshots[instagramSnapshots.size - 2].followersCount
            return latest - previous
        }
}

@HiltViewModel
class BookDeskViewModel @Inject constructor(
    private val repository: BookDeskRepository
) : ViewModel() {

    private val _searchResults = MutableStateFlow<List<Book>>(emptyList())
    val searchResults: StateFlow<List<Book>> = _searchResults.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _useDynamicColor = MutableStateFlow(false)
    val useDynamicColor: StateFlow<Boolean> = _useDynamicColor.asStateFlow()

    val appState: StateFlow<BookDeskAppState> = combine(
        repository.observeBooks(),
        repository.observePlatforms(),
        repository.observeReviewStatuses(),
        repository.observeAllFeedback(),
        repository.observeInstagramSnapshots()
    ) { books, platforms, statuses, feedback, snapshots ->
        BookDeskAppState(
            books = books,
            platforms = platforms,
            reviewStatuses = statuses,
            allFeedback = feedback,
            instagramSnapshots = snapshots
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookDeskAppState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setDynamicColor(enabled: Boolean) {
        _useDynamicColor.value = enabled
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            repository.upsertBook(book)
            _snackbarMessage.value = "\"${book.title}\" opgeslagen"
        }
    }

    fun updateReadingProgress(book: Book, newPage: Int) {
        viewModelScope.launch {
            repository.updateReadingProgress(book, newPage)
        }
    }

    fun saveQuickNote(book: Book, notes: String) {
        viewModelScope.launch {
            repository.upsertBook(book.copy(notes = notes))
            _snackbarMessage.value = "Leesnotitie bewaard"
        }
    }

    fun moveToReviewOrFeedbackQueue(book: Book) {
        viewModelScope.launch {
            val next = if (book.isBetaRead) WorkflowStatus.BETA_FEEDBACK else WorkflowStatus.REVIEW_QUEUE
            repository.moveBookToStatus(book.copy(currentPage = book.pageCount), next)
            _snackbarMessage.value = "Verplaatst naar ${next.labelNl}"
        }
    }

    fun promoteToPrimary(book: Book) {
        viewModelScope.launch {
            repository.promoteToPrimaryRead(book.id)
            _snackbarMessage.value = "\"${book.title}\" is nu je primaire focusboek"
        }
    }

    fun changeBookStatus(book: Book, status: WorkflowStatus) {
        viewModelScope.launch {
            repository.moveBookToStatus(book, status)
            _snackbarMessage.value = "Status gewijzigd naar ${status.labelNl}"
        }
    }

    fun togglePlatform(book: Book, platform: Platform, existing: ReviewPlatformStatus?) {
        viewModelScope.launch {
            repository.togglePlatformPublication(book, platform.id, existing)
        }
    }

    fun linkInstagramPost(book: Book, post: InstagramPostCandidate) {
        val igPlatform = appState.value.platforms.firstOrNull {
            it.name.equals("Instagram", ignoreCase = true)
        } ?: return
        val existing = appState.value.reviewStatuses.firstOrNull {
            it.bookId == book.id && it.platformId == igPlatform.id
        }
        viewModelScope.launch {
            repository.linkInstagramPostToReview(book.id, igPlatform.id, post, existing)
            _snackbarMessage.value = "Instagram-post gekoppeld (${post.savesCount} saves)"
        }
    }

    fun addBetaFeedback(bookId: String, category: FeedbackCategory, location: String, comment: String) {
        viewModelScope.launch {
            repository.addBetaFeedback(bookId, category, location, comment)
            _snackbarMessage.value = "Correctienotitie toegevoegd"
        }
    }

    fun toggleFeedbackResolved(item: BetaReadFeedback) {
        viewModelScope.launch {
            repository.toggleBetaFeedbackResolved(item)
        }
    }

    fun searchOpenBookDatabase(query: String) {
        viewModelScope.launch {
            _searchResults.value = repository.searchOpenBookDatabase(query)
        }
    }

    fun onIsbnScanned(isbn: String) {
        viewModelScope.launch {
            val matches = repository.searchOpenBookDatabase("isbn:$isbn")
            val found = matches.firstOrNull() ?: Book(
                isbn = isbn,
                title = "Gescand boek ($isbn)",
                authors = listOf("Auteur ophalen..."),
                pageCount = 300,
                workflowStatus = WorkflowStatus.RECEIVED_TBR
            )
            repository.upsertBook(found)
            _snackbarMessage.value = "ISBN $isbn toegevoegd: ${found.title}"
        }
    }

    fun savePlatform(existing: Platform?, name: String, category: PlatformCategory, baseUrl: String?) {
        viewModelScope.launch {
            repository.upsertPlatform(existing, name, category, baseUrl)
            _snackbarMessage.value = "Platform \"$name\" opgeslagen"
        }
    }

    fun archiveOrDeletePlatform(platform: Platform) {
        viewModelScope.launch {
            val deleted = repository.archiveOrDeletePlatform(platform)
            _snackbarMessage.value = if (deleted) {
                "Platform \"${platform.name}\" verwijderd"
            } else {
                "\"${platform.name}\" gearchiveerd (historische statistieken behouden)"
            }
        }
    }

    fun restorePlatform(platform: Platform) {
        viewModelScope.launch {
            repository.setPlatformActive(platform, true)
            _snackbarMessage.value = "\"${platform.name}\" opnieuw geactiveerd"
        }
    }

    fun syncMicrosoftTodo() {
        viewModelScope.launch {
            _snackbarMessage.value = repository.triggerMicrosoftTodoTwoWaySync()
        }
    }

    fun refreshInstagram() {
        viewModelScope.launch {
            _snackbarMessage.value = repository.refreshInstagramSnapshot()
        }
    }

    fun clearSampleAndAllBooks() {
        viewModelScope.launch {
            repository.clearAllBooksAndSampleData()
            _snackbarMessage.value = "Voorbeelddata gewist — je boekenplank is nu leeg!"
        }
    }

    fun restoreSampleData() {
        viewModelScope.launch {
            repository.restoreSampleData()
            _snackbarMessage.value = "Voorbeelddata opnieuw geladen"
        }
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportFullBackupJson()
            onReady(json)
        }
    }

    fun exportBooksCsv(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.exportBooksCsv()
            onReady(csv)
        }
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            runCatching {
                repository.importFullBackupJson(json)
            }.onSuccess { count ->
                _snackbarMessage.value = "Back-up hersteld ($count boeken geïmporteerd)"
            }.onFailure {
                _snackbarMessage.value = "Ongeldig BookDesk JSON-back-upbestand"
            }
        }
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }
}
