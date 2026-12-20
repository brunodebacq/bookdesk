package com.bookdesk.app.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.bookdesk.app.data.remote.MicrosoftGraphTodoApi
import com.bookdesk.app.data.remote.MsTodoTaskUpsertRequest
import com.bookdesk.app.data.repository.BookDeskRepository
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.WorkflowStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.Instant

/**
 * Achtergrond-Worker voor:
 * 1. 2-wegs synchronisatie tussen de BookDesk Wishlist en een Microsoft To Do-lijst via Microsoft Graph API.
 * 2. Periodieke dagelijkse snapshot van Instagram Graph API volgersstatistieken.
 *
 * Hanteert Last-Write-Wins op basis van `lastModifiedDateTime` / `lastModifiedAt`.
 */
@HiltWorker
class ExternalSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: BookDeskRepository,
    private val msTodoApi: MicrosoftGraphTodoApi
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = runCatching {
        val msAccessToken = inputData.getString(KEY_MS_BEARER_TOKEN)
        val msListId = inputData.getString(KEY_MS_TODO_LIST_ID)

        if (!msAccessToken.isNullOrBlank() && !msListId.isNullOrBlank()) {
            syncWishlistBidirectional(
                bearerHeader = "Bearer $msAccessToken",
                listId = msListId
            )
        } else {
            repository.triggerMicrosoftTodoTwoWaySync()
        }

        repository.refreshInstagramSnapshot()
        Result.success()
    }.getOrElse {
        Result.retry()
    }

    private suspend fun syncWishlistBidirectional(bearerHeader: String, listId: String) {
        val remoteTasks = msTodoApi.getWishlistTasks(bearerHeader, listId).value
        val remoteById = remoteTasks.associateBy { it.id }
        val localBooks = repository.observeBooks().first()
        val localByTaskId = localBooks.filter { it.msTodoTaskId != null }.associateBy { it.msTodoTaskId!! }

        // 1. Lokale wijzigingen pushen naar Microsoft To Do (nieuw op Wishlist of afgevinkt omdat ontvangen)
        localBooks.forEach { book ->
            val taskTitle = "${book.title} - ${book.authorsDisplay}"
            val shouldBeCompleted = book.workflowStatus != WorkflowStatus.WISHLIST

            when {
                book.msTodoTaskId == null && book.workflowStatus == WorkflowStatus.WISHLIST -> {
                    val created = msTodoApi.createTask(
                        bearerToken = bearerHeader,
                        listId = listId,
                        request = MsTodoTaskUpsertRequest(title = taskTitle, status = "notStarted")
                    )
                    repository.upsertBook(book.copy(msTodoTaskId = created.id))
                }
                book.msTodoTaskId != null -> {
                    val remote = remoteById[book.msTodoTaskId]
                    val remoteInstant = remote?.lastModifiedDateTime?.let {
                        runCatching { Instant.parse(it) }.getOrNull()
                    } ?: Instant.EPOCH

                    if (book.lastModifiedAt.isAfter(remoteInstant)) {
                        msTodoApi.updateTask(
                            bearerToken = bearerHeader,
                            listId = listId,
                            taskId = book.msTodoTaskId,
                            request = MsTodoTaskUpsertRequest(
                                title = taskTitle,
                                status = if (shouldBeCompleted) "completed" else "notStarted"
                            )
                        )
                    }
                }
            }
        }

        // 2. Nieuwe taken uit Microsoft To Do importeren naar BookDesk Wishlist
        remoteTasks.forEach { task ->
            val existingLocal = localByTaskId[task.id]
            if (existingLocal == null && task.status != "completed") {
                val parts = task.title.split(" - ", limit = 2)
                val parsedTitle = parts.firstOrNull()?.trim().orEmpty().ifBlank { task.title }
                val parsedAuthor = parts.getOrNull(1)?.trim().orEmpty().ifBlank { "Te bepalen" }
                repository.upsertBook(
                    Book(
                        title = parsedTitle,
                        authors = listOf(parsedAuthor),
                        workflowStatus = WorkflowStatus.WISHLIST,
                        msTodoTaskId = task.id
                    )
                )
            }
        }
    }

    companion object {
        const val KEY_MS_BEARER_TOKEN = "ms_bearer_token"
        const val KEY_MS_TODO_LIST_ID = "ms_todo_list_id"
    }
}
