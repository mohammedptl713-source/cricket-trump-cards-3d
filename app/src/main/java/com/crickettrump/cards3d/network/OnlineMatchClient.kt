package com.crickettrump.cards3d.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class OnlinePacket(
    val senderId: String,
    val type: String, // HOST_INIT, GUEST_JOIN, PICK_STAT, NEXT_ROUND, REMATCH
    val format: String? = null,
    val hostDeck: List<String>? = null,
    val guestDeck: List<String>? = null,
    val stat: String? = null,
    val round: Int = 0,
    val ts: Long = System.currentTimeMillis()
)

@Serializable
private data class NtfyEnvelope(
    val id: String = "",
    val time: Long = 0L,
    val event: String = "",
    val message: String? = null
)

class OnlineMatchClient {
    private val json = Json { ignoreUnknownKeys = true }
    private val baseUrl = "https://ntfy.sh"

    private fun topicFor(roomCode: String): String =
        "ct3d-v1-${roomCode.trim().uppercase()}"

    suspend fun sendPacket(roomCode: String, packet: OnlinePacket): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/${topicFor(roomCode)}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 8000
                    doOutput = true
                    setRequestProperty("Content-Type", "text/plain; charset=utf-8")
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(json.encodeToString(packet))
                }
                val code = conn.responseCode
                conn.disconnect()
                if (code in 200..299) Result.success(Unit)
                else Result.failure(IllegalStateException("HTTP $code"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun pollPackets(roomCode: String, sinceEpochSec: Long): Result<List<OnlinePacket>> =
        withContext(Dispatchers.IO) {
            try {
                val sinceParam = if (sinceEpochSec > 0) sinceEpochSec.toString() else "all"
                val url = URL("$baseUrl/${topicFor(roomCode)}/json?poll=1&since=$sinceParam")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    return@withContext Result.failure(IllegalStateException("HTTP $code"))
                }
                val packets = mutableListOf<OnlinePacket>()
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                    reader.forEachLine { line ->
                        if (line.isNotBlank()) {
                            runCatching {
                                val env = json.decodeFromString<NtfyEnvelope>(line)
                                if (env.event == "message" && !env.message.isNullOrBlank()) {
                                    packets.add(json.decodeFromString<OnlinePacket>(env.message))
                                }
                            }
                        }
                    }
                }
                conn.disconnect()
                Result.success(packets)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
