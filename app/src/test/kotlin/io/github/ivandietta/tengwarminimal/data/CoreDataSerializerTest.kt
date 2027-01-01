package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.CorruptionException
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CoreDataSerializerTest {
    @Test
    fun readFrom_whatWriteToWrote_isTheSameData() = runTest {
        val data = CoreData(hasSwipedUpForApps = true)
        val output = ByteArrayOutputStream()

        CoreDataSerializer.writeTo(data, output)

        assertEquals(data, CoreDataSerializer.readFrom(output.toByteArray().inputStream()))
    }

    @Test
    fun readFrom_propertyNotStoredYet_isItsDefault() = runTest {
        assertEquals(CoreData(), read("{}"))
    }

    @Test
    fun readFrom_propertyOfALaterVersion_isIgnored() = runTest {
        val data = read("""{"hasSwipedUpForApps":true,"addedLater":[1,2]}""")

        assertEquals(CoreData(hasSwipedUpForApps = true), data)
    }

    @Test
    fun readFrom_notJson_isCorrupt() {
        assertThrows(CorruptionException::class.java) { runTest { read("not JSON") } }
    }

    @Test
    fun readFrom_emptyFile_isCorrupt() {
        assertThrows(CorruptionException::class.java) { runTest { read("") } }
    }

    private suspend fun read(json: String): CoreData =
        CoreDataSerializer.readFrom(json.byteInputStream())
}
