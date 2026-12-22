package io.github.prateekthakur272.magnet.presentation.browser

import android.net.Uri
import android.webkit.WebResourceResponse
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.domain.model.Bookmark
import io.github.prateekthakur272.magnet.domain.model.DetectedMedia
import io.github.prateekthakur272.magnet.domain.model.DetectedMediaKind
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import io.github.prateekthakur272.magnet.domain.model.HistoryEntry
import io.github.prateekthakur272.magnet.domain.repository.BrowserRepository
import io.github.prateekthakur272.magnet.domain.usecase.EnqueueDownloadUseCase
import io.github.prateekthakur272.magnet.engine.browser.AdBlocker
import io.github.prateekthakur272.magnet.engine.browser.MediaSniffer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BrowserUiState(
    val addressInput: String = "https://duckduckgo.com",
    val currentUrl: String = "https://duckduckgo.com",
    val currentTitle: String = "",
    val progress: Int = 0,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val adBlockEnabled: Boolean = true,
    val blockedCount: Int = 0,
    val detectedMedia: List<DetectedMedia> = emptyList(),
    val showMediaSheet: Boolean = false,
    val showBookmarksSheet: Boolean = false,
    val showHistorySheet: Boolean = false,
    val lastQueuedMessage: String? = null,
)

@HiltViewModel
class BrowserViewModel @Inject constructor(
    private val adBlocker: AdBlocker,
    private val mediaSniffer: MediaSniffer,
    private val browserRepository: BrowserRepository,
    private val enqueueDownloadUseCase: EnqueueDownloadUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    val bookmarks: StateFlow<List<Bookmark>> = browserRepository.observeBookmarks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val history: StateFlow<List<HistoryEntry>> = browserRepository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun onAddressInputChange(value: String) {
        _uiState.update { it.copy(addressInput = value) }
    }

    fun normalizeAndGetUrl(input: String): String {
        val trimmed = input.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.contains('.') && !trimmed.contains(' ') -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${Uri.encode(trimmed)}"
        }
    }

    fun onPageStarted(url: String) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                addressInput = url,
                isLoading = true,
                blockedCount = 0,
                detectedMedia = emptyList(),
            )
        }
    }

    fun onPageFinished(url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                currentTitle = title,
                addressInput = url,
                isLoading = false,
                progress = 100,
                canGoBack = canGoBack,
                canGoForward = canGoForward,
            )
        }
        viewModelScope.launch {
            browserRepository.recordHistory(url, title)
        }
    }

    fun onProgressChanged(progress: Int) {
        _uiState.update { it.copy(progress = progress, isLoading = progress < 100) }
    }

    fun onNavigationStateChanged(canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update { it.copy(canGoBack = canGoBack, canGoForward = canGoForward) }
    }

    fun toggleAdBlock() {
        _uiState.update { it.copy(adBlockEnabled = !it.adBlockEnabled) }
    }

    fun interceptRequest(uri: Uri?): WebResourceResponse? {
        if (uri == null) return null
        if (_uiState.value.adBlockEnabled && adBlocker.shouldBlock(uri)) {
            _uiState.update { it.copy(blockedCount = it.blockedCount + 1) }
            return adBlocker.emptyResponse()
        }
        mediaSniffer.inspect(uri.toString())?.let { media ->
            addDetectedMedia(media)
        }
        return null
    }

    fun onDownloadRequested(url: String, mimeType: String?) {
        val media = mediaSniffer.inspect(url, mimeType) ?: DetectedMedia(
            url = url,
            fileName = url.substringAfterLast('/').substringBefore('?').ifBlank { "download" },
            kind = DetectedMediaKind.FILE,
            mimeType = mimeType,
        )
        enqueueMedia(media)
    }

    fun enqueueMedia(media: DetectedMedia) {
        val kind = when (media.kind) {
            DetectedMediaKind.STREAM -> DownloadKind.STREAM
            DetectedMediaKind.VIDEO -> DownloadKind.VIDEO
            DetectedMediaKind.AUDIO, DetectedMediaKind.FILE -> DownloadKind.HTTP
        }
        viewModelScope.launch {
            enqueueDownloadUseCase(url = media.url, title = media.fileName, kind = kind)
            _uiState.update {
                it.copy(
                    showMediaSheet = false,
                    lastQueuedMessage = "Queued ${media.fileName}",
                )
            }
        }
    }

    fun toggleBookmark() {
        val state = _uiState.value
        val existing = bookmarks.value.find { it.url == state.currentUrl }
        viewModelScope.launch {
            if (existing != null) {
                browserRepository.removeBookmark(existing.id)
            } else {
                browserRepository.addBookmark(state.currentUrl, state.currentTitle)
            }
        }
    }

    fun setMediaSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showMediaSheet = visible) }
    }

    fun setBookmarksSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showBookmarksSheet = visible) }
    }

    fun setHistorySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistorySheet = visible) }
    }

    fun removeBookmark(id: Long) {
        viewModelScope.launch { browserRepository.removeBookmark(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { browserRepository.clearHistory() }
    }

    fun clearMessage() {
        _uiState.update { it.copy(lastQueuedMessage = null) }
    }

    private fun addDetectedMedia(media: DetectedMedia) {
        _uiState.update { state ->
            if (state.detectedMedia.any { it.url == media.url }) {
                state
            } else {
                state.copy(detectedMedia = listOf(media) + state.detectedMedia)
            }
        }
    }
}
