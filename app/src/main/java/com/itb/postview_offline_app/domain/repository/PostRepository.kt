package com.itb.postview_offline_app.domain.repository

import com.itb.postview_offline_app.domain.model.Post
import kotlinx.coroutines.flow.Flow


interface PostRepository {

    fun getPosts(): Flow<List<Post>>

    fun getPostById(id: Int): Flow<Post?>


    suspend fun refreshPosts()

    suspend fun refreshPostById(id: Int)

}


