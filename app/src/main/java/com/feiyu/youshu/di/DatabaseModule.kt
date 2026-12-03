package com.feiyu.youshu.di

import android.content.Context
import androidx.room.Room
import com.feiyu.youshu.data.db.AppDatabase
import com.feiyu.youshu.data.db.EntryDao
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
        Room.databaseBuilder(context, AppDatabase::class.java, "youshu.db").build()

    @Provides
    fun provideEntryDao(db: AppDatabase): EntryDao = db.entryDao()
}
