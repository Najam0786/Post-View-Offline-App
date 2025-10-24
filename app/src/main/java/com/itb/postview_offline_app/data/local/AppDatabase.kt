package com.itb.postview_offline_app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase


@Database(
    entities = [PostEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase(){

    abstract fun postDao(): PostDao
}
