package io.github.ivandietta.tengwarminimal.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Provides the core's DataStore: only one may exist for its file. */
@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {
    @Provides
    @Singleton
    fun provideCoreDataStore(@ApplicationContext context: Context): DataStore<CoreData> =
        DataStoreFactory.create(
            serializer = CoreDataSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { CoreData() },
            produceFile = { context.dataStoreFile("core.json") },
        )
}
