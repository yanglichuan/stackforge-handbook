package com.stackforge.handbook

import android.app.Application
import com.stackforge.handbook.core.di.AppContainer
import com.stackforge.handbook.core.di.DefaultAppContainer

/**
 * Application entry point owning the singleton [AppContainer].
 */
class MainApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
