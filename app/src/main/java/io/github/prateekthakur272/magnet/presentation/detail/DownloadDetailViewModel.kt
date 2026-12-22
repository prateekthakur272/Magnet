package io.github.prateekthakur272.magnet.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.app.navigation.MagnetRoute
import io.github.prateekthakur272.magnet.domain.model.DownloadItem
import io.github.prateekthakur272.magnet.domain.usecase.ObserveDownloadByIdUseCase
import io.github.prateekthakur272.magnet.domain.usecase.PauseDownloadUseCase
import io.github.prateekthakur272.magnet.domain.usecase.RemoveDownloadUseCase
import io.github.prateekthakur272.magnet.domain.usecase.ResumeDownloadUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeDownloadByIdUseCase: ObserveDownloadByIdUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val removeDownloadUseCase: RemoveDownloadUseCase,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<MagnetRoute.DownloadDetail>()

    val download: StateFlow<DownloadItem?> = observeDownloadByIdUseCase(route.downloadId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    fun onPause() {
        viewModelScope.launch { pauseDownloadUseCase(route.downloadId) }
    }

    fun onResume() {
        viewModelScope.launch { resumeDownloadUseCase(route.downloadId) }
    }

    fun onRemove(deleteFiles: Boolean = true, onRemoved: () -> Unit) {
        viewModelScope.launch {
            removeDownloadUseCase(route.downloadId, deleteFiles = deleteFiles)
            onRemoved()
        }
    }
}
