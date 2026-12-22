package io.github.prateekthakur272.magnet.engine.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageGuard @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private companion object {
        const val MIN_RESERVE_BYTES = 200L * 1024L * 1024L // 200 MB safety floor
    }

    fun availableBytes(): Long {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        return runCatching {
            val stat = StatFs(dir.absolutePath)
            stat.availableBytes
        }.getOrDefault(Long.MAX_VALUE)
    }

    fun hasEnoughSpace(requiredBytes: Long?): Boolean {
        val free = availableBytes()
        if (requiredBytes == null || requiredBytes <= 0L) {
            return free > MIN_RESERVE_BYTES
        }
        return free > requiredBytes + MIN_RESERVE_BYTES
    }
}
