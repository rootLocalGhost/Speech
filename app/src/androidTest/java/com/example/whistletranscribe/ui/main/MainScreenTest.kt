package com.example.whistletranscribe.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [com.example.whistletranscribe.ui.main.MainScreen]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent { MainScreen() }
  }

  @Test
  fun appTitle_exists() {
    composeTestRule.onNodeWithText("Speech").assertExists()
  }

  @Test
  fun navigationTabs_exist() {
    composeTestRule.onNodeWithText("Transcribe").assertExists()
    composeTestRule.onNodeWithText("History").assertExists()
    composeTestRule.onNodeWithText("Settings").assertExists()
  }
}
