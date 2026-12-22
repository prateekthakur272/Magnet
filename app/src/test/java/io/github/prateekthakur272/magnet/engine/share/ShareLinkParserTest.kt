package io.github.prateekthakur272.magnet.engine.share

import io.github.prateekthakur272.magnet.domain.model.DownloadKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShareLinkParserTest {

    @Test
    fun extractFromText_findsHttpAndMagnetLinks() {
        assertNull(ShareLinkParser.extractFromText(null))
        assertNull(ShareLinkParser.extractFromText("just some text"))
        assertEquals(
            "https://example.com/file.zip",
            ShareLinkParser.extractFromText("Check this out: https://example.com/file.zip"),
        )
        assertEquals(
            "magnet:?xt=urn:btih:0123456789abcdef",
            ShareLinkParser.extractFromText("Link magnet:?xt=urn:btih:0123456789abcdef here"),
        )
    }

    @Test
    fun inferKind_detectsTorrentStreamVideoAndHttp() {
        assertEquals(DownloadKind.TORRENT, ShareLinkParser.inferKind("magnet:?xt=urn:btih:abc"))
        assertEquals(DownloadKind.TORRENT, ShareLinkParser.inferKind("https://example.com/ubuntu.torrent"))
        assertEquals(DownloadKind.STREAM, ShareLinkParser.inferKind("https://cdn.example.com/video/index.m3u8"))
        assertEquals(DownloadKind.STREAM, ShareLinkParser.inferKind("https://cdn.example.com/video/manifest.mpd"))
        assertEquals(DownloadKind.VIDEO, ShareLinkParser.inferKind("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals(DownloadKind.VIDEO, ShareLinkParser.inferKind("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals(DownloadKind.HTTP, ShareLinkParser.inferKind("https://example.com/archive.zip"))
    }
}
