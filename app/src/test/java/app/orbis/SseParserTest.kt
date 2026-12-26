package app.orbis

import app.orbis.data.network.SseParser
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.StringReader

class SseParserTest {
    @Test
    fun parsesEventsAndIgnoresComments() {
        val raw = ": keep-alive\n\ndata: {\"a\":1}\n\ndata: [DONE]\n\n"
        val out = mutableListOf<String>()
        SseParser.readEvents(StringReader(raw).buffered()) { out.add(it) }
        assertEquals(listOf("{\"a\":1}", "[DONE]"), out)
    }
}
