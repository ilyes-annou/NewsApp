package com.example.newsapp.presentation.news.list

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.newsapp.domain.model.Article
import com.example.newsapp.presentation.detail.NewsDetailContent
import com.example.newsapp.ui.theme.NewsAppTheme
import junit.framework.TestCase.assertTrue
import org.junit.Rule
import org.junit.Test

class NewsDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loading_shows_progress() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = null,
                    isLoading = true,
                    errorMessage = null,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun success_displays_title() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = fakeArticle(title = "Test Title"),
                    isLoading = false,
                    errorMessage = null,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Title").assertIsDisplayed()
    }

    @Test
    fun success_displays_source_name() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = fakeArticle(sourceName = "Test Source"),
                    isLoading = false,
                    errorMessage = null,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Source").assertIsDisplayed()
    }

    @Test
    fun success_displays_description() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = fakeArticle(description = "Test Description"),
                    isLoading = false,
                    errorMessage = null,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Test Description").assertIsDisplayed()
    }

    @Test
    fun success_displays_read_full_article_button() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = fakeArticle(),
                    isLoading = false,
                    errorMessage = null,
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Read full article").assertIsDisplayed()
    }

    @Test
    fun error_displays_error_message() {
        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = null,
                    isLoading = false,
                    errorMessage = "Article not found.",
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Article not found.").assertIsDisplayed()
    }

    @Test
    fun back_button_triggers_callback() {
        var backCalled = false

        composeTestRule.setContent {
            NewsAppTheme {
                NewsDetailContent(
                    article = fakeArticle(),
                    isLoading = false,
                    errorMessage = null,
                    onBack = { backCalled = true },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        assertTrue(backCalled)
    }

    private fun fakeArticle(
        title: String = "Test Title",
        sourceName: String = "Test Source",
        description: String? = "Test description",
    ) = Article(
        url = "https://example.com/article",
        sourceName = sourceName,
        author = "Test Author",
        title = title,
        description = description,
        urlToImage = null,
        publishedAt = "2024-01-01T00:00:00Z",
        content = null,
    )
}