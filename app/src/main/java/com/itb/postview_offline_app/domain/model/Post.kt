package com.itb.postview_offline_app.domain.model


data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)
