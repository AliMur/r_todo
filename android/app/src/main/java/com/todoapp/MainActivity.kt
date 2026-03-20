package com.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.todoapp.ui.TodoListScreen
import com.todoapp.ui.theme.TodoAppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: TodoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TodoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TodoListScreen(
                        todos = viewModel.todos.collectAsState().value,
                        onAddTodo = { title ->
                            viewModel.addTodo(title)
                        },
                        onToggleTodo = { id ->
                            viewModel.toggleTodo(id)
                        },
                        onDeleteTodo = { id ->
                            viewModel.deleteTodo(id)
                        }
                    )
                }
            }
        }
    }

    fun reloadTodos() {
        viewModel.loadTodos()
    }
}
