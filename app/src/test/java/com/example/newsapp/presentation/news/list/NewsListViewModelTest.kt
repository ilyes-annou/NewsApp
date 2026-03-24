package com.example.newsapp.presentation.news.list

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.usecase.GetTopHeadlinesUseCase
import com.example.newsapp.presentation.list.NewsListViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class NewsListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var getTopHeadlines: GetTopHeadlinesUseCase
    private lateinit var viewModel: NewsListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getTopHeadlines = mockk()
    }

    @After
    fun reset() {
        Dispatchers.resetMain()
    }

    @Test
    fun `articles sends list when use case returns data`() = runTest {
        val articles = listOf(fakeArticle("https://example.com/1"))
        every { getTopHeadlines(any()) } returns flowOf(articles)
        viewModel = NewsListViewModel(getTopHeadlines)

        assertEquals(articles, viewModel.articles.value)
    }

    @Test
    fun `errorMessage set when articles list is empty`() = runTest {
        every { getTopHeadlines(any()) } returns flowOf(emptyList())
        viewModel = NewsListViewModel(getTopHeadlines)

        assertNotNull(viewModel.errorMessage.value)
    }

    @Test
    fun `isLoading is false after successful load`() = runTest {
        every { getTopHeadlines(any()) } returns flowOf(listOf(fakeArticle("https://example.com")))
        viewModel = NewsListViewModel(getTopHeadlines)

        assertFalse(viewModel.isLoading.value)
    }



    @Test
    fun `errorMessage is set when use case throws exception`() = runTest {
        every { getTopHeadlines(any()) } returns flow { throw RuntimeException("Network error") }
        viewModel = NewsListViewModel(getTopHeadlines)

        assertNotNull(viewModel.errorMessage.value)
        assertEquals("Network error", viewModel.errorMessage.value)
    }

    @Test
    fun `isLoading is false after exception`() = runTest {
        every { getTopHeadlines(any()) } returns flow { throw RuntimeException("Network error") }
        viewModel = NewsListViewModel(getTopHeadlines)

        assertFalse(viewModel.isLoading.value)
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
