package app.zyx.music.playback.resolvers

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import app.zyx.music.flaccore.streaming.FlacStreamRegistry
import app.zyx.music.flaccore.model.TrackQuery
import org.junit.Assert.assertNull
import org.junit.Test

class StreamSourceRegistryTimeoutTest {

    @Test
    fun `registry returns null when qbdlx times out`() = runBlocking {
        val registry = FlacStreamRegistry(
            qbdlx = { _, _ -> 
                delay(40_000) // FlacStreamRegistry has 35s timeout
                null 
            }
        ).apply { timeoutMs = 100L }

        val query = TrackQuery(artist = "A", title = "T", durationMs = 1000L)
        val result = registry.resolve(query, 7)

        assertNull(result)
    }
}
