package com.todoapp.api

import com.todoapp.TodoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

const val BASE_URL = "http://10.0.2.2:3001/" // Android emulator localhost

class TodoApiService {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(TodoApi::class.java)

    suspend fun getAllTodos(): Result<List<TodoItem>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getAllTodos()
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    val todos = body.todos?.map { TodoItem.fromJson(it) } ?: emptyList()
                    Result.success(todos)
                } ?: Result.success(emptyList())
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addTodo(title: String): Result<TodoItem> = withContext(Dispatchers.IO) {
        try {
            val response = api.addTodo(CreateTodoRequest(title))
            if (response.isSuccessful) {
                response.body()?.let { body ->
                    body.todo?.let { todoJson ->
                        val todo = TodoItem.fromJson(todoJson)
                        Result.success(todo)
                    } ?: Result.failure(Exception("No todo returned"))
                } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleTodo(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.toggleTodo(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTodo(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = api.deleteTodo(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

interface TodoApi {
    @GET("api/todos")
    suspend fun getAllTodos(): retrofit2.Response<TodosResponse>

    @POST("api/todos")
    suspend fun addTodo(@Body request: CreateTodoRequest): retrofit2.Response<TodoResponse>

    @PATCH("api/todos/{id}/complete")
    suspend fun toggleTodo(@Path("id") id: Int): retrofit2.Response<SuccessResponse>

    @DELETE("api/todos/{id}")
    suspend fun deleteTodo(@Path("id") id: Int): retrofit2.Response<SuccessResponse>
}

data class TodosResponse(
    val todos: List<Map<String, Any>>?
)

data class TodoResponse(
    val todo: Map<String, Any>?
)

data class SuccessResponse(
    val success: Boolean?
)

data class CreateTodoRequest(
    val title: String
)
