package io.github.prateekthakur272.magnet.engine.video

import org.junit.Assert.assertEquals
import org.junit.Test

class YtDlpSpeedParserTest {

    @Test
    fun parseBytesPerSec_handlesCommonUnits() {
        assertEquals(0L, YtDlpSpeedParser.parseBytesPerSec(null))
        assertEquals(0L, YtDlpSpeedParser.parseBytesPerSec("Downloading webpage"))
        assertEquals(512L * 1024L, YtDlpSpeedParser.parseBytesPerSec("[download]  12.3% of 100MiB at 512.0KiB/s ETA 03:10"))
        assertEquals((2.5 * 1024 * 1024).toLong(), YtDlpSpeedParser.parseBytesPerSec("[download]  50.0% of 100MiB at 2.5MiB/s ETA 00:20"))
        assertEquals(1_500_000L, YtDlpSpeedParser.parseBytesPerSec("at 1.5MB/s"))
    }
}
