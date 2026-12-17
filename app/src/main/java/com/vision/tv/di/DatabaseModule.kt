package com.vision.tv.di

import android.content.Context
import androidx.room.Room
import com.vision.tv.data.AppDatabase
import com.vision.tv.data.dao.ChannelDao
import com.vision.tv.data.dao.ContinueWatchingDao
import com.vision.tv.data.dao.FavoriteDao
import com.vision.tv.data.dao.PlaylistDao
import com.vision.tv.data.dao.WatchHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "vision-tv.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideChannelDao(db: AppDatabase): ChannelDao = db.channelDao()

    @Provides
    fun providePlaylistDao(db: AppDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideWatchHistoryDao(db: AppDatabase): WatchHistoryDao = db.watchHistoryDao()

    @Provides
    fun provideContinueWatchingDao(db: AppDatabase): ContinueWatchingDao =
        db.continueWatchingDao()
}
