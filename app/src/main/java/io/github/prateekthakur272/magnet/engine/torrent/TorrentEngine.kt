package io.github.prateekthakur272.magnet.engine.torrent

import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity

interface TorrentEngine {
    suspend fun download(entity: DownloadEntity)
    fun remove(downloadId: String, deleteFiles: Boolean = false)
}
