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
}