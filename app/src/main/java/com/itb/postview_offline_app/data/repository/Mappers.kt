package com.itb.postview_offline_app.data.repository

import com.itb.postview_offline_app.data.local.PostEntity
import com.itb.postview_offline_app.data.remote.dto.PostDto
import com.itb.postview_offline_app.domain.model.Post


fun PostDto.toEntity(): PostEntity {
    return PostEntity(
        id = this.id,
        usrId = this.userId,
        title = this.title,
        body = this.body
    )
}

fun PostEntity.toDomain(): Post {
    return Post(
        id = this.id,
        userId = this.usrId,
        title = this.title,
        body = this.body
    )
}
fun List<PostEntity>.toDomain(): List<Post> {
    return this.map { it.toDomain() }
}