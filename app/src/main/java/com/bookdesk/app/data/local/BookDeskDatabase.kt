package com.bookdesk.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bookdesk.app.data.local.dao.BetaFeedbackDao
import com.bookdesk.app.data.local.dao.BookDao
import com.bookdesk.app.data.local.dao.InstagramDao
import com.bookdesk.app.data.local.dao.PlatformDao
import com.bookdesk.app.data.local.entity.BetaReadFeedbackEntity
import com.bookdesk.app.data.local.entity.BookEntity
import com.bookdesk.app.data.local.entity.InstagramMetricSnapshotEntity
import com.bookdesk.app.data.local.entity.PlatformEntity
import com.bookdesk.app.data.local.entity.ReviewPlatformStatusEntity

@Database(
    entities = [
        BookEntity::class,
        PlatformEntity::class,
        ReviewPlatformStatusEntity::class,
        BetaReadFeedbackEntity::class,
        InstagramMetricSnapshotEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BookDeskDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun platformDao(): PlatformDao
    abstract fun betaFeedbackDao(): BetaFeedbackDao
    abstract fun instagramDao(): InstagramDao
}
