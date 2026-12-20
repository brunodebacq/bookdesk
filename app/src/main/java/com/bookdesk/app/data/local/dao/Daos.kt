package com.bookdesk.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bookdesk.app.data.local.entity.BetaReadFeedbackEntity
import com.bookdesk.app.data.local.entity.BookEntity
import com.bookdesk.app.data.local.entity.InstagramMetricSnapshotEntity
import com.bookdesk.app.data.local.entity.PlatformEntity
import com.bookdesk.app.data.local.entity.ReviewPlatformStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY lastModifiedAt DESC")
    fun observeAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    fun observeBookById(bookId: String): Flow<BookEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBooksIfEmpty(books: List<BookEntity>)

    @Query("UPDATE books SET isPrimaryRead = 0 WHERE isPrimaryRead = 1")
    suspend fun clearPrimaryReadFlag()

    @Query("UPDATE books SET isPrimaryRead = 1, workflowStatus = 'READING' WHERE id = :bookId")
    suspend fun markAsPrimaryRead(bookId: String)

    @Transaction
    suspend fun promoteToPrimaryRead(bookId: String) {
        clearPrimaryReadFlag()
        markAsPrimaryRead(bookId)
    }

    @Query("SELECT COUNT(*) FROM books")
    suspend fun countBooks(): Int

    @Query("DELETE FROM books")
    suspend fun deleteAllBooks()
}

@Dao
interface PlatformDao {
    @Query("SELECT * FROM platforms ORDER BY sortOrder ASC, name ASC")
    fun observeAllPlatforms(): Flow<List<PlatformEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlatform(platform: PlatformEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlatforms(platforms: List<PlatformEntity>)

    @Query("DELETE FROM platforms WHERE id = :platformId")
    suspend fun deletePlatformById(platformId: String)

    @Query("SELECT COUNT(*) FROM review_platform_statuses WHERE platformId = :platformId AND isPosted = 1")
    suspend fun countPostedReviewsForPlatform(platformId: String): Int

    @Query("SELECT * FROM review_platform_statuses")
    fun observeAllReviewStatuses(): Flow<List<ReviewPlatformStatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewStatuses(statuses: List<ReviewPlatformStatusEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReviewStatus(status: ReviewPlatformStatusEntity)

    @Query("DELETE FROM review_platform_statuses")
    suspend fun deleteAllReviewStatuses()

    @Query("SELECT COUNT(*) FROM platforms")
    suspend fun countPlatforms(): Int
}

@Dao
interface BetaFeedbackDao {
    @Query("SELECT * FROM beta_read_feedback WHERE bookId = :bookId ORDER BY createdAt DESC")
    fun observeFeedbackForBook(bookId: String): Flow<List<BetaReadFeedbackEntity>>

    @Query("SELECT * FROM beta_read_feedback ORDER BY createdAt DESC")
    fun observeAllFeedback(): Flow<List<BetaReadFeedbackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFeedback(feedback: BetaReadFeedbackEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(feedbackList: List<BetaReadFeedbackEntity>)

    @Query("DELETE FROM beta_read_feedback WHERE id = :feedbackId")
    suspend fun deleteFeedback(feedbackId: String)

    @Query("DELETE FROM beta_read_feedback")
    suspend fun deleteAllFeedback()
}

@Dao
interface InstagramDao {
    @Query("SELECT * FROM instagram_metric_snapshots ORDER BY snapshotDate ASC")
    fun observeSnapshots(): Flow<List<InstagramMetricSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshots(snapshots: List<InstagramMetricSnapshotEntity>)
}
