package app.orbis

import app.orbis.domain.util.UrlNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlNormalizerTest {
    @Test
    fun rejectsHttp() {
        assertTrue(UrlNormalizer.normalize("http://api.example.com") is UrlNormalizer.Result.Invalid)
    }

    @Test
    fun stripsTrailingSlashAndV1() {
        val r = UrlNormalizer.normalize("https://api.example.com/v1/")
        assertTrue(r is UrlNormalizer.Result.Valid)
        assertEquals("https://api.example.com", (r as UrlNormalizer.Result.Valid).baseUrl)
    }

    @Test
    fun stripsV1Beta() {
        val r = UrlNormalizer.normalize("https://generativelanguage.googleapis.com/v1beta/")
        assertTrue(r is UrlNormalizer.Result.Valid)
        assertEquals("https://generativelanguage.googleapis.com", (r as UrlNormalizer.Result.Valid).baseUrl)
    }

    @Test
    fun joinsWithoutDuplicateSlashes() {
        assertEquals(
            "https://api.example.com/v1/models",
            UrlNormalizer.joinPath("https://api.example.com/", "/v1/models")
        )
    }
}
