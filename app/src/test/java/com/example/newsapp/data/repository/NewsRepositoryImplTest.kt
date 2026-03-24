package com.example.newsapp.data.repository

import com.example.newsapp.data.local.dao.ArticleDao
import com.example.newsapp.data.local.entity.ArticleEntity
import com.example.newsapp.data.remote.api.NewsApiService
import com.example.newsapp.data.remote.dto.ArticleDto
import com.example.newsapp.data.remote.dto.NewsResponseDto
import com.example.newsapp.data.remote.dto.SourceDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class NewsRepositoryImplTest {

    private lateinit var apiService: NewsApiService
    private lateinit var articleDao: ArticleDao
    private lateinit var repository: NewsRepositoryImpl

    @Before
    fun setUp() {
        apiService = mockk()
        articleDao = mockk(relaxed = true)
        repository = NewsRepositoryImpl(apiService, articleDao)
    }

    @Test
    fun `getTopHeadlines emits mapped domain articles from local cache`() = runTest {
        val entity = fakeEntity("https://example.com/1")
        every { articleDao.observeArticles() } returns flowOf(listOf(entity))
        coEvery { apiService.getTopHeadlines(any(), any()) } returns fakeResponse(emptyList())

        val articles = repository.getTopHeadlines("en").first()

        assertEquals(1, articles.size)
        assertEquals(entity.url, articles[0].url)
        assertEquals(entity.title, articles[0].title)
    }

    @Test
    fun `getTopHeadlines refreshes cache on subscription`() = runTest {
        val dto = fakeArticleDto("https://example.com/2")
        every { articleDao.observeArticles() } returns flowOf(emptyList())
        coEvery { apiService.getTopHeadlines("fr", any()) } returns fakeResponse(listOf(dto))

        repository.getTopHeadlines("fr").first()

        coVerify { articleDao.clearArticles() }
        coVerify { articleDao.insertArticles(any()) }
    }

    @Test
    fun `getTopHeadlines does not crash when API call fails`() = runTest {
        every { articleDao.observeArticles() } returns flowOf(emptyList())
        coEvery { apiService.getTopHeadlines(any(), any()) } throws RuntimeException("Network error")

        val result = runCatching { repository.getTopHeadlines("en").first() }
        assertEquals(true, result.isSuccess)
    }

    @Test
    fun `getArticleByUrl returns null when article not found`() = runTest {
        coEvery { articleDao.getArticleByUrl("missing-url") } returns null

        val result = repository.getArticleByUrl("missing-url")

        assertNull(result)
    }

    @Test
    fun `getArticleByUrl returns mapped domain article when found`() = runTest {
        val entity = fakeEntity("https://example.com/found")
        coEvery { articleDao.getArticleByUrl("https://example.com/found") } returns entity

        val result = repository.getArticleByUrl("https://example.com/found")

        assertEquals(entity.url, result?.url)
        assertEquals(entity.title, result?.title)
    }

    @Test
    fun `articles with blank title are filtered out`() = runTest {
        val validDto = fakeArticleDto("https://example.com/valid")
        val blankTitleDto = fakeArticleDto("https://example.com/blank").copy(title = "")
        every { articleDao.observeArticles() } returns flowOf(emptyList())
        coEvery { apiService.getTopHeadlines(any(), any()) } returns fakeResponse(listOf(validDto, blankTitleDto))

        repository.getTopHeadlines("en").first()

        coVerify {
            articleDao.insertArticles(match { it.size == 1 && it[0].url == "https://example.com/valid" })
        }
    }

    @Test
    fun `articles with blank url are filtered out`() = runTest {
        val validDto = fakeArticleDto("https://example.com/valid")
        val blankUrlDto = fakeArticleDto("").copy(url = "")
        every { articleDao.observeArticles() } returns flowOf(emptyList())
        coEvery { apiService.getTopHeadlines(any(), any()) } returns fakeResponse(listOf(validDto, blankUrlDto))

        repository.getTopHeadlines("en").first()

        coVerify {
            articleDao.insertArticles(match { it.size == 1 })
        }
    }

    @Test
    fun `cache is not cleared when network returns empty list`() = runTest {
        val existing = listOf(fakeEntity("https://example.com/cached"))
        every { articleDao.observeArticles() } returns flowOf(existing)
        coEvery { apiService.getTopHeadlines(any(), any()) } returns fakeResponse(emptyList())

        repository.getTopHeadlines("en").first()

        coVerify(exactly = 0) { articleDao.clearArticles() }
    }

    @Test
    fun `second call to getTopHeadlines refreshes cache`() = runTest {
        val dto = fakeArticleDto("https://example.com/1")
        every { articleDao.observeArticles() } returns flowOf(emptyList())
        coEvery { apiService.getTopHeadlines(any(), any()) } returns fakeResponse(listOf(dto))

        repository.getTopHeadlines("en").first()
        repository.getTopHeadlines("en").first()

        coVerify(exactly = 2) { articleDao.clearArticles() }
    }

    private fun fakeEntity(url: String) = ArticleEntity(
        url = url,
        sourceName = "Test Source",
        author = null,
        title = "Test Title",
        description = null,
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )

    private fun fakeArticleDto(url: String) = ArticleDto(
        source = SourceDto(id = null, name = "Test Source"),
        author = null,
        title = "Test Title",
        description = null,
        url = url,
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )

    private fun fakeResponse(articles: List<ArticleDto>) = NewsResponseDto(
        status = "ok",
        totalResults = articles.size,
        articles = articles,
    )
}
