package com.example.newsapp.presentation.news.detail

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.usecase.GetArticleByUrlUseCase
import com.example.newsapp.presentation.detail.NewsDetailViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NewsDetailViewModelTest {

    private val testScheduler = TestCoroutineScheduler()
    private val testDispatcher = UnconfinedTestDispatcher(testScheduler)

    private lateinit var getArticleByUrl: GetArticleByUrlUseCase
    private lateinit var viewModel: NewsDetailViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getArticleByUrl = mockk()
        viewModel = NewsDetailViewModel(getArticleByUrl)
    }

    @After
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has loading false and article null`() {
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.article.value)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadArticle sets article when found`() = runTest(testDispatcher) {
        val url = "https://example.com/article"
        coEvery { getArticleByUrl(url) } returns fakeArticle(url)

        viewModel.loadArticle(url)

        assertEquals(fakeArticle(url), viewModel.article.value)
        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.errorMessage.value)
    }

    @Test
    fun `loadArticle sets errorMessage when article not found`() = runTest(testDispatcher) {
        coEvery { getArticleByUrl(any()) } returns null

        viewModel.loadArticle("https://example.com/none")

        assertNotNull(viewModel.errorMessage.value)
        assertNull(viewModel.article.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `second loadArticle call overwrites first`() = runTest(testDispatcher) {
        val first = fakeArticle("https://example.com/first")
        val second = fakeArticle("https://example.com/second")
        coEvery { getArticleByUrl("https://example.com/first") } returns first
        coEvery { getArticleByUrl("https://example.com/second") } returns second

        viewModel.loadArticle("https://example.com/first")
        viewModel.loadArticle("https://example.com/second")
        advanceUntilIdle()

        assertEquals(second, viewModel.article.value)
    }

    @Test
    fun `loadArticle sets errorMessage when exception is thrown`() = runTest(testDispatcher) {
        coEvery { getArticleByUrl(any()) } throws RuntimeException("Unexpected error")

        viewModel.loadArticle("https://example.com/article")

        assertNotNull(viewModel.errorMessage.value)
        assertNull(viewModel.article.value)
        assertFalse(viewModel.isLoading.value)
    }

    private fun fakeArticle(url: String) = Article(
        url = url,
        sourceName = "Test Source",
        author = "Test Author",
        title = "Test Title",
        description = "Test Description",
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )
}