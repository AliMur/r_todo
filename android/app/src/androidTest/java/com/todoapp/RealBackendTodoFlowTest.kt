package com.todoapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.todoapp.ui.TodoListScreenTags
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.UUID
import java.util.concurrent.TimeUnit

class RealBackendTodoFlowTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()
    private val jsonMediaType = "application/json".toMediaType()

    @Before
    fun resetBackend() {
        deleteAllTodos()
    }

    @After
    fun cleanupBackend() {
        deleteAllTodos()
    }

    @Test
    fun appLoadsAndMutatesTodosAgainstRealBackend() {
        val seededTitle = "Seeded todo ${UUID.randomUUID()}"
        val addedTitle = "Added from UI ${UUID.randomUUID()}"
        val seededTodo = createTodo(seededTitle)

        composeTestRule.runOnUiThread {
            composeTestRule.activity.reloadTodos()
        }

        composeTestRule.waitUntilExistsWithText(seededTitle)
        composeTestRule.onNodeWithText(seededTitle).assertIsDisplayed()

        composeTestRule.onNodeWithTag(TodoListScreenTags.AddTodoFab).performClick()
        composeTestRule.onNodeWithTag(TodoListScreenTags.AddTodoInput).performTextInput(addedTitle)
        composeTestRule.onNodeWithTag(TodoListScreenTags.ConfirmAddButton).performClick()

        composeTestRule.waitUntilExistsWithText(addedTitle)
        composeTestRule.onNodeWithText(addedTitle).assertIsDisplayed()
        waitUntilBackendContainsTitle(addedTitle)

        composeTestRule.onNodeWithTag(TodoListScreenTags.toggleTodo(seededTodo.id)).performClick()
        composeTestRule.onNodeWithTag(TodoListScreenTags.toggleTodo(seededTodo.id)).assertIsOn()
        waitUntilBackendTodoCompleted(seededTodo.id, expectedCompleted = true)

        composeTestRule.onNodeWithTag(TodoListScreenTags.deleteTodo(seededTodo.id)).performClick()
        waitUntilBackendTodoMissing(seededTodo.id)
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitUntilExistsWithText(addedTitle)
        composeTestRule.waitUntilTagDoesNotExist(TodoListScreenTags.deleteTodo(seededTodo.id))
    }

    private fun deleteAllTodos() {
        val request = Request.Builder()
            .url("$backendBaseUrl/api/testing/todos")
            .delete()
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Failed to reset backend: HTTP ${response.code}" }
        }
    }

    private fun createTodo(title: String): BackendTodo {
        val request = Request.Builder()
            .url("$backendBaseUrl/api/todos")
            .post("""{"title":"$title"}""".toRequestBody(jsonMediaType))
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Failed to create todo: HTTP ${response.code}" }
            val body = checkNotNull(response.body?.string()) { "Empty create response body" }
            return checkNotNull(gson.fromJson(body, CreateTodoResponse::class.java).todo) {
                "Missing todo in create response"
            }
        }
    }

    private fun getTodos(): List<BackendTodo> {
        val request = Request.Builder()
            .url("$backendBaseUrl/api/todos")
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Failed to fetch todos: HTTP ${response.code}" }
            val body = checkNotNull(response.body?.string()) { "Empty todos response body" }
            return gson.fromJson(body, TodosResponse::class.java).todos.orEmpty()
        }
    }

    private fun waitUntilBackendContainsTitle(title: String) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            getTodos().any { it.title == title }
        }
    }

    private fun waitUntilBackendTodoCompleted(id: Int, expectedCompleted: Boolean) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            getTodos().firstOrNull { it.id == id }?.isCompleted == expectedCompleted
        }
    }

    private fun waitUntilBackendTodoMissing(id: Int) {
        composeTestRule.waitUntil(timeoutMillis = 10_000) {
            getTodos().none { it.id == id }
        }
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.waitUntilExistsWithText(text: String) {
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.waitUntilTagDoesNotExist(tag: String) {
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()
        }
    }

    companion object {
        private const val backendBaseUrl = "http://10.0.2.2:3001"
    }
}

private data class TodosResponse(
    val todos: List<BackendTodo>?
)

private data class CreateTodoResponse(
    val todo: BackendTodo?
)

private data class BackendTodo(
    val id: Int,
    val title: String,
    val completed: Int,
    @SerializedName("created_at") val createdAt: String
) {
    val isCompleted: Boolean
        get() = completed != 0
}
