package org.mediainfo.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MediaInfoOpenFailureTest {

    @Test
    fun failureTextMatchesTheNativeBridge() {
        val bridge = listOf("../native/bridge/mediainfo_jni.cpp", "native/bridge/mediainfo_jni.cpp")
            .map(::File)
            .first { it.isFile }
        val nativeText = Regex("""constexpr char kOpenError\[] = "([^"]*)";""")
            .find(bridge.readText())
            ?.groupValues
            ?.get(1)
        assertEquals(nativeText, MediaInfo.OPEN_FAILURE_TEXT)
    }

    @Test
    fun onlyTheExactFailureTextIsAnOpenFailure() {
        assertTrue(MediaInfo.isOpenFailure("Error opening file..."))

        assertFalse(MediaInfo.isOpenFailure(null))
        assertFalse(MediaInfo.isOpenFailure(""))
        assertFalse(MediaInfo.isOpenFailure("Wave"))
        assertFalse(MediaInfo.isOpenFailure("Error opening file...\r\n"))
        assertFalse(MediaInfo.isOpenFailure("General\r\nComplete name : Error opening file...\r\n"))
        assertFalse(MediaInfo.isOpenFailure("""{"media":{"@ref":"Error opening file..."}}"""))
    }
}
