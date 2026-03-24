package com.example.newsapp.domain.usecase


import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetTopHeadlinesUseCaseTest {

    private lateinit var repository: NewsRepository
    private lateinit var useCase: GetTopHeadlinesUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetTopHeadlinesUseCase(repository)
    }

    @Test
    fun `invoke with supported language does query with same language`() = runTest {
        val articles = listOf(fakeArticle("https://example.com/1"))
        every { repository.getTopHeadlines("fr") } returns flowOf(articles)

        val result = useCase("fr").toList()

        assertEquals(listOf(articles), result)
        verify(exactly = 1) { repository.getTopHeadlines("fr") }
    }

    @Test
    fun `invoke with unsupported language falls back to english`() = runTest {
        every { repository.getTopHeadlines("en") } returns flowOf(emptyList())

        useCase("xx").toList()

        verify(exactly = 1) { repository.getTopHeadlines("en") }
    }

    @Test
    fun `invoke with all supported languages does not fall back`() = runTest {
        val supported = listOf("ar", "de", "en", "es", "fr", "he", "it", "nl", "no", "pt", "ru", "sv", "ud", "zh")
        supported.forEach { lang ->
            every { repository.getTopHeadlines(lang) } returns flowOf(emptyList())
            useCase(lang).toList()
            verify { repository.getTopHeadlines(lang) }
        }
    }

    @Test
    fun `invoke with empty language falls back to english`() = runTest {
        every { repository.getTopHeadlines("en") } returns flowOf(emptyList())

        useCase("").toList()

        verify(exactly = 1) { repository.getTopHeadlines("en") }
    }

    @Test
    fun `invoke with uppercase language falls back to english`() = runTest {
        every { repository.getTopHeadlines("en") } returns flowOf(emptyList())

        useCase("FR").toList()

        verify(exactly = 1) { repository.getTopHeadlines("en") }
    }

    private fun fakeArticle(url: String) = Article(
        url = url,
        sourceName = "Test Source",
        author = null,
        title = "Test Title",
        description = null,
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )
}
