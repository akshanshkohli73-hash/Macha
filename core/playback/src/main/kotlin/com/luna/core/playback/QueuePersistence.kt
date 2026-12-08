@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.playback

import androidx.media3.common.Player
import com.luna.core.data.local.dao.QueueDao
import com.luna.core.data.local.dao.SongDao
import com.luna.core.data.local.entity.QueueEntity
import com.luna.core.data.local.toDomain
import com.luna.core.domain.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Saves and restores the playback queue so it survives process death.
 *
 * Only local songs are restored. Remote stream URLs are short-lived and must be re-resolved
 * through their [com.luna.core.domain.source.MusicSource]; restoring them would play dead links.
 */
@Singleton
class QueuePersistence @Inject constructor(
    private val queueDao: QueueDao,
    private val songDao: SongDao,
) {
    private val writeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Snapshot on the calling (player) thread, write asynchronously. */
    fun save(player: Player) {
        val count = player.mediaItemCount
        val entity = QueueEntity(
            songIds = (0 until count).map { player.getMediaItemAt(it).mediaId },
            index = player.currentMediaItemIndex.coerceAtLeast(0),
            repeatMode = when (player.repeatMode) {
                Player.REPEAT_MODE_ONE -> "ONE"
                Player.REPEAT_MODE_ALL -> "ALL"
                else -> "OFF"
            },
            shuffle = player.shuffleModeEnabled,
            positionMs = player.currentPosition.coerceAtLeast(0L),
        )
        writeScope.launch {
            queueDao.set(entity)
        }
    }

    /** Restores a saved queue into an empty player, paused. Returns true if anything was restored. */
    suspend fun restore(player: Player): Boolean {
        if (player.mediaItemCount > 0) return false
        val saved = queueDao.get() ?: return false
        if (saved.songIds.isEmpty()) return false

        val byId = songDao.getByIds(saved.songIds).associateBy { it.id }
        val restorable: List<Pair<String, Song>> = saved.songIds.mapNotNull { id ->
            byId[id]?.toDomain()?.takeIf { it.isLocal }?.let { id to it }
        }
        if (restorable.isEmpty()) return false

        // Map the saved index onto the filtered list: count restorable songs before it.
        val keptBefore = saved.songIds.take(saved.index.coerceIn(0, saved.songIds.size))
            .count { id -> restorable.any { it.first == id } }
        val startIndex = keptBefore.coerceIn(0, restorable.lastIndex)

        player.setMediaItems(restorable.map { MediaMapping.toMediaItem(it.second) }, startIndex, saved.positionMs)
        player.repeatMode = when (saved.repeatMode) {
            "ONE" -> Player.REPEAT_MODE_ONE
            "ALL" -> Player.REPEAT_MODE_ALL
            else -> Player.REPEAT_MODE_OFF
        }
        player.shuffleModeEnabled = saved.shuffle
        player.playWhenReady = false
        player.prepare()
        return true
    }
}
