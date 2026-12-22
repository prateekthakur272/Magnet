package io.github.prateekthakur272.magnet.domain.model

data class FeedSource(
    val id: Long,
    val url: String,
    val title: String,
    val enabled: Boolean = true,
    val lastCheckedEpochMs: Long? = null,
)

data class FeedItem(
    val title: String,
    val link: String,
    val feedTitle: String,
    val publishedAt: String? = null,
    val sizeBytes: Long? = null,
)
