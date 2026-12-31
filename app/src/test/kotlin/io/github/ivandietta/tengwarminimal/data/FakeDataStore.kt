package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.updateAndGet

/** A [DataStore] for tests that keeps its data in memory. */
class FakeDataStore<T>(initialData: T) : DataStore<T> {
    override val data = MutableStateFlow(initialData)

    override suspend fun updateData(transform: suspend (t: T) -> T): T =
        data.updateAndGet { transform(it) }
}
