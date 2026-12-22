package io.github.prateekthakur272.magnet.engine.stream

import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity

interface StreamEngine {
    suspend fun download(entity: DownloadEntity)
}
