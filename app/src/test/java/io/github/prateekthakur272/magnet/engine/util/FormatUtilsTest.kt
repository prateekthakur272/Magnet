package io.github.prateekthakur272.magnet.engine.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatBytes_handlesBoundaries() {
        assertEquals("0 B", FormatUtils.formatBytes(-10L))
        assertEquals("0 B", FormatUtils.formatBytes(0L))
        assertEquals("512 B", FormatUtils.formatBytes(512L))
        assertEquals("1.0 KB", FormatUtils.formatBytes(1024L))
        assertEquals("1.0 MB", FormatUtils.formatBytes(1024L * 1024L))
        assertEquals("2.5 GB", FormatUtils.formatBytes((2.5 * 1024L * 1024L * 1024L).toLong()))
    }

    @Test
    fun formatSpeed_appendsPerSecond() {
        assertEquals("1.0 MB/s", FormatUtils.formatSpeed(1024L * 1024L))
    }

    @Test
    fun formatEta_formatsSecondsMinutesHours() {
        assertNull(FormatUtils.formatEta(0L, 100L))
        assertNull(FormatUtils.formatEta(100L, 0L))
        assertEquals("45s", FormatUtils.formatEta(4500L, 100L))
        assertEquals("2m 5s", FormatUtils.formatEta(125_000L, 1000L))
        assertEquals("1h 1m", FormatUtils.formatEta(3660_000L, 1000L))
    }
}
