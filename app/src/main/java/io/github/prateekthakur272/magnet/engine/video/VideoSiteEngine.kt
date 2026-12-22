package io.github.prateekthakur272.magnet.engine.video

import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity

interface VideoSiteEngine {
    suspend fun download(entity: DownloadEntity)
}
