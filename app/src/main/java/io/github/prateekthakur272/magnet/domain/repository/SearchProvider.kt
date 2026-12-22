package io.github.prateekthakur272.magnet.domain.repository

import io.github.prateekthakur272.magnet.domain.model.SearchResult

/**
 * Pluggable search provider interface.
 * Concrete providers (e.g. Archive.org, Linux distros, public torrent indexes)
 * can be registered in Hilt using @IntoSet.
 */
interface SearchProvider {
    val id: String
    val name: String
    suspend fun search(query: String): Result<List<SearchResult>>
}
