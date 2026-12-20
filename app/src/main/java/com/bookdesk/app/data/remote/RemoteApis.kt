package com.bookdesk.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 1. Open Boekendatabase API (Google Books API v1) voor ISBN-scan & zoekopdrachten.
 */
interface GoogleBooksApi {
    @GET("volumes")
    suspend fun searchVolumes(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 15
    ): GoogleBooksResponse
}

data class GoogleBooksResponse(
    val totalItems: Int = 0,
    val items: List<GoogleVolumeItem>? = null
)

data class GoogleVolumeItem(
    val id: String,
    val volumeInfo: GoogleVolumeInfo
)

data class GoogleVolumeInfo(
    val title: String,
    val authors: List<String>? = null,
    val publisher: String? = null,
    val publishedDate: String? = null,
    val pageCount: Int? = null,
    val categories: List<String>? = null,
    val imageLinks: GoogleImageLinks? = null
)

data class GoogleImageLinks(
    val thumbnail: String? = null
)

/**
 * 2. Microsoft Graph API v1.0 voor 2-wegs Microsoft To Do Wishlist-synchronisatie.
 */
interface MicrosoftGraphTodoApi {
    @GET("me/todo/lists/{listId}/tasks")
    suspend fun getWishlistTasks(
        @Header("Authorization") bearerToken: String,
        @Path("listId") listId: String
    ): MsTodoTasksResponse

    @POST("me/todo/lists/{listId}/tasks")
    suspend fun createTask(
        @Header("Authorization") bearerToken: String,
        @Path("listId") listId: String,
        @Body request: MsTodoTaskUpsertRequest
    ): MsTodoTaskDto

    @PATCH("me/todo/lists/{listId}/tasks/{taskId}")
    suspend fun updateTask(
        @Header("Authorization") bearerToken: String,
        @Path("listId") listId: String,
        @Path("taskId") taskId: String,
        @Body request: MsTodoTaskUpsertRequest
    ): MsTodoTaskDto
}

data class MsTodoTasksResponse(
    val value: List<MsTodoTaskDto> = emptyList()
)

data class MsTodoTaskDto(
    val id: String,
    val title: String,
    val status: String, // "notStarted" | "completed"
    val lastModifiedDateTime: String
)

data class MsTodoTaskUpsertRequest(
    val title: String,
    val status: String // "notStarted" | "completed"
)

/**
 * 3. Instagram Graph API voor dagelijkse volgers-snapshots & recensie-post engagement.
 */
interface InstagramGraphApi {
    @GET("{igUserId}")
    suspend fun getAccountSnapshot(
        @Path("igUserId") igUserId: String,
        @Query("fields") fields: String = "followers_count,follows_count,media_count",
        @Query("access_token") accessToken: String
    ): IgAccountSnapshotDto

    @GET("{igMediaId}")
    suspend fun getMediaEngagement(
        @Path("igMediaId") igMediaId: String,
        @Query("fields") fields: String = "id,caption,like_count,comments_count,permalink,timestamp",
        @Query("access_token") accessToken: String
    ): IgMediaDto
}

data class IgAccountSnapshotDto(
    val id: String,
    val followers_count: Int,
    val follows_count: Int? = null,
    val media_count: Int
)

data class IgMediaDto(
    val id: String,
    val caption: String? = null,
    val like_count: Int = 0,
    val comments_count: Int = 0,
    val permalink: String? = null
)
