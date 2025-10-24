package com.itb.postview_offline_app.data.repository

import com.itb.postview_offline_app.data.local.PostDao
import com.itb.postview_offline_app.data.remote.ServiceAgent
import com.itb.postview_offline_app.domain.model.Post
import com.itb.postview_offline_app.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class PostRepositoryImpl (

    private val dao: PostDao,
    private val service: ServiceAgent

): PostRepository {

    override fun getPosts(): Flow<List<Post>> {
        return dao.getAll().map { entities ->
            entities.toDomain()
        }
    }
    override fun getPostById(id: Int): Flow<Post?> {
        return dao.getById(id).map {entity ->
            entity?.toDomain()
        }
    }

    override suspend fun refreshPosts() {
        try {
            val remotePosts = service.getPosts()
            val entities = remotePosts.map {it.toEntity()}
            dao.upsertAll(entities)
        }catch (e: Exception){
            println("Error refreshing posts: ${e.message}")
        }

    }
    override suspend fun refreshPostById(id: Int) {

        try{
            val remotePost = service.getPostById(id)
            dao.upsertAll(listOf(remotePost.toEntity()))
        }catch (e: IOException){
            println(" Network error refreshing post $id: ${e.message}")

        }catch (e: Exception){
            println("Error refreshing post $id: ${e.message}")
        }
    }
}
