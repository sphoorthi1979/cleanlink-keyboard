package com.cleanlink.keyboard



import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import java.util.Locale

object LinkCleaner {

    private val trackingParams = setOf(
        "utm_source",
        "utm_medium",
        "utm_campaign",
        "utm_term",
        "utm_content",
        "fbclid",
        "gclid",
        "yclid",
        "mc_cid",
        "mc_eid",
        "igshid"
    )

    fun clean(url: String): String {

        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return url
        }

        if (
            uri.scheme?.lowercase(Locale.ROOT)
            !in setOf("http", "https") ||
            uri.host == null ||
            uri.rawUserInfo != null
        ) {
            return url
        }
        val host = uri.host.lowercase(Locale.ROOT)

        val isLinkedIn = host == "linkedin.com" ||
                host.endsWith(".linkedin.com")
        val isYouTube = host == "youtube.com" ||
                host.endsWith(".youtube.com") ||
                host == "youtu.be"

        val isInstagram = host == "instagram.com" ||
                host.endsWith(".instagram.com")
        val query = uri.rawQuery ?: return url

        val parts = query.split('&')

        val kept = parts.filterNot { part ->

            val key = part.substringBefore('=')

            val decoded = URLDecoder.decode(
                key, "UTF-8"
            )

            val name = decoded.lowercase(Locale.ROOT)

            name in trackingParams ||
                    (isLinkedIn && name == "rcm") ||
                    (isYouTube && name == "si") ||
                    (isInstagram && name == "igsh")
        }

        if (kept.size == parts.size) {
            return url
        }

        val base = url.substringBefore('#')
            .substringBefore('?')

        val fragment = uri.rawFragment?.let {
            "#$it"
        } ?: ""

        val remaining = if (kept.all { it.isEmpty() }) {
            ""
        } else {
            "?${kept.joinToString("&")}"
        }

        return base + remaining + fragment
    }
}