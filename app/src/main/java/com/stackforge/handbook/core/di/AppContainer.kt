package com.stackforge.handbook.core.di

import android.content.Context
import com.stackforge.handbook.core.common.DefaultDispatcherProvider
import com.stackforge.handbook.core.common.DispatcherProvider
import com.stackforge.handbook.data.preferences.DataStorePreferencesRepository
import com.stackforge.handbook.domain.repository.PreferencesRepository

/**
 * Application-scoped dependency graph contract for manual dependency injection.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val preferencesRepository: PreferencesRepository
}

/**
 * Default production [AppContainer] instantiating application-scoped singletons lazily.
 */
class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }
}
