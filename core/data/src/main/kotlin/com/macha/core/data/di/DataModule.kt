package com.macha.core.data.di

import android.content.Context
import androidx.room.Room
import com.macha.core.data.local.MusicDatabase
import com.macha.core.data.local.dao.AlbumDao
import com.macha.core.data.local.dao.ArtistDao
import com.macha.core.data.local.dao.EqProfileDao
import com.macha.core.data.local.dao.LyricsDao
import com.macha.core.data.local.dao.PlayHistoryDao
import com.macha.core.data.local.dao.PlaylistDao
import com.macha.core.data.local.dao.QueueDao
import com.macha.core.data.local.dao.SongDao
import com.macha.core.data.repository.LibraryRepositoryImpl
import com.macha.core.data.scan.MediaStoreScanner
import com.macha.core.domain.repository.LibraryRepository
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
    fun provideDatabase(@ApplicationContext context: Context): MusicDatabase =
        Room.databaseBuilder(context, MusicDatabase::class.java, "macha.db")
            .build()

    @Provides fun provideSongDao(db: MusicDatabase): SongDao = db.songDao()
    @Provides fun provideAlbumDao(db: MusicDatabase): AlbumDao = db.albumDao()
    @Provides fun provideArtistDao(db: MusicDatabase): ArtistDao = db.artistDao()
    @Provides fun providePlaylistDao(db: MusicDatabase): PlaylistDao = db.playlistDao()
    @Provides fun providePlayHistoryDao(db: MusicDatabase): PlayHistoryDao = db.playHistoryDao()
    @Provides fun provideQueueDao(db: MusicDatabase): QueueDao = db.queueDao()
    @Provides fun provideLyricsDao(db: MusicDatabase): LyricsDao = db.lyricsDao()
    @Provides fun provideEqProfileDao(db: MusicDatabase): EqProfileDao = db.eqProfileDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingsModule {
    @Binds
    @Singleton
    abstract fun bindLibraryRepository(impl: LibraryRepositoryImpl): LibraryRepository
}
