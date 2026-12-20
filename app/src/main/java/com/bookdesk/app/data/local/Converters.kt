package com.bookdesk.app.data.local

import androidx.room.TypeConverter
import com.bookdesk.app.domain.model.BookFormat
import com.bookdesk.app.domain.model.BookSourceType
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.domain.model.WorkflowStatus
import java.time.Instant
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString("||")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("||")

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromInstant(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun toInstant(millis: Long?): Instant? = millis?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun fromBookFormat(format: BookFormat): String = format.name

    @TypeConverter
    fun toBookFormat(value: String): BookFormat = BookFormat.valueOf(value)

    @TypeConverter
    fun fromBookSourceType(type: BookSourceType): String = type.name

    @TypeConverter
    fun toBookSourceType(value: String): BookSourceType = BookSourceType.valueOf(value)

    @TypeConverter
    fun fromWorkflowStatus(status: WorkflowStatus): String = status.name

    @TypeConverter
    fun toWorkflowStatus(value: String): WorkflowStatus = WorkflowStatus.valueOf(value)

    @TypeConverter
    fun fromPlatformCategory(category: PlatformCategory): String = category.name

    @TypeConverter
    fun toPlatformCategory(value: String): PlatformCategory = PlatformCategory.valueOf(value)

    @TypeConverter
    fun fromFeedbackCategory(category: FeedbackCategory): String = category.name

    @TypeConverter
    fun toFeedbackCategory(value: String): FeedbackCategory = FeedbackCategory.valueOf(value)
}
