package com.todoapp

data class TodoItem(
    val id: Int,
    val title: String,
    val completed: Boolean,
    val createdAt: String
) {
    companion object {
        fun fromJson(json: Map<String, Any>): TodoItem {
            return TodoItem(
                id = (json["id"] as? Number)?.toInt() ?: 0,
                title = json["title"] as? String ?: "",
                completed = (json["completed"] as? Number)?.toInt() == 1,
                createdAt = json["created_at"] as? String ?: ""
            )
        }
    }
}