package com.rezalaki.cleanmvi.screen

import android.os.SystemClock
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.rezalaki.cleanmvi.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test


@HiltAndroidTest
class HomeScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun emptyQuery_showsSearchPrompt() {
        composeRule
            .onNodeWithText("find your book by searching at top")
            .assertIsDisplayed()
    }

    @Test
    fun whenInputValueIsSample_showResultsWithSampleWord() {
        composeRule.onNodeWithTag("searchbar")
            .performClick()
            .performTextInput("sample")

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule
                .onAllNodesWithText("sample", substring = true, ignoreCase = true)
                .fetchSemanticsNodes()
                .size >= 3
        }

        val matchingNodes = composeRule.onAllNodesWithText(
            text = "sample",
            substring = true,
            ignoreCase = true
        )
        assert(matchingNodes.fetchSemanticsNodes().size >= 3) {
            "Expected at least 3 items containing 'sample', but found ${matchingNodes.fetchSemanticsNodes().size}"
        }

        val deadline = System.currentTimeMillis() + 3_000
        composeRule.waitUntil(timeoutMillis = 4_000) {
            System.currentTimeMillis() >= deadline
        }
    }

    @Test
    fun whenTypeUnExistedBookTitle_showNoResultTextOnScreen() = runTest {
        val unKnownBookTitle = "no-result-title"
        composeRule.onNodeWithTag("searchbar")
            .performClick()
            .performTextInput(unKnownBookTitle)

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule
                .onNodeWithTag("no-result")
                .isDisplayed()
        }

        SystemClock.sleep(3_000L)
    }

    @Test
    fun fetchBooksWithAppleTileClickOneItemGoToDetailScreen_displayFabInDetailScreen() = runTest {
        val input = composeRule.onNodeWithTag("searchbar")
        input.performClick()
        input.performTextInput("apple")

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule
                .onAllNodesWithTag("bookitem", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeRule
            .onAllNodesWithTag("bookitem")
            .onFirst()
            .performClick()

        composeRule.waitUntil(timeoutMillis = 2_000L) {
            composeRule
                .onAllNodesWithTag("detail-screen", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule
            .onNodeWithTag("detail-screen")
            .assertIsDisplayed()

        composeRule
            .onNodeWithTag("fab")
            .isDisplayed()

        SystemClock.sleep(3_000L)
    }

    @Test
    fun whenInputValueIsApple_scrollToPage3_showApiErrorText() = runTest {
        val input = composeRule.onNodeWithTag("searchbar")
        input.performClick()
        input.performTextInput("apple")

        composeRule.waitUntil(timeoutMillis = 8_000L) {
            composeRule
                .onAllNodesWithTag("bookitem", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        scrollDownUntil { isAppendLoading() }

        scrollDownUntil { isAppendLoading() }
        composeRule.waitUntil(timeoutMillis = 8_000L) {
            composeRule
                .onNodeWithTag("api-error")
                .isDisplayed()
        }

        SystemClock.sleep(3_000L)
    }


    private fun isAppendLoading(): Boolean =
        composeRule
            .onAllNodesWithTag("api-loading")
            .fetchSemanticsNodes()
            .isNotEmpty()

    private fun scrollDownUntil(maxSwipes: Int = 5, condition: () -> Boolean) {
        repeat(maxSwipes) {
            if (condition())
                return

            composeRule
                .onNodeWithTag("lazy-column")
                .performTouchInput { swipeUp() }
            composeRule.waitForIdle()
        }
    }

}