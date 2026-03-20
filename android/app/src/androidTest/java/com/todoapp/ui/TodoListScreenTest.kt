package com.todoapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.todoapp.TodoItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TodoListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyStateIsShownWhenNoTodosExist() {
        composeTestRule.setContent {
            TodoListScreen(
                todos = emptyList(),
                onAddTodo = {},
                onToggleTodo = {},
                onDeleteTodo = {}
            )
        }

        composeTestRule.onNodeWithText("No todos yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tap + to add your first todo").assertIsDisplayed()
    }

    @Test
    fun addDialogSubmitsEnteredTitle() {
        var addedTitle = ""

        composeTestRule.setContent {
            TodoListScreen(
                todos = emptyList(),
                onAddTodo = { addedTitle = it },
                onToggleTodo = {},
                onDeleteTodo = {}
            )
        }

        composeTestRule.onNodeWithTag(TodoListScreenTags.AddTodoFab).performClick()
        composeTestRule.onNodeWithTag(TodoListScreenTags.AddTodoInput).performTextInput("Write UI test")
        composeTestRule.onNodeWithTag(TodoListScreenTags.ConfirmAddButton).performClick()

        assertEquals("Write UI test", addedTitle)
    }

    @Test
    fun todoActionsInvokeCallbacks() {
        var toggledId = -1
        var deletedId = -1
        val todo = TodoItem(
            id = 42,
            title = "Ship instrumentation tests",
            completed = false,
            createdAt = "2026-03-19T00:00:00Z"
        )

        composeTestRule.setContent {
            TodoListScreen(
                todos = listOf(todo),
                onAddTodo = {},
                onToggleTodo = { toggledId = it },
                onDeleteTodo = { deletedId = it }
            )
        }

        composeTestRule.onNodeWithText(todo.title).assertIsDisplayed()
        composeTestRule.onNodeWithTag(TodoListScreenTags.toggleTodo(todo.id)).performClick()
        composeTestRule.onNodeWithTag(TodoListScreenTags.deleteTodo(todo.id)).performClick()

        assertEquals(todo.id, toggledId)
        assertEquals(todo.id, deletedId)
    }
}
