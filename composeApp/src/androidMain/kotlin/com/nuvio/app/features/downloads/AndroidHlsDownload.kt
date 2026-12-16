package com.nuvio.app.features.downloads

import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicReference
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

internal suspend fun transferHlsDownload(
    item: DownloadItem,
    directory: File,
    client: OkHttpClient = downloadHttpClient,
    onProgress: (downloadedBytes: Long, totalBytes: Long?) -> Unit,
): File = coroutineScope {
    val activeCall = AtomicReference<Call?>()
    val transfer = async(Dispatchers.IO) {
        try {
            check(directory.isDirectory || directory.mkdirs()) { "Cannot create downloads directory" }
            val partial = File(directory, "${item.fileName}.part")
            FileOutputStream(partial, false).use { output ->
                downloadHlsToFile(
                    sourceUrl = item.sourceUrl,
                    httpGet = { url, range ->
                        val call = client.newCall(hlsRequest(url, item.sourceHeaders, range))
                        activeCall.set(call)
                        ensureActive()
                        call.execute().use { response ->
                            if (!response.isSuccessful) throw DownloadHttpException(response.code)
                            HlsHttpResult(
                                status = response.code,
                                body = response.body.bytes(),
                                finalUrl = response.request.url.toString(),
                            )
                        }
                    },
                    appendBytes = output::write,
                    decryptAes128Cbc = ::decryptAes128Cbc,
                    onProgress = onProgress,
                    ensureActive = { ensureActive() },
                )
                output.fd.sync()
            }
            partial
        } catch (error: Exception) {
            ensureActive()
            throw error
        }
    }
    try {
        transfer.await()
    } finally {
        activeCall.get()?.cancel()
    }
}

private fun hlsRequest(url: String, headers: Map<String, String>, range: HlsByteRange?): Request =
    Request.Builder().url(url).apply {
        headers.forEach { (key, value) ->
            if (!key.equals("Range", true)) header(key, value)
        }
        range?.let { header("Range", "bytes=${it.offset}-${it.offset + it.length - 1}") }
    }.build()

private fun decryptAes128Cbc(data: ByteArray, key: ByteArray, iv: ByteArray): ByteArray {
    if (data.isEmpty()) return data
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv))
    return cipher.doFinal(data)
}
