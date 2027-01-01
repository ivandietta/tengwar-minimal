package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CoreDataRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "core.json") }

    @Test
    fun data_nothingStored_isTheDefault() = runTest {
        withRepository { assertEquals(CoreData(), it.data.first()) }
    }

    @Test
    fun update_afterARestart_isStillThere() = runTest {
        withRepository { it.update { data -> data.copy(hasSwipedUpForApps = true) } }

        withRepository { assertEquals(CoreData(hasSwipedUpForApps = true), it.data.first()) }
    }

    @Test
    fun data_corruptFile_isTheDefaultAndCanBeStoredAgain() = runTest {
        file.writeText("not JSON")

        withRepository {
            assertEquals(CoreData(), it.data.first())
            it.update { data -> data.copy(hasSwipedUpForApps = true) }
            assertEquals(CoreData(hasSwipedUpForApps = true), it.data.first())
        }
    }

    @Test
    fun data_diskThatCanNotBeRead_isTheDefault() = runTest {
        assertEquals(CoreData(), CoreDataRepository(BrokenDataStore).data.first())
    }

    @Test
    fun data_fileThatCanBeReadAgain_isWhatItHolds() = runTest {
        // A folder in the place of the file can't be read.
        file.mkdir()

        withRepository {
            val data = it.data
                .onEach {
                    file.delete()
                    file.writeText("""{"hasSwipedUpForApps":true}""")
                }
                .take(2)
                .toList()

            assertEquals(listOf(CoreData(), CoreData(hasSwipedUpForApps = true)), data)
        }
    }

    @Test
    fun update_diskThatCanNotBeWritten_isLostWithoutAnError() = runTest {
        CoreDataRepository(BrokenDataStore).update { it.copy(hasSwipedUpForApps = true) }
    }

    /**
     * Runs [block] with a repository of its own over the same [file], and closes it, as the end of
     * the process would.
     */
    private suspend fun TestScope.withRepository(block: suspend (CoreDataRepository) -> Unit) {
        val job = Job()
        val dataStore = DataStoreFactory.create(
            serializer = CoreDataSerializer,
            corruptionHandler = ReplaceFileCorruptionHandler { CoreData() },
            scope = CoroutineScope(backgroundScope.coroutineContext + job),
            produceFile = { file },
        )
        block(CoreDataRepository(dataStore))
        job.cancelAndJoin()
    }

    private object BrokenDataStore : DataStore<CoreData> {
        override val data: Flow<CoreData> = flow { throw IOException("Can't read") }

        override suspend fun updateData(transform: suspend (t: CoreData) -> CoreData): CoreData =
            throw IOException("Can't write")
    }
}
