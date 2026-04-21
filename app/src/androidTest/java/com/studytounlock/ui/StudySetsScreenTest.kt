package com.studytounlock.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class StudySetsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun descriptionImeDoneClearsFocus() {
        composeRule.setContent {
            var title by mutableStateOf("")
            var description by mutableStateOf("")

            StudySetCreationCard(
                title = title,
                description = description,
                onTitleChange = { title = it },
                onDescriptionChange = { description = it },
                onCreateSet = {},
            )
        }

        composeRule.onAllNodes(hasSetTextAction())[1].assertIsDisplayed()

        val descriptionField = composeRule.onAllNodes(hasSetTextAction())[1]
        descriptionField.performClick()
        descriptionField.performTextInput("test")
        descriptionField.performImeAction()

        descriptionField.assertIsNotFocused()
    }
}
