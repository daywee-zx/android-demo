package dev.daywee.demo.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.daywee.demo.data.PostFetcher
import dev.daywee.demo.data.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.coroutines.cancellation.CancellationException

class PostViewModel: ViewModel() {
    private val _state: MutableStateFlow<PostUiState> =
        MutableStateFlow(PostUiState())

    private val fetcher = PostFetcher(RetrofitClient.postApi)

    private val semaphore = Semaphore(10)

    val state: StateFlow<PostUiState> = _state.asStateFlow()

    private suspend fun fetchAndSavePost(id: Int) {
        try {
            val post = fetcher.fetchPost(id)
            _state.update { current ->
                current.copy(
                    posts = current.posts + post
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _state.update { current ->
                current.copy(
                    failed = current.failed + FailedRequest(id, e.message?: "Unknown Error"),
                    failedCount = current.failedCount + 1
                )
            }
        }
        _state.update { current ->
            current.copy(
                completedCount = current.completedCount + 1
            )
        }
    }

    private suspend fun loadPosts(ids: List<Int>) = coroutineScope {
        ids.map { id ->
            async {
                semaphore.withPermit {
                    fetchAndSavePost(id)
                }
            }
        }.awaitAll()
    }

    private fun flush() {
        _state.update {
            PostUiState()
        }
    }

    private fun startLoading() {
        _state.update { current ->
            current.copy(
                isLoading = true
            )
        }
    }
    private fun stopLoading() {
        _state.update { current ->
            current.copy(
                isLoading = false
            )
        }
    }

    fun loadHundred() {
        if (_state.value.isLoading) return

        flush()

        val total = 100

        viewModelScope.launch {
            startLoading()

            _state.update { current ->
                current.copy(
                    totalCount = current.totalCount + total
                )
            }

            try {
                loadPosts((1..total).toList())
            } finally {
                stopLoading()
            }
        }
    }

    fun retryFailed() {
        val failed = _state.value.failed.map { req ->
            req.id
        }

        if (_state.value.isLoading || failed.isEmpty()) return

        _state.update { current ->
            current.copy(
                failed = emptyList(),
                failedCount = 0,
                completedCount = current.completedCount - failed.size
            )
        }

        viewModelScope.launch {
            startLoading()
            try {
                loadPosts(failed)
            } finally {
                stopLoading()
            }
        }
    }
}