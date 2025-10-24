package com.itb.postview_offline_app.data.remote

import com.itb.postview_offline_app.data.remote.dto.PostDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get


class ServiceAgent(private val client: HttpClient) {

    companion object {
        private const val BASE_URL = "https://jsonplaceholder.typicode.com"

    }

    suspend fun getPosts(): List<PostDto> {
        return client.get("$BASE_URL/posts").body()
    }

    suspend fun getPostById(id: Int): PostDto {
        return client.get("$BASE_URL/posts/$id").body()
    }


}
