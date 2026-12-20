package com.bookdesk.app.di

import android.content.Context
import androidx.room.Room
import com.bookdesk.app.data.local.BookDeskDatabase
import com.bookdesk.app.data.local.dao.BetaFeedbackDao
import com.bookdesk.app.data.local.dao.BookDao
import com.bookdesk.app.data.local.dao.InstagramDao
import com.bookdesk.app.data.local.dao.PlatformDao
import com.bookdesk.app.data.remote.GoogleBooksApi
import com.bookdesk.app.data.remote.InstagramGraphApi
import com.bookdesk.app.data.remote.MicrosoftGraphTodoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BookDeskDatabase =
        Room.databaseBuilder(
            context,
            BookDeskDatabase::class.java,
            "bookdesk_offline.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideBookDao(db: BookDeskDatabase): BookDao = db.bookDao()

    @Provides
    fun providePlatformDao(db: BookDeskDatabase): PlatformDao = db.platformDao()

    @Provides
    fun provideBetaFeedbackDao(db: BookDeskDatabase): BetaFeedbackDao = db.betaFeedbackDao()

    @Provides
    fun provideInstagramDao(db: BookDeskDatabase): InstagramDao = db.instagramDao()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
            .build()

    @Provides
    @Singleton
    fun provideGoogleBooksApi(client: OkHttpClient): GoogleBooksApi =
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GoogleBooksApi::class.java)

    @Provides
    @Singleton
    fun provideMicrosoftGraphTodoApi(client: OkHttpClient): MicrosoftGraphTodoApi =
        Retrofit.Builder()
            .baseUrl("https://graph.microsoft.com/v1.0/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(MicrosoftGraphTodoApi::class.java)

    @Provides
    @Singleton
    fun provideInstagramGraphApi(client: OkHttpClient): InstagramGraphApi =
        Retrofit.Builder()
            .baseUrl("https://graph.facebook.com/v21.0/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(InstagramGraphApi::class.java)
}
