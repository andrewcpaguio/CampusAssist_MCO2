package com.example.campusassist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tabNavigationRestoresState() {
        // Navigate to Offices tab
        composeTestRule.onNodeWithText("Offices").performClick()
        composeTestRule.onNodeWithText("Showing Essential Student Desks").assertIsDisplayed()

        // Navigate to University Map tab
        composeTestRule.onNodeWithText("University Map").performClick()
        composeTestRule.onNodeWithText("Campus Map & Buildings").assertIsDisplayed()

        // Return to Offices tab and verify state / view is restored
        composeTestRule.onNodeWithText("Offices").performClick()
        composeTestRule.onNodeWithText("Showing Essential Student Desks").assertIsDisplayed()
    }

    @Test
    fun doubleTapOpensOnlyOneDetailScreen() {
        // Go to Offices
        composeTestRule.onNodeWithText("Offices").performClick()
        // Click an office card twice rapidly (double tap)
        val officeCard = composeTestRule.onNodeWithText("ADMINISTRATION")
        officeCard.performClick()
        officeCard.performClick()

        // Verify only one detail screen is on back stack (pressing back once returns to Offices list)
        composeTestRule.onNodeWithText("Operating Schedule").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Navigate back").performClick()
        composeTestRule.onNodeWithText("Showing Essential Student Desks").assertIsDisplayed()
    }
}
