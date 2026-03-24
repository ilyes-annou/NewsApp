package com.example.newsapp.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.newsapp.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class NewsNavHostTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun app_starts_on_news_list_screen() {
        composeTestRule.onNodeWithText("Top Headlines").assertIsDisplayed()
    }

    @Test
    fun clicking_article_navigates_to_detail_screen() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag("article_card")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onAllNodesWithTag("article_card")[0].performClick()

        composeTestRule.onNodeWithText("Article Detail").assertIsDisplayed()
    }

    @Test
    fun back_button_navigates_back_to_list_screen() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithTag("article_card")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule.onAllNodesWithTag("article_card")[0].performClick()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        composeTestRule.onNodeWithText("Top Headlines").assertIsDisplayed()
    }
}