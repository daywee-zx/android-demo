package dev.daywee.demo.data

import retrofit2.http.GET
import retrofit2.http.Path

interface PostApi {

    @GET("posts/{id}")
    suspend fun getPost(
        @Path("id") id: Int
    ): Post
}