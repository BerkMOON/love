package com.berkmoon.love.di

import android.content.Context
import androidx.room.Room
import com.berkmoon.love.data.local.db.AnniversaryDao
import com.berkmoon.love.data.local.db.LoveDatabase
import com.berkmoon.love.data.local.image.BackgroundImageStore
import com.berkmoon.love.data.local.image.BackgroundImageStoreImpl
import com.berkmoon.love.data.repo.AnniversaryRepository
import com.berkmoon.love.data.repo.AnniversaryRepositoryImpl
import com.berkmoon.love.data.repo.SettingsRepository
import com.berkmoon.love.data.repo.SettingsRepositoryImpl
import com.berkmoon.love.widget.WidgetUpdater
import com.berkmoon.love.widget.WidgetUpdaterImpl
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): LoveDatabase =
        Room.databaseBuilder(context, LoveDatabase::class.java, LoveDatabase.NAME)
            .addCallback(LoveDatabase.seedCallback())
            .build()

    @Provides
    fun provideAnniversaryDao(db: LoveDatabase): AnniversaryDao = db.anniversaryDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAnniversaryRepository(impl: AnniversaryRepositoryImpl): AnniversaryRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindBackgroundImageStore(impl: BackgroundImageStoreImpl): BackgroundImageStore

    @Binds
    @Singleton
    abstract fun bindWidgetUpdater(impl: WidgetUpdaterImpl): WidgetUpdater
}
