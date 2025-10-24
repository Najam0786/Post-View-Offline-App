package com.itb.postview_offline_app.di

import com.itb.postview_offline_app.data.repository.PostRepositoryImpl
import com.itb.postview_offline_app.domain.repository.PostRepository
import org.koin.dsl.module

val domainModule = module {


    single<PostRepository> {
        PostRepositoryImpl(
            get(),
            get()
        )
    }

    }
