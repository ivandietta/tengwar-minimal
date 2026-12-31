package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.DataStore
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

/**
 * The core's data. A disk that can't be read or written never takes the launcher down: the data
 * then reads as its default, and a change that can't be stored is lost.
 */
class CoreDataRepository @Inject constructor(private val dataStore: DataStore<CoreData>) {
    val data: Flow<CoreData> = dataStore.data.catch { exception ->
        if (exception !is IOException) throw exception
        emit(CoreData())
    }

    suspend fun update(transform: (CoreData) -> CoreData) {
        try {
            dataStore.updateData { transform(it) }
        } catch (_: IOException) {
            // Lost, as the class says.
        }
    }
}
