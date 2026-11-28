package com.morphebridge.app.playback

import android.content.Intent
import com.morphebridge.app.MorpheConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MorpheIntentFactoryTest {

    @Test
    fun createPlaySongIntent_setsExplicitMorphePackageAndViewAction() {
        val intent = MorpheIntentFactory.createPlaySongIntent(
            songTitle = "Instant Crush",
            artistName = "Daft Punk"
        )

        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals(MorpheConstants.MORPHE_PACKAGE_NAME, intent.`package`)
        assertNotEquals("com.google.android.apps.youtube.music", intent.`package`)
        assertEquals(
            "https://music.youtube.com/search?q=Instant%20Crush%20Daft%20Punk",
            intent.dataString
        )
        assertTrue(intent.hasCategory(Intent.CATEGORY_BROWSABLE))
        assertTrue((intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0)
    }

    @Test
    fun createPlaySearchUrlIntent_rejectsNonHttpsOrForeignHost() {
        assertThrows(IllegalArgumentException::class.java) {
            MorpheIntentFactory.createPlaySearchUrlIntent("http://music.youtube.com/search?q=test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            MorpheIntentFactory.createPlaySearchUrlIntent("https://evil.example.com/search?q=test")
        }
        assertThrows(IllegalArgumentException::class.java) {
            MorpheIntentFactory.createPlaySearchUrlIntent("https://music.youtube.com/watch?v=123")
        }
        assertThrows(IllegalArgumentException::class.java) {
            MorpheIntentFactory.createPlaySearchUrlIntent("https://music.youtube.com/search?q=")
        }
    }
}
