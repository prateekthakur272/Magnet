package io.github.prateekthakur272.magnet.presentation.transfers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.domain.model.DownloadStatus
import io.github.prateekthakur272.magnet.domain.usecase.ObserveDownloadsUseCase
import io.github.prateekthakur272.magnet.domain.usecase.PauseAllDownloadsUseCase
import io.github.prateekthakur272.magnet.domain.usecase.PauseDownloadUseCase
import io.github.prateekthakur272.magnet.domain.usecase.RemoveDownloadUseCase
import io.github.prateekthakur272.magnet.domain.usecase.ResumeAllDownloadsUseCase
import io.github.prateekthakur272.magnet.domain.usecase.ResumeDownloadUseCase
import io.github.prateekthakur272.magnet.engine.governance.TransferGovernance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransfersViewModel @Inject constructor(
    observeDownloadsUseCase: ObserveDownloadsUseCase,
    transferGovernance: TransferGovernance,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val removeDownloadUseCase: RemoveDownloadUseCase,
    private val pauseAllDownloadsUseCase: PauseAllDownloadsUseCase,
    private val resumeAllDownloadsUseCase: ResumeAllDownloadsUseCase,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(TransferFilter.ALL)

    val uiState: StateFlow<TransfersUiState> = combine(
        observeDownloadsUseCase(),
        selectedFilter,
        transferGovernance.state,
    ) { downloads, filter, governance ->
        val active = downloads.filter {
            it.status == DownloadStatus.QUEUED ||
                it.status == DownloadStatus.RESOLVING ||
                it.status == DownloadStatus.DOWNLOADING ||
                it.status == DownloadStatus.VERIFYING
        }
        val paused = downloads.count { it.status == DownloadStatus.PAUSED }
        TransfersUiState(
            downloads = downloads,
            selectedFilter = filter,
            blockingReason = governance.blockingReason,
            totalSpeedBytesPerSec = active.sumOf { it.speedBytesPerSec },
            activeCount = active.size,
            pausedCount = paused,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransfersUiState(isLoading = true),
    )

    fun onFilterSelected(filter: TransferFilter) {
        selectedFilter.value = filter
    }

    fun onPause(id: String) {
        viewModelScope.launch { pauseDownloadUseCase(id) }
    }

    fun onResume(id: String) {
        viewModelScope.launch { resumeDownloadUseCase(id) }
    }

    fun onRemove(id: String) {
        viewModelScope.launch { removeDownloadUseCase(id) }
    }

    fun onPauseAll() {
        viewModelScope.launch { pauseAllDownloadsUseCase() }
    }

    fun onResumeAll() {
        viewModelScope.launch { resumeAllDownloadsUseCase() }
    }
}
