package io.github.prateekthakur272.magnet.engine.browser

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdBlockerTest {

    private val adBlocker = AdBlocker()

    @Test
    fun blocksKnownAdDomainsAndSubdomains() {
        assertTrue(adBlocker.shouldBlockHostAndPath("doubleclick.net", "/"))
        assertTrue(adBlocker.shouldBlockHostAndPath("ad.doubleclick.net", "/pixel"))
        assertTrue(adBlocker.shouldBlockHostAndPath("pagead2.googlesyndication.com", "/pagead/js/adsbygoogle.js"))
    }

    @Test
    fun blocksAdPathsOnAnyHost() {
        assertTrue(adBlocker.shouldBlockHostAndPath("example.com", "/assets/ads.js"))
        assertTrue(adBlocker.shouldBlockHostAndPath("example.com", "/prebid/bundle.js"))
    }

    @Test
    fun allowsNormalContentHosts() {
        assertFalse(adBlocker.shouldBlockHostAndPath("wikipedia.org", "/wiki/Android"))
        assertFalse(adBlocker.shouldBlockHostAndPath("github.com", "/prateekthakur272/Magnet"))
        assertFalse(adBlocker.shouldBlockHostAndPath(null, "/"))
    }
}
