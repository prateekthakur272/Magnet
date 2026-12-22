package io.github.prateekthakur272.magnet.engine.feeds

import android.util.Xml
import io.github.prateekthakur272.magnet.di.IoDispatcher
import io.github.prateekthakur272.magnet.domain.model.FeedItem
import io.github.prateekthakur272.magnet.domain.model.FeedSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedFetcher @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun fetch(feed: FeedSource): Result<List<FeedItem>> = withContext(ioDispatcher) {
        runCatching {
            val request = Request.Builder().url(feed.url).get().build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code} for ${feed.title}")
                }
                val body = response.body ?: throw IllegalStateException("Empty feed body")
                body.byteStream().use { stream ->
                    parseXml(stream, feed.title)
                }
            }
        }
    }

    private fun parseXml(stream: InputStream, feedTitle: String): List<FeedItem> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(stream, null)

        val items = mutableListOf<FeedItem>()
        var inEntry = false
        var currentTag: String? = null
        var title = ""
        var link = ""
        var pubDate: String? = null
        var sizeBytes: Long? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val name = parser.name.lowercase()
                    if (name == "item" || name == "entry") {
                        inEntry = true
                        title = ""
                        link = ""
                        pubDate = null
                        sizeBytes = null
                    } else if (inEntry) {
                        currentTag = name
                        when (name) {
                            "enclosure" -> {
                                val encUrl = parser.getAttributeValue(null, "url")
                                if (!encUrl.isNullOrBlank()) link = encUrl
                                sizeBytes = parser.getAttributeValue(null, "length")?.toLongOrNull()
                            }
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank() && link.isBlank()) link = href
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inEntry) {
                        val text = parser.text.orEmpty().trim()
                        if (text.isNotEmpty()) {
                            when (currentTag) {
                                "title" -> if (title.isBlank()) title = text
                                "link" -> if (link.isBlank()) link = text
                                "pubdate", "published", "updated" -> if (pubDate.isNullOrBlank()) pubDate = text
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val name = parser.name.lowercase()
                    if (name == "item" || name == "entry") {
                        if (inEntry && title.isNotBlank() && link.isNotBlank()) {
                            items.add(
                                FeedItem(
                                    title = title,
                                    link = link,
                                    feedTitle = feedTitle,
                                    publishedAt = pubDate,
                                    sizeBytes = sizeBytes,
                                ),
                            )
                        }
                        inEntry = false
                    }
                    currentTag = null
                }
            }
            eventType = parser.next()
        }
        return items
    }
}
