package io.github.ivandietta.tengwarminimal.data

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.json.Json

/** Reads and writes [CoreData] as JSON. */
internal object CoreDataSerializer : Serializer<CoreData> {
    // A property that a later version of the app stored doesn't make the rest unreadable.
    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue: CoreData = CoreData()

    override suspend fun readFrom(input: InputStream): CoreData = try {
        json.decodeFromString(CoreData.serializer(), input.readBytes().decodeToString())
    } catch (exception: IllegalArgumentException) {
        // What the JSON decoder throws, SerializationException included.
        throw CorruptionException("Can't read the core's data", exception)
    }

    override suspend fun writeTo(t: CoreData, output: OutputStream) {
        output.write(json.encodeToString(CoreData.serializer(), t).encodeToByteArray())
    }
}
