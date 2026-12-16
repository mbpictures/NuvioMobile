package com.nuvio.app.features.autosync

import java.io.InputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.time.Duration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private val containerIndexHttpClient: HttpClient by lazy { autoSyncHttpClient(Duration.ofSeconds(3)) }
private val subtitleHttpClient: HttpClient by lazy { autoSyncHttpClient(Duration.ofSeconds(30)) }

private fun autoSyncHttpClient(connectTimeout: Duration): HttpClient =
    HttpClient.newBuilder()
        .connectTimeout(connectTimeout)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

internal actual suspend fun <T> autoSyncHttpGet(
    url: String,
    headers: Map<String, String>,
    kind: AutoSyncHttpClientKind,
    timeoutMs: Long?,
    block: suspend (AutoSyncHttpResponse) -> T,
): T {
    val client = when (kind) {
        AutoSyncHttpClientKind.CONTAINER_INDEX -> containerIndexHttpClient
        AutoSyncHttpClientKind.SUBTITLE -> subtitleHttpClient
    }
    val callTimeoutMs = timeoutMs ?: if (kind == AutoSyncHttpClientKind.CONTAINER_INDEX) 5_000L else 60_000L
    val request = HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofMillis(callTimeoutMs))
    headers.forEach { (name, value) -> request.setHeader(name, value) }
    return withTimeout(callTimeoutMs) {
        val response = client.sendAsync(request.build(), HttpResponse.BodyHandlers.ofInputStream()).await()
        withContext(Dispatchers.IO) {
            response.body().use { stream -> block(response.toAutoSyncResponse(stream)) }
        }
    }
}

private fun HttpResponse<InputStream>.toAutoSyncResponse(stream: InputStream) = AutoSyncHttpResponse(
    status = statusCode(),
    statusText = "",
    finalUrl = uri().toString(),
    headers = headers().map().entries.associate { (name, values) -> name.lowercase() to values.joinToString(",") },
    body = object : AutoSyncHttpBody {
        override suspend fun read(buffer: ByteArray, offset: Int, length: Int): Int =
            stream.read(buffer, offset, length)
    },
)

internal actual fun autoSyncIsCharsetSupported(charsetName: String): Boolean =
    runCatching { Charset.isSupported(charsetName) }.getOrDefault(false)

internal actual fun autoSyncDecodeBytes(
    bytes: ByteArray,
    offset: Int,
    length: Int,
    charsetName: String,
    strict: Boolean,
): String? {
    val charset = runCatching { Charset.forName(charsetName) }.getOrNull() ?: return null
    if (!strict) return String(bytes, offset, length, charset)
    return runCatching {
        charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes, offset, length))
            .toString()
    }.getOrNull()
}
