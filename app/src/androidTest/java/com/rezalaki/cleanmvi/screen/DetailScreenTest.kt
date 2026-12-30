package com.rezalaki.cleanmvi.screen

import android.os.SystemClock
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertValueEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isNotDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.rezalaki.cleanmvi.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test


@HiltAndroidTest
class DetailScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun navigateFromHomeToDetailScreen() {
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
    }


    @Before
    fun setup() {
        hiltRule.inject()
        navigateFromHomeToDetailScreen()
    }


    @Test
    fun clickCommentFabTypeNewComment_mustShowNewCommentAndNotShowNoCommentFound() {
        val commentTextBody = "I am the first comment"
        composeRule
            .onNodeWithTag("fab")
            .performClick()

        composeRule
            .onNodeWithText("No Comment Found!", useUnmergedTree = true)
            .isDisplayed()

        composeRule
            .onNodeWithTag("input")
            .performClick()
            .performTextInput(commentTextBody)

        composeRule
            .onNodeWithTag("send")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 1_000L) {
            composeRule
                .onNodeWithText("No Comment Found!", useUnmergedTree = true)
                .isNotDisplayed()
                .and(
                    composeRule
                        .onNodeWithText(commentTextBody, useUnmergedTree = true)
                        .isDisplayed()
                )
        }

        composeRule
            .onNodeWithTag("input")
            .assert(hasText(""))

        SystemClock.sleep(3_000L)
    }

    @Test
    fun clickCommentFabTypeNewCommentLessThan3Characters_inputMustContainTheText() {
        val commentTextBodyLessThan3Character = "AB"
        composeRule
            .onNodeWithTag("fab")
            .performClick()

        composeRule
            .onNodeWithText("No Comment Found!", useUnmergedTree = true)
            .isDisplayed()

        composeRule
            .onNodeWithTag("input")
            .performClick()
            .performTextInput(commentTextBodyLessThan3Character)

        composeRule
            .onNodeWithTag("send")
            .performClick()

        composeRule
            .onNodeWithText("No Comment Found!", useUnmergedTree = true)
            .isDisplayed()

        composeRule
            .onNodeWithTag("input")
            .assert(hasText(commentTextBodyLessThan3Character))
    }

    @Test
    fun clickFabInsertNewCommentPressDeleteIconConfirmDialog_mustShowTextOfEmptyCommentList() = runTest {
        val sampleCommentText = "sample comment for this book"
        composeRule
            .onNodeWithTag("fab")
            .performClick()

        composeRule
            .onNodeWithTag("input")
            .performClick()
            .performTextInput(sampleCommentText)

        composeRule
            .onNodeWithTag("send")
            .performClick()

        composeRule.waitUntil(timeoutMillis = 1_000L) {
            composeRule
                .onNodeWithText(sampleCommentText, useUnmergedTree = true)
                .isDisplayed()
        }

        composeRule
            .onAllNodesWithContentDescription("delete")
            .onFirst()
            .performClick()

        composeRule.waitUntil(timeoutMillis = 1_000L) {
            composeRule
                .onNodeWithTag("confirm")
                .isDisplayed()
        }

        composeRule
            .onNodeWithTag("confirm")
            .performClick()

        val notDisplayCommentText = composeRule
            .onNodeWithText(sampleCommentText)
            .isNotDisplayed()

        val notDisplayCommentDeleteIcon = composeRule
            .onNodeWithContentDescription("delete")
            .isNotDisplayed()

        val noCommentTextFound = composeRule
            .onNodeWithText("No Comment Found!")
            .isDisplayed()

        assert(notDisplayCommentDeleteIcon && notDisplayCommentText && noCommentTextFound)
    }

}