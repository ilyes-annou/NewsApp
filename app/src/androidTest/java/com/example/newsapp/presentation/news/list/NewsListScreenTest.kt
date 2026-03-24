package com.example.newsapp.presentation.news.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.newsapp.domain.model.Article
import com.example.newsapp.presentation.list.NewsListContent
import com.example.newsapp.ui.theme.NewsAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test


class NewsListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loading_shows_circular_progress() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsListContent(
                    articles = emptyList(),
                    isLoading = true,
                    errorMessage = null,
                    onArticleClick = {},
                    onRefresh = {},
                )
            }
        }

        composeTestRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertIsDisplayed()
    }

    @Test
    fun success_displays_article_title() {
        val article = fakeArticle(url = "https://example.com/1", title = "Test Title")

        composeTestRule.setContent {
            NewsAppTheme {
                NewsListContent(
                    articles = listOf(article),
                    isLoading = false,
                    errorMessage = null,
                    onArticleClick = {},
                    onRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Title").assertIsDisplayed()
    }

    @Test
    fun success_displays_source_name() {
        val article = fakeArticle(url = "https://example.com/2", sourceName = "Test Source")

        composeTestRule.setContent {
            NewsAppTheme {
                NewsListContent(
                    articles = listOf(article),
                    isLoading = false,
                    errorMessage = null,
                    onArticleClick = {},
                    onRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Source").assertIsDisplayed()
    }

    @Test
    fun error_displays_error_message_and_retry_button() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsListContent(
                    articles = emptyList(),
                    isLoading = false,
                    errorMessage = "Network unavailable",
                    onArticleClick = {},
                    onRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Network unavailable").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun clicking_article_triggers_callback_with_correct_url() {
        var clickedArticleUrl: String? = null
        val article = fakeArticle(url = "https://example.com/clicked", title = "Test Title")

        composeTestRule.setContent {
            NewsAppTheme {
                NewsListContent(
                    articles = listOf(article),
                    isLoading = false,
                    errorMessage = null,
                    onArticleClick = { clickedArticleUrl = it },
                    onRefresh = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Title").performClick()
        assertEquals(article.url, clickedArticleUrl)
    }

    private fun fakeArticle(
        url: String = "https://example.com",
        title: String = "Test Title",
        sourceName: String = "Test Source",
    ) = Article(
        url = url,
        sourceName = sourceName,
        author = null,
        title = title,
        description = null,
        urlToImage = null,
        publishedAt = "2026-01-01T00:00:00Z",
        content = null,
    )
}