package com.itb.postview_offline_app.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow


@Dao
interface PostDao {

    @Upsert
    suspend fun upsertAll(posts: List<PostEntity>)

    @Query("SELECT * FROM postentity ORDER BY id ASC")
    fun getAll(): Flow<List<PostEntity>>


    @Query("SELECT * FROM postentity WHERE id = :id")
    fun getById(id: Int): Flow<PostEntity>


}