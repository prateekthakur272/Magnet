package io.github.prateekthakur272.magnet.domain.model

data class SearchResult(
    val id: String,
    val title: String,
    val sourceName: String,
    val downloadUrl: String,
    val sizeBytes: Long? = null,
    val seeders: Int? = null,
    val leechers: Int? = null,
)
