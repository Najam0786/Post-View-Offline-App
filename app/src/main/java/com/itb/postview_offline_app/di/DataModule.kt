package com.itb.postview_offline_app.di

import androidx.room.Room
import com.itb.postview_offline_app.data.local.AppDatabase
import com.itb.postview_offline_app.data.remote.ServiceAgent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val dataModule = module {

    single {
        Room.databaseBuilder(
            androidApplication(),
            AppDatabase::class.java,
            "posts_database"
        ).fallbackToDestructiveMigration().build()

    }
    single { get<AppDatabase>().postDao() }


    single {

        HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
            install(Logging) {
                level = LogLevel.ALL
            }
        }
    }
    single { ServiceAgent(get()) }

}