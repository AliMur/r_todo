package com.todoapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.todoapp.api.TodoApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    data class Loading(val isLoading: Boolean) : UiState()
    data class Success(val todos: List<TodoItem>) : UiState()
    data class Error(val message: String) : UiState()
}

class TodoViewModel : ViewModel() {
    private val apiService = TodoApiService()
    private val _todos = MutableStateFlow<List<TodoItem>>(emptyList())
    val todos: StateFlow<List<TodoItem>> = _todos.asStateFlow()

    private val _uiState = MutableStateFlow<UiState>(UiState.Success(emptyList()))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadTodos()
    }

    fun loadTodos() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading(true)
            val result = apiService.getAllTodos()
            result.onSuccess { todos ->
                _todos.value = todos.sortedByDescending { it.id }
                _uiState.value = UiState.Success(todos)
            }.onFailure { error ->
                _uiState.value = UiState.Error(error.message ?: "Failed to load todos")
            }
        }
    }

    fun addTodo(title: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading(true)
            val result = apiService.addTodo(title)
            result.onSuccess { todo ->
                _todos.value = listOf(todo) + _todos.value
                _uiState.value = UiState.Success(_todos.value)
            }.onFailure { error ->
                _uiState.value = UiState.Error(error.message ?: "Failed to add todo")
            }
        }
    }

    fun toggleTodo(id: Int) {
        viewModelScope.launch {
            val result = apiService.toggleTodo(id)
            result.onSuccess {
                _todos.value = _todos.value.map { todo ->
                    if (todo.id == id) todo.copy(completed = !todo.completed)
                    else todo
                }
                _uiState.value = UiState.Success(_todos.value)
            }.onFailure { error ->
                _uiState.value = UiState.Error(error.message ?: "Failed to toggle todo")
            }
        }
    }

    fun deleteTodo(id: Int) {
        viewModelScope.launch {
            val result = apiService.deleteTodo(id)
            result.onSuccess {
                _todos.value = _todos.value.filter { it.id != id }
                _uiState.value = UiState.Success(_todos.value)
            }.onFailure { error ->
                _uiState.value = UiState.Error(error.message ?: "Failed to delete todo")
            }
        }
    }
}