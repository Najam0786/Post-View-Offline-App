package com.itb.postview_offline_app.di

import com.itb.postview_offline_app.ui.features.postdetail.PostDetailViewModel
import com.itb.postview_offline_app.ui.features.postlist.PostListViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    viewModel { PostListViewModel(get()) }
    viewModel { PostDetailViewModel(get(), get())}
}