package com.morphebridge.app.playback

import com.morphebridge.app.MorpheConstants
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Pure-Kotlin URL builder for YouTube Music search queries routed to Morphe.
 * Uses strict UTF-8 percent encoding (%20 for spaces) so arbitrary track titles
 * and artist names cannot break query parsing.
 */
object MorpheUrlBuilder {

    fun buildSearchQuery(songTitle: String, artistName: String? = null): String {
        val cleanTitle = songTitle.trim()
        require(cleanTitle.isNotEmpty()) { "songTitle must not be blank" }

        val cleanArtist = artistName?.trim()?.takeIf { it.isNotEmpty() }
        return if (cleanArtist != null) {
            "$cleanTitle $cleanArtist"
        } else {
            cleanTitle
        }
    }

    fun buildSearchUrl(songTitle: String, artistName: String? = null): String {
        val query = buildSearchQuery(songTitle = songTitle, artistName = artistName)
        val encodedQuery = URLEncoder
            .encode(query, StandardCharsets.UTF_8.name())
            .replace("+", "%20")
        return "${MorpheConstants.YOUTUBE_MUSIC_SEARCH_BASE_URL}?q=$encodedQuery"
    }
}
