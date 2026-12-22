package io.github.prateekthakur272.magnet.engine.search

import android.net.Uri
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.SearchResult
import io.github.prateekthakur272.magnet.domain.repository.SearchProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Example built-in open-content search provider backed by the Internet Archive public API.
 */
@Singleton
class InternetArchiveSearchProvider @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SearchProvider {

    override val id: String = "internet_archive"
    override val name: String = "Internet Archive"

    override suspend fun search(query: String): Result<List<SearchResult>> = withContext(ioDispatcher) {
        runCatching {
            val encoded = Uri.encode(query.trim())
            val url = "https://archive.org/advancedsearch.php" +
                "?q=$encoded&fl[]=identifier,title,item_size&rows=20&output=json"
            val request = Request.Builder().url(url).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                val docs = JSONObject(body)
                    .optJSONObject("response")
                    ?.optJSONArray("docs")
                    ?: return@runCatching emptyList()

                buildList {
                    for (i in 0 until docs.length()) {
                        val doc = docs.optJSONObject(i) ?: continue
                        val identifier = doc.optString("identifier").takeIf { it.isNotBlank() } ?: continue
                        val title = doc.optString("title").ifBlank { identifier }
                        val size = doc.optLong("item_size", -1L).takeIf { it > 0L }
                        add(
                            SearchResult(
                                id = "${id}_$identifier",
                                title = title,
                                sourceName = name,
                                downloadUrl = "https://archive.org/download/$identifier/${identifier}_archive.torrent",
                                sizeBytes = size,
                            ),
                        )
                    }
                }
            }
        }
    }
}
