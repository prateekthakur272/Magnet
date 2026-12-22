package io.github.prateekthakur272.magnet.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.domain.model.SearchResult
import io.github.prateekthakur272.magnet.domain.repository.SearchProvider
import io.github.prateekthakur272.magnet.domain.usecase.EnqueueDownloadUseCase
import io.github.prateekthakur272.magnet.engine.share.ShareLinkParser
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList(),
    val providerNames: List<String> = emptyList(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val providers: Set<@JvmSuppressWildcards SearchProvider>,
    private val enqueueDownloadUseCase: EnqueueDownloadUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(providerNames = providers.map { it.name }.sorted()),
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, hasSearched = true) }
            val failedSources = mutableListOf<String>()
            val aggregated = coroutineScope {
                providers.map { provider ->
                    async {
                        provider.search(query).getOrElse {
                            synchronized(failedSources) { failedSources.add(provider.name) }
                            emptyList()
                        }
                    }
                }.awaitAll().flatten()
            }
            _uiState.update {
                it.copy(
                    results = aggregated,
                    isSearching = false,
                    message = if (failedSources.isNotEmpty()) {
                        "Failed sources: ${failedSources.joinToString()}"
                    } else {
                        null
                    },
                )
            }
        }
    }

    fun downloadResult(result: SearchResult) {
        viewModelScope.launch {
            val kind = ShareLinkParser.inferKind(result.downloadUrl)
            enqueueDownloadUseCase(
                url = result.downloadUrl,
                title = result.title,
                kind = kind,
            )
            _uiState.update { it.copy(message = "Queued ${result.title}") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
