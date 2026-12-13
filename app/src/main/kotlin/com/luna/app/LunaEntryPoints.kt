package com.luna.app

import com.luna.core.data.local.dao.AlbumDao
import com.luna.core.data.local.dao.ArtistDao
import com.luna.core.data.local.dao.QueueDao
import com.luna.core.data.local.dao.SongDao
import com.luna.core.domain.repository.LibraryRepository
import com.luna.core.data.scan.MediaStoreScanner
import com.luna.core.playback.PlaybackConnection
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt access to the application-wide singletons for code that cannot receive them by injection, such as
 * instrumentation tests that need the same [PlaybackConnection] the UI uses.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface LunaEntryPoint {
    fun playbackConnection(): PlaybackConnection
    fun libraryRepository(): LibraryRepository
    fun mediaStoreScanner(): MediaStoreScanner
    fun songDao(): SongDao
    fun albumDao(): AlbumDao
    fun artistDao(): ArtistDao
    fun queueDao(): QueueDao
}
