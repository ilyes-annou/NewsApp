package com.example.newsapp.domain.usecase

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetArticleByUrlUseCaseTest {

    private lateinit var repository: NewsRepository
    private lateinit var useCase: GetArticleByUrlUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetArticleByUrlUseCase(repository)
    }

    @Test
    fun `invoke returns article when found in repository`() = runTest {
        val url = "https://example.com/article"
        val expected = fakeArticle(url)
        coEvery { repository.getArticleByUrl(url) } returns expected

        val result = useCase(url)

        assertEquals(expected, result)
        coVerify(exactly = 1) { repository.getArticleByUrl(url) }
    }

    @Test
    fun `invoke returns null when article not found`() = runTest {
        coEvery { repository.getArticleByUrl(any()) } returns null

        val result = useCase("https://example.com/none")

        assertNull(result)
    }

    private fun fakeArticle(url: String) = Article(
        url = url,
        sourceName = "Test",
        author = null,
        title = "Test Title",
        description = null,
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )
}
