package com.farmconnect.app

import android.app.Application
import com.farmconnect.app.di.AppContainer

class FarmConnectApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
    }
}
