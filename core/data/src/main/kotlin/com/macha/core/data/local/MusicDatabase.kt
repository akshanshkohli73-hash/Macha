package com.macha.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.macha.core.data.local.dao.AlbumDao
import com.macha.core.data.local.dao.ArtistDao
import com.macha.core.data.local.dao.EqProfileDao
import com.macha.core.data.local.dao.LyricsDao
import com.macha.core.data.local.dao.PlayHistoryDao
import com.macha.core.data.local.dao.PlaylistDao
import com.macha.core.data.local.dao.QueueDao
import com.macha.core.data.local.dao.SongDao
import com.macha.core.data.local.entity.AlbumEntity
import com.macha.core.data.local.entity.ArtistEntity
import com.macha.core.data.local.entity.EqProfileEntity
import com.macha.core.data.local.entity.LyricsEntity
import com.macha.core.data.local.entity.PlayHistoryEntity
import com.macha.core.data.local.entity.PlaylistEntity
import com.macha.core.data.local.entity.PlaylistSongEntity
import com.macha.core.data.local.entity.QueueEntity
import com.macha.core.data.local.entity.SongEntity

@Database(
    entities = [
        SongEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        PlaylistEntity::class,
        PlaylistSongEntity::class,
        PlayHistoryEntity::class,
        QueueEntity::class,
        LyricsEntity::class,
        EqProfileEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playHistoryDao(): PlayHistoryDao
    abstract fun queueDao(): QueueDao
    abstract fun lyricsDao(): LyricsDao
    abstract fun eqProfileDao(): EqProfileDao
}
