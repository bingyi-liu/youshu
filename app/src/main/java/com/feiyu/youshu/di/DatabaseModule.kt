package com.feiyu.youshu.di

import android.content.Context
import androidx.room.Room
import com.feiyu.youshu.data.db.AppDatabase
import com.feiyu.youshu.data.db.EntryDao
import com.feiyu.youshu.data.db.OccasionDao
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
        Room.databaseBuilder(context, AppDatabase::class.java, "youshu.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

    @Provides
    fun provideEntryDao(db: AppDatabase): EntryDao = db.entryDao()

    @Provides
    fun provideOccasionDao(db: AppDatabase): OccasionDao = db.occasionDao()
}
