package com.example.newsapp.data.remote.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsApiServiceTest {

    private fun buildService(handler: MockRequestHandler): NewsApiService {
        val mockEngine = MockEngine(handler)
        val json = Json
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) { json(json) }
            defaultRequest {
                url("https://newsapi.org/v2/")
                header("X-Api-Key", "test-key")
            }
        }
        return NewsApiService(client)
    }

    @Test
    fun `getTopHeadlines returns articles on 200`() = runTest {
        val service = buildService {
            respond(
                content = ByteReadChannel(FAKE_RESPONSE_JSON),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val result = service.getTopHeadlines("fr")

        assertEquals("ok", result.status)
        assertEquals(1, result.articles.size)
        assertEquals("Test Title", result.articles[0].title)
        assertEquals("Test Source", result.articles[0].source.name)
    }



    @Test
    fun `getTopHeadlines sends request to correct endpoint`() = runTest {
        var capturedUrl: Url? = null
        val service = buildService { request ->
            capturedUrl = request.url
            respond(
                content = ByteReadChannel(FAKE_RESPONSE_JSON),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        service.getTopHeadlines("fr")

        assertTrue(capturedUrl?.pathSegments?.contains("everything") == true)
        assertEquals("france", capturedUrl?.parameters?.get("q"))
    }

    @Test
    fun `getTopHeadlines sends pageSize as query parameter`() = runTest {
        var capturedUrl: Url? = null
        val service = buildService { request ->
            capturedUrl = request.url
            respond(
                content = ByteReadChannel(FAKE_RESPONSE_JSON),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        service.getTopHeadlines("en", pageSize = 10)

        assertEquals("10", capturedUrl?.parameters?.get("pageSize"))
    }

    @Test
    fun `getTopHeadlines throws on 401 unauthorized`() = runTest {
        val service = buildService {
            respond(
                content = ByteReadChannel("""{"status":"error","code":"apiKeyInvalid"}"""),
                status = HttpStatusCode.Unauthorized,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val result = runCatching { service.getTopHeadlines("en") }

        assertTrue(result.isFailure)
    }

    @Test
    fun `getTopHeadlines throws on incorrect json`() = runTest {
        val service = buildService {
            respond(
                content = ByteReadChannel("not valid json {{{"),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val result = runCatching { service.getTopHeadlines("en") }

        assertTrue(result.isFailure)
    }

    @Test
    fun `getTopHeadlines handles empty articles list`() = runTest {
        val service = buildService {
            respond(
                content = ByteReadChannel("""{"status":"ok","totalResults":0,"articles":[]}"""),
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }

        val result = service.getTopHeadlines("en")

        assertEquals("ok", result.status)
        assertTrue(result.articles.isEmpty())
    }

    companion object {
        private val FAKE_RESPONSE_JSON = """
            {
              "status": "ok",
              "totalResults": 1,
              "articles": [
                {
                  "source": { "id": "test", "name": "Test Source" },
                  "author": "Test Author",
                  "title": "Test Title",
                  "description": "Test Description",
                  "url": "https://example.com",
                  "urlToImage": "https://example.com/test.jpg",
                  "publishedAt": "2026-01-01T10:00:00Z",
                  "content": "Test Content"
                }
              ]
            }
        """.trimIndent()
    }
}