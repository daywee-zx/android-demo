package dev.daywee.demo.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.Color
import dev.daywee.demo.data.Post

@Composable
fun PostsScreen(
    viewModel: PostViewModel
) {
    val color = if (isSystemInDarkTheme()) Color.White else Color.Black
    val state = viewModel.state.collectAsState()

    var selectedPost by remember {
        mutableStateOf<Post?>(null)
    }
    var checkFailed by remember {
        mutableStateOf(false)
    }

    BackHandler(enabled = (selectedPost != null || checkFailed)) {
        selectedPost = null
        checkFailed = false
    }

    if (checkFailed) {
        Column(modifier = Modifier
            .padding(
                horizontal = 8.dp
            )
            .statusBarsPadding()) {
            LazyColumn() {
                items(state.value.failed.sortedBy { req -> req.id }) { req ->
                    Text("Post #${req.id}: ${req.msg}")
                }
            }
            Button(
                onClick = {
                    selectedPost = null
                    checkFailed = false
                }
            ) {
                Text("Back")
            }
        }

        return
    }

    if (selectedPost != null) {
        Column(modifier = Modifier
            .padding(
                horizontal = 8.dp
            )
            .statusBarsPadding()) {
            Text(text = selectedPost!!.title, color = color)
            Text(text = selectedPost!!.body, color = color)

            Button(
                onClick = {
                    selectedPost = null
                    checkFailed = false
                }
            ) {
                Text("Back")
            }
        }
        return
    }

    Column(modifier = Modifier
        .padding(
            horizontal = 8.dp
        )
        .statusBarsPadding()
    ) {
        Row() {
            Button(
                enabled = !state.value.isLoading,
                onClick = {
                    viewModel.loadHundred()
                }
            ) {
                Text("Load 100 posts")
            }
            Button(
                enabled = !state.value.isLoading && (state.value.failedCount > 0),
                onClick = {
                    viewModel.retryFailed()
                }
            ) {
                Text("Retry failed")
            }
        }

        Text(
            text = "Progress: ${state.value.completedCount}/${state.value.totalCount}",
            color = color
        )
        Text(
            text = "Total requests: ${state.value.totalCount}\nSuccessful: ${state.value.posts.size}",
            color = color
        )

        if (state.value.isLoading) {
            CircularProgressIndicator()
        }
        if (state.value.failed.isNotEmpty()) {
            Card(modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 16.dp,
                    horizontal = 8.dp
                )
                .clickable {
                    checkFailed = true
                    selectedPost = null
                }) {
                Text(text = "Failed requests: ${state.value.failed.size}", color = color)
                Text(text = "More...", color = color)
            }
        }

        LazyColumn {
            items(state.value.posts.sortedBy { post -> post.id }) { post ->
                Card (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable {
                            checkFailed = false
                            selectedPost = post
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(text = post.title, color = color)
                        Text(text = "Post #${post.id}", color = color)
                    }
                }
            }
        }
    }
}
