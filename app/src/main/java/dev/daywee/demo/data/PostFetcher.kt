package dev.daywee.demo.data

class PostFetcher (
    private val api: PostApi
) {
    suspend fun fetchPost(id: Int): Post {
        val post = api.getPost(id)
        return post
    }
}