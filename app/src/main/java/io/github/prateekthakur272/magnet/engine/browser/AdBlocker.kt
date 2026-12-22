package io.github.prateekthakur272.magnet.engine.browser

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lightweight pure-Kotlin host/path ad & tracker blocker.
 * Designed so external EasyList/filter-list rules can be loaded into [blockedDomains] later.
 */
@Singleton
class AdBlocker @Inject constructor() {

    private val blockedDomains: Set<String> = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "google-analytics.com",
        "googletagmanager.com",
        "adservice.google.com",
        "adnxs.com",
        "adsrvr.org",
        "advertising.com",
        "amazon-adsystem.com",
        "criteo.com",
        "criteo.net",
        "facebook.net",
        "scorecardresearch.com",
        "taboola.com",
        "outbrain.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "juicyads.com",
        "quantserve.com",
        "rubiconproject.com",
        "pubmatic.com",
        "openx.net",
        "moatads.com",
        "hotjar.com",
        "mixpanel.com",
        "segment.io",
        "amplitude.com",
        "unityads.unity3d.com",
        "applovin.com",
    )

    private val blockedPathKeywords: List<String> = listOf(
        "/pagead/",
        "/adserver/",
        "/doubleclick/",
        "/ads.js",
        "/popunder",
        "/prebid",
    )

    fun shouldBlock(uri: Uri?): Boolean =
        shouldBlockHostAndPath(uri?.host, uri?.path)

    fun shouldBlockHostAndPath(rawHost: String?, rawPath: String?): Boolean {
        val host = rawHost?.lowercase()?.takeIf { it.isNotBlank() } ?: return false
        var domain = host
        while (domain.contains('.')) {
            if (domain in blockedDomains) return true
            domain = domain.substringAfter('.')
        }
        val path = rawPath?.lowercase().orEmpty()
        return blockedPathKeywords.any { path.contains(it) }
    }

    fun emptyResponse(): WebResourceResponse = WebResourceResponse(
        "text/plain",
        "utf-8",
        ByteArrayInputStream(ByteArray(0)),
    )
}
