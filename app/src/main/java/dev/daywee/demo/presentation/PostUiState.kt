package dev.daywee.demo.presentation

import dev.daywee.demo.data.Post

data class FailedRequest (
    val id: Int,
    val msg: String
)

data class PostUiState (
    val posts: List<Post> = emptyList(),
    val failed: List<FailedRequest> = emptyList(),
    val isLoading: Boolean = false,
    val completedCount: Int = 0,
    val failedCount: Int = 0,
    val totalCount: Int = 0
)