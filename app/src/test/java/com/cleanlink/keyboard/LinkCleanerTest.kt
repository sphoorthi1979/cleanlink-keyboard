package com.cleanlink.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class LinkCleanerTest {

    @Test
    fun removesSingleTracker() {
        val input = "https://example.com?utm_source=facebook"
        val expected = "https://example.com"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun removesMultipleTrackers() {
        val input = "https://example.com?utm_source=test&fbclid=abc&gclid=xyz"
        val expected = "https://example.com"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun preservesImportantParameters() {
        val input = "https://example.com/product?id=42&utm_source=test"
        val expected = "https://example.com/product?id=42"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun preservesCleanLinks() {
        val input = "https://example.com/product"

        assertEquals(input, LinkCleaner.clean(input))
    }

    @Test
    fun handlesInvalidLinks() {
        val input = "Hello World"

        assertEquals(input, LinkCleaner.clean(input))
    }

    @Test
    fun preservesFragment() {
        val input = "https://example.com?fbclid=abc#section"
        val expected = "https://example.com#section"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun removesAllTrackingParameters() {
        val input = "https://example.com?" +
                "utm_source=a&utm_medium=b&" +
                "utm_campaign=c&utm_term=d&" +
                "utm_content=e&fbclid=f&" +
                "gclid=g&yclid=h&mc_cid=i&" +
                "mc_eid=j&igshid=k"

        val expected = "https://example.com"

        assertEquals(expected, LinkCleaner.clean(input))
    }
    @Test
    fun removesLinkedInTracking() {
        val input =
            "https://www.linkedin.com/posts/demo?utm_source=share&rcm=test"

        val expected =
            "https://www.linkedin.com/posts/demo"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun preservesRcmOnOtherWebsites() {
        val input = "https://example.com/product?rcm=123"

        assertEquals(input, LinkCleaner.clean(input))
    }
    @Test
    fun removesYouTubeShortLinkTracking() {
        val input = "https://youtu.be/dQw4w9WgXc?si=test123"
        val expected = "https://youtu.be/dQw4w9WgXc"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun removesYouTubeTracking() {
        val input = "https://www.youtube.com/watch?v=123&si=test123"
        val expected = "https://www.youtube.com/watch?v=123"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun removesInstagramTracking() {
        val input = "https://www.instagram.com/p/ABC123/?igsh=test123"
        val expected = "https://www.instagram.com/p/ABC123/"

        assertEquals(expected, LinkCleaner.clean(input))
    }

    @Test
    fun preservesParametersOnOtherWebsites() {
        val input = "https://example.com?id=42&si=123&igsh=456"

        assertEquals(input, LinkCleaner.clean(input))
    }

    @Test
    fun preservesParametersOnLookalikeDomains() {
        val input = "https://fakeyoutube.com/watch?si=123"

        assertEquals(input, LinkCleaner.clean(input))
    }
}
