package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal actual object SubtitleFontStorage {
    private val directory = File(
        System.getProperty("user.home"),
        "Library/Application Support/Nuvio/subtitle-fonts",
    )

    actual fun defaultFamily(): FontFamily = FontFamily.SansSerif

    private fun file(name: String): File {
        require(name == "fonts.json" || name.matches(Regex("custom-[a-f0-9-]{36}")))
        return directory.resolve(name)
    }

    actual fun read(name: String): ByteArray? = file(name)
        .takeIf { it.isFile && it.length() <= MaxSubtitleFontBytes }
        ?.readBytes()

    actual fun write(name: String, bytes: ByteArray) {
        val target = file(name)
        directory.mkdirs()
        val temporary = File(target.path + ".tmp")
        temporary.writeBytes(bytes)
        Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }

    actual fun remove(name: String) {
        file(name).delete()
    }

    actual fun fontFamily(id: String): FontFamily? =
        read(id)?.let { bytes -> FontFamily(Font(identity = id, data = bytes)) }

    actual fun lineHeightEm(id: String): Float? = when (id) {
        "default", "serif", "mono", "sans" -> null
        else -> read(id)?.let(::subtitleFontLineHeightEm)
    }
}

@Composable
internal actual fun rememberSubtitleFontImporter(onResult: (Result<SubtitleFont>) -> Unit): () -> Unit {
    val scope = rememberCoroutineScope()
    val latestResult = rememberUpdatedState(onResult)
    return {
        val dialog = FileDialog(null as Frame?, "", FileDialog.LOAD).apply { isVisible = true }
        val selected = dialog.file?.let { File(dialog.directory, it) }
        if (selected != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        require(selected.length() <= MaxSubtitleFontBytes)
                        SubtitleFonts.import(selected.name, selected.readBytes())
                    }
                }
                latestResult.value(result)
            }
        }
    }
}
