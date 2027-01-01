package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.DataStore
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.retryWhen

/**
 * The core's data. A disk that can't be read or written never takes the launcher down: the data
 * reads as its default until it can be read, and a change that can't be stored is lost.
 */
class CoreDataRepository @Inject constructor(private val dataStore: DataStore<CoreData>) {
    val data: Flow<CoreData> = dataStore.data.retryWhen { exception, _ ->
        val canRetry = exception is IOException
        if (canRetry) {
            emit(CoreData())
            delay(RETRY_MILLIS)
        }
        canRetry
    }

    suspend fun update(transform: (CoreData) -> CoreData) {
        try {
            dataStore.updateData { transform(it) }
        } catch (_: IOException) {
            // Lost, as the class says.
        }
    }
}

/** How long to wait before reading the data again, when the disk can't be read. */
private const val RETRY_MILLIS = 5_000L
