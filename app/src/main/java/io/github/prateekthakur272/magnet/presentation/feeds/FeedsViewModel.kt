package io.github.prateekthakur272.magnet.presentation.feeds

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.prateekthakur272.magnet.domain.model.FeedItem
import io.github.prateekthakur272.magnet.domain.model.FeedSource
import io.github.prateekthakur272.magnet.domain.repository.FeedRepository
import io.github.prateekthakur272.magnet.domain.usecase.EnqueueDownloadUseCase
import io.github.prateekthakur272.magnet.engine.feeds.FeedFetcher
import io.github.prateekthakur272.magnet.engine.share.ShareLinkParser
import io.github.prateekthakur272.magnet.service.FeedSyncScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedsUiState(
    val feeds: List<FeedSource> = emptyList(),
    val items: List<FeedItem> = emptyList(),
    val isRefreshing: Boolean = false,
    val message: String? = null,
    val showAddDialog: Boolean = false,
)

@HiltViewModel
class FeedsViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val feedFetcher: FeedFetcher,
    private val feedSyncScheduler: FeedSyncScheduler,
    private val enqueueDownloadUseCase: EnqueueDownloadUseCase,
) : ViewModel() {

    private val items = MutableStateFlow<List<FeedItem>>(emptyList())
    private val isRefreshing = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)
    private val showAddDialog = MutableStateFlow(false)

    init {
        // React directly to Room emissions so schedule updates never read stale UI state.
        viewModelScope.launch {
            feedRepository.observeFeeds()
                .map { list -> list.any { it.enabled } }
                .distinctUntilChanged()
                .collect { hasEnabled ->
                    if (hasEnabled) {
                        feedSyncScheduler.schedulePeriodicSync()
                    } else {
                        feedSyncScheduler.cancelPeriodicSync()
                    }
                }
        }
    }

    val uiState: StateFlow<FeedsUiState> = combine(
        feedRepository.observeFeeds(),
        items,
        isRefreshing,
        message,
        showAddDialog,
    ) { feeds, feedItems, refreshing, msg, dialogOpen ->
        FeedsUiState(
            feeds = feeds,
            items = feedItems,
            isRefreshing = refreshing,
            message = msg,
            showAddDialog = dialogOpen,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedsUiState(),
    )

    fun setAddDialogVisible(visible: Boolean) {
        showAddDialog.value = visible
    }

    fun addFeed(url: String, title: String) {
        viewModelScope.launch {
            feedRepository.addFeed(url, title)
            showAddDialog.value = false
            message.value = "Feed added · auto-sync every 6h"
        }
    }

    fun toggleFeedEnabled(feed: FeedSource) {
        viewModelScope.launch {
            feedRepository.setEnabled(feed.id, !feed.enabled)
        }
    }

    fun removeFeed(feed: FeedSource) {
        viewModelScope.launch {
            feedRepository.removeFeed(feed.id)
        }
    }

    fun refreshAll() {
        val enabledFeeds = uiState.value.feeds.filter { it.enabled }
        if (enabledFeeds.isEmpty()) {
            message.value = "Add an enabled feed first"
            return
        }
        viewModelScope.launch {
            isRefreshing.value = true
            val collected = mutableListOf<FeedItem>()
            var errors = 0
            enabledFeeds.forEach { feed ->
                feedFetcher.fetch(feed)
                    .onSuccess { fetched ->
                        collected.addAll(fetched)
                        feedRepository.markChecked(feed.id)
                    }
                    .onFailure {
                        errors++
                    }
            }
            items.value = collected
            isRefreshing.value = false
            message.value = if (errors > 0) {
                "Loaded ${collected.size} items ($errors feed(s) failed)"
            } else {
                "Loaded ${collected.size} items"
            }
        }
    }

    fun downloadItem(item: FeedItem) {
        viewModelScope.launch {
            val kind = ShareLinkParser.inferKind(item.link)
            enqueueDownloadUseCase(
                url = item.link,
                title = item.title,
                kind = kind,
            )
            message.update { "Queued ${item.title}" }
        }
    }

    fun clearMessage() {
        message.value = null
    }
}
