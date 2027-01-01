package io.github.ivandietta.tengwarminimal.core.platform.apps

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Provides the device's [InstalledApps], one for the whole process. */
@Module
@InstallIn(SingletonComponent::class)
internal object AppsModule {
    @Provides
    @Singleton
    fun provideInstalledApps(@ApplicationContext context: Context): InstalledApps =
        AndroidInstalledApps(context, CoroutineScope(SupervisorJob() + Dispatchers.IO))
}
