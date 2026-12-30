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
import com.rezalaki.cleanmvi.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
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
    fun whenInputValueIsApple_showResultsWithAppleWord(){
        val input = composeRule.onNodeWithTag("searchbar")
        input.performClick()
        input.performTextInput("apple")

        composeRule.waitUntil(timeoutMillis = 12_000) {
            composeRule
                .onAllNodesWithText("apple", substring = true, ignoreCase = true)
                .fetchSemanticsNodes()
                .size >= 3
        }

        val matchingNodes = composeRule.onAllNodesWithText(
            text = "apple",
            substring = true,
            ignoreCase = true
        )
        assert(matchingNodes.fetchSemanticsNodes().size >= 3) {
            "Expected at least 3 items containing 'apple', but found ${matchingNodes.fetchSemanticsNodes().size}"
        }

        val deadline = System.currentTimeMillis() + 3_000
        composeRule.waitUntil(timeoutMillis = 4_000) {
            System.currentTimeMillis() >= deadline
        }
    }

    @Test
    fun fetchBooksWithAppleTileClickOneItemGoToDetailScreenClickFabComments_displayCommentsBottomSheetDialog(){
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

        composeRule.waitUntil(timeoutMillis = 10_000L) {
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
            .performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule
                .onNodeWithText("Comments", useUnmergedTree = true)
                .isDisplayed()
        }

        SystemClock.sleep(3_000L)
    }

}