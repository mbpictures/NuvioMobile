package com.nuvio.app.features.audiosync

import java.util.Locale

private val languageCodesByName: Map<String, String> by lazy {
    Locale.getISOLanguages().associate { code ->
        val locale = Locale.forLanguageTag(code)
        locale.getDisplayLanguage(Locale.ENGLISH).lowercase() to
            runCatching { locale.isO3Language }.getOrDefault(code)
    }
}

internal actual fun ensureAudioSyncInitialized() = Unit

internal actual fun startAudioSyncThread(name: String, body: () -> Unit) {
    Thread(body, name).apply {
        isDaemon = true
        priority = Thread.MIN_PRIORITY
        start()
    }
}

internal actual fun audioSyncIso3Language(value: String, code: String): String? {
    if (code.length == 2 || code.length == 3) {
        val iso3 = runCatching { Locale.forLanguageTag(code).isO3Language }.getOrNull()
        if (!iso3.isNullOrEmpty()) return iso3
    }
    val name = value.substringBefore('(').trim()
    return languageCodesByName[name]
        ?: languageCodesByName.entries.firstOrNull { it.key.length >= 4 && name.startsWith(it.key) }?.value
}
