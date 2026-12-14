package com.example.campusassist

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campusassist.security.StaffSessionManager
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecurityVerificationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        StaffSessionManager.endSession()
    }

    @After
    fun tearDown() {
        StaffSessionManager.endSession()
    }

    @Test
    fun appLaunchesToHomeWithoutStaffSession() {
        composeTestRule.onNodeWithText("Dashboard").assertIsDisplayed()
    }
}
