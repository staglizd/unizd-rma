package org.unizd.rma.putopis.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import org.unizd.rma.putopis.data.local.AppDatabase
import org.unizd.rma.putopis.data.local.PlaceDao

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "putopis.db").build()

    // DAO ne treba @Singleton: baza je jedna, DAO je samo "prozor" u nju
    @Provides
    fun providePlaceDao(db: AppDatabase): PlaceDao = db.placeDao()
}
