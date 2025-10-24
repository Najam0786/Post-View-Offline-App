package com.itb.postview_offline_app

import android.app.Application
import com.itb.postview_offline_app.di.appModule
import com.itb.postview_offline_app.di.dataModule
import com.itb.postview_offline_app.di.domainModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class PostViewerApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@PostViewerApp)
            modules(appModule, dataModule, domainModule)
        }

    }
}