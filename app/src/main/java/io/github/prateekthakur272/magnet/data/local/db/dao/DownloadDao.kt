package io.github.prateekthakur272.magnet.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadEntity
import io.github.prateekthakur272.magnet.data.local.db.entity.DownloadSegmentEntity
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.model.PauseReason
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {

    @Query("SELECT * FROM downloads ORDER BY added_at DESC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DownloadEntity?>

    @Query("SELECT * FROM downloads WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE status IN (:statuses) ORDER BY added_at ASC")
    suspend fun getByStatuses(statuses: List<DownloadStatus>): List<DownloadEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadEntity)

    @Query(
        """
        UPDATE downloads
        SET status = :status,
            pause_reason = :pauseReason,
            speed_bytes_per_sec = 0
        WHERE id = :id
          AND status IN ('QUEUED', 'RESOLVING', 'DOWNLOADING')
        """,
    )
    suspend fun pauseIfActive(
        id: String,
        status: DownloadStatus = DownloadStatus.PAUSED,
        pauseReason: PauseReason,
    )

    @Query(
        """
        UPDATE downloads
        SET status = 'QUEUED',
            pause_reason = NULL,
            error_message = NULL
        WHERE id = :id
          AND status IN ('PAUSED', 'ERROR')
        """,
    )
    suspend fun resumeIfPausedOrError(id: String)

    @Query(
        """
        UPDATE downloads
        SET status = 'PAUSED',
            pause_reason = :pauseReason,
            speed_bytes_per_sec = 0
        WHERE status IN ('QUEUED', 'RESOLVING', 'DOWNLOADING')
        """,
    )
    suspend fun pauseAllActive(pauseReason: PauseReason)

    @Query(
        """
        UPDATE downloads
        SET status = 'QUEUED',
            pause_reason = NULL
        WHERE status = 'PAUSED'
        """,
    )
    suspend fun resumeAllPaused()

    @Query(
        """
        UPDATE downloads
        SET status = 'QUEUED',
            pause_reason = NULL
        WHERE status = 'PAUSED'
          AND pause_reason = :pauseReason
        """,
    )
    suspend fun resumeByPauseReason(pauseReason: PauseReason)

    @Query(
        """
        UPDATE downloads
        SET bytes_downloaded = :bytesDownloaded,
            total_bytes = COALESCE(:totalBytes, total_bytes),
            speed_bytes_per_sec = :speedBytesPerSec
        WHERE id = :id
        """,
    )
    suspend fun updateProgress(
        id: String,
        bytesDownloaded: Long,
        totalBytes: Long?,
        speedBytesPerSec: Long,
    )

    @Query(
        """
        UPDATE downloads
        SET status = :status,
            error_message = :errorMessage,
            speed_bytes_per_sec = 0,
            completed_at = :completedAtEpochMs
        WHERE id = :id
        """,
    )
    suspend fun updateStatus(
        id: String,
        status: DownloadStatus,
        errorMessage: String? = null,
        completedAtEpochMs: Long? = null,
    )

    @Query(
        """
        UPDATE downloads
        SET file_name = :fileName,
            mime_type = :mimeType,
            total_bytes = :totalBytes,
            supports_range = :supportsRange,
            save_uri = :saveUri
        WHERE id = :id
        """,
    )
    suspend fun updateMetadata(
        id: String,
        fileName: String,
        mimeType: String?,
        totalBytes: Long?,
        supportsRange: Boolean,
        saveUri: String,
    )

    @Query("UPDATE downloads SET retry_count = :retryCount WHERE id = :id")
    suspend fun updateRetryCount(id: String, retryCount: Int)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteById(id: String)

    // Segments for multi-part HTTP resume
    @Query("SELECT * FROM download_segments WHERE download_id = :downloadId ORDER BY segment_index ASC")
    suspend fun getSegments(downloadId: String): List<DownloadSegmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSegments(segments: List<DownloadSegmentEntity>)

    @Query(
        """
        UPDATE download_segments
        SET downloaded_bytes = :downloadedBytes,
            completed = :completed
        WHERE download_id = :downloadId AND segment_index = :segmentIndex
        """,
    )
    suspend fun updateSegmentProgress(
        downloadId: String,
        segmentIndex: Int,
        downloadedBytes: Long,
        completed: Boolean,
    )

    @Query("DELETE FROM download_segments WHERE download_id = :downloadId")
    suspend fun deleteSegments(downloadId: String)
}
