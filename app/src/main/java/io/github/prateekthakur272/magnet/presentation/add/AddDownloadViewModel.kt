package io.github.prateekthakur272.magnet.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.app.navigation.MagnetRoute
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.VideoFormatOption
import io.github.prateekthakur272.magnet.domain.usecase.EnqueueDownloadUseCase
import io.github.prateekthakur272.magnet.engine.share.ShareLinkParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddDownloadUiState(
    val url: String = "",
    val title: String = "",
    val kind: DownloadKind = DownloadKind.HTTP,
    val videoFormat: VideoFormatOption = VideoFormatOption.BEST,
)

@HiltViewModel
class AddDownloadViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val enqueueDownloadUseCase: EnqueueDownloadUseCase,
) : ViewModel() {

    private val initialUrl = runCatching {
        savedStateHandle.toRoute<MagnetRoute.AddDownload>().prefillUrl
    }.getOrNull().orEmpty()

    private val _uiState = MutableStateFlow(
        AddDownloadUiState(
            url = initialUrl,
            kind = if (initialUrl.isNotBlank()) ShareLinkParser.inferKind(initialUrl) else DownloadKind.HTTP,
        ),
    )
    val uiState: StateFlow<AddDownloadUiState> = _uiState.asStateFlow()

    fun onUrlChange(value: String) {
        val inferredKind = if (value.isNotBlank()) {
            ShareLinkParser.inferKind(value)
        } else {
            _uiState.value.kind
        }
        _uiState.update { it.copy(url = value, kind = inferredKind) }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onKindChange(kind: DownloadKind) {
        _uiState.update { it.copy(kind = kind) }
    }

    fun onVideoFormatChange(format: VideoFormatOption) {
        _uiState.update { it.copy(videoFormat = format) }
    }

    fun enqueue(onSuccess: (String) -> Unit) {
        val state = _uiState.value
        if (state.url.isBlank()) return
        viewModelScope.launch {
            val id = enqueueDownloadUseCase(
                url = state.url,
                title = state.title,
                kind = state.kind,
                videoFormat = if (state.kind == DownloadKind.VIDEO) state.videoFormat else null,
            )
            onSuccess(id)
        }
    }
}
