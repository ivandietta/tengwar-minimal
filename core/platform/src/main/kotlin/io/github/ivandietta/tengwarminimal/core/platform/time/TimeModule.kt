package io.github.ivandietta.tengwarminimal.core.platform.time

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Provides the device's [DeviceClock]. */
@Module
@InstallIn(SingletonComponent::class)
internal interface TimeModule {
    @Binds
    fun bindDeviceClock(clock: AndroidDeviceClock): DeviceClock
}
