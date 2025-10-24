package com.itb.postview_offline_app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "postentity")
data class PostEntity(
    @PrimaryKey val id: Int,
    val usrId: Int,
    val title: String,
    val body: String
)
