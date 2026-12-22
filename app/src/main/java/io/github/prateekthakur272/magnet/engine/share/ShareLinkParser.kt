package io.github.prateekthakur272.magnet.engine.share

import android.content.Intent
import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import java.net.URI

object ShareLinkParser {

    private val urlRegex = Regex("""(magnet:\?[^\s]+|https?://[^\s]+)""", RegexOption.IGNORE_CASE)

    private val videoHosts = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "youtu.be",
        "music.youtube.com",
        "instagram.com",
        "www.instagram.com",
        "x.com",
        "twitter.com",
        "www.twitter.com",
        "tiktok.com",
        "www.tiktok.com",
        "vm.tiktok.com",
        "vimeo.com",
        "www.vimeo.com",
        "twitch.tv",
        "www.twitch.tv",
        "soundcloud.com",
        "www.soundcloud.com",
        "reddit.com",
        "www.reddit.com",
    )

    fun extractLink(intent: Intent?): String? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.dataString?.takeIf { it.isNotBlank() }
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
                extractFromText(sharedText)
            }
            else -> null
        }
    }

    fun extractFromText(text: String?): String? {
        if (text.isNullOrBlank()) return null
        return urlRegex.find(text.trim())?.value
    }

    fun inferKind(link: String): DownloadKind {
        val lower = link.trim().lowercase()
        if (lower.startsWith("magnet:") || lower.endsWith(".torrent")) {
            return DownloadKind.TORRENT
        }
        if (lower.contains(".m3u8") || lower.contains(".mpd")) {
            return DownloadKind.STREAM
        }
        val host = runCatching { URI(link.trim()).host?.lowercase() }.getOrNull()
        if (host != null && host in videoHosts) {
            return DownloadKind.VIDEO
        }
        return DownloadKind.HTTP
    }
}
