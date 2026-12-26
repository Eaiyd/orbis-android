package app.orbis.data.network

import java.io.BufferedReader

object SseParser {
    /**
     * Reads Server-Sent Events lines, ignoring SSE comments (':' prefix)
     * and emitting each non-empty `data:` payload.
     */
    fun readEvents(reader: BufferedReader, onData: (String) -> Unit) {
        val buffer = StringBuilder()
        while (true) {
            val line = reader.readLine() ?: break
            if (line.startsWith(":")) continue
            if (line.isEmpty()) {
                if (buffer.isNotEmpty()) {
                    onData(buffer.toString().trim())
                    buffer.clear()
                }
                continue
            }
            if (line.startsWith("data:")) {
                val payload = line.removePrefix("data:").trimStart()
                if (buffer.isNotEmpty()) buffer.append('\n')
                buffer.append(payload)
            }
        }
        if (buffer.isNotEmpty()) {
            onData(buffer.toString().trim())
        }
    }
}
