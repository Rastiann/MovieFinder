package dev.mobile.tp4debut.data

import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    val userId: Int,
    val id: Int,
    val title: String,
    val completed: Boolean,
    // val completed: Boolean
)
