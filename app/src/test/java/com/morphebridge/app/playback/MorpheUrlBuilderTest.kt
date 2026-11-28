package com.morphebridge.app.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MorpheUrlBuilderTest {

    @Test
    fun buildSearchUrl_songTitleOnly_encodesSpacesAsPercent20() {
        val url = MorpheUrlBuilder.buildSearchUrl(songTitle = "Midnight City")
        assertEquals("https://music.youtube.com/search?q=Midnight%20City", url)
    }

    @Test
    fun buildSearchUrl_songTitleAndArtist_combinesAndEncodesBoth() {
        val url = MorpheUrlBuilder.buildSearchUrl(
            songTitle = "Midnight City",
            artistName = "M83"
        )
        assertEquals("https://music.youtube.com/search?q=Midnight%20City%20M83", url)
    }

    @Test
    fun buildSearchUrl_blankArtist_omitsArtist() {
        val url = MorpheUrlBuilder.buildSearchUrl(
            songTitle = "  Resonance  ",
            artistName = "   "
        )
        assertEquals("https://music.youtube.com/search?q=Resonance", url)
    }

    @Test
    fun buildSearchUrl_specialCharacters_safelyPercentEncoded() {
        val url = MorpheUrlBuilder.buildSearchUrl(
            songTitle = "Rock & Roll? #1 + 100%",
            artistName = "AC/DC"
        )
        assertEquals(
            "https://music.youtube.com/search?q=Rock%20%26%20Roll%3F%20%231%20%2B%20100%25%20AC%2FDC",
            url
        )
    }

    @Test
    fun buildSearchUrl_unicodeCharacters_utf8Encoded() {
        val url = MorpheUrlBuilder.buildSearchUrl(
            songTitle = "夜に駆ける",
            artistName = "YOASOBI"
        )
        assertEquals(
            "https://music.youtube.com/search?q=%E5%A4%9C%E3%81%AB%E9%A7%86%E3%81%91%E3%82%8B%20YOASOBI",
            url
        )
    }

    @Test
    fun buildSearchUrl_blankSongTitle_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException::class.java) {
            MorpheUrlBuilder.buildSearchUrl(songTitle = "   ", artistName = "M83")
        }
    }
}
