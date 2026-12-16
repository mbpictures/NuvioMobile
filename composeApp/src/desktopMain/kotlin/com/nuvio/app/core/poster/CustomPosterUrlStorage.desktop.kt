package com.nuvio.app.core.poster

import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.desktop.DesktopPreferences

actual object CustomPosterUrlStorage {
    private const val preferencesName = "nuvio_custom_poster_url"
    private const val patternKey = "custom_poster_url_pattern"
    private const val enabledScreensKey = "custom_poster_enabled_screens"

    actual fun loadPattern(): String? =
        DesktopPreferences.getString(preferencesName, ProfileScopedKey.of(patternKey))

    actual fun savePattern(pattern: String?) {
        DesktopPreferences.putNullableString(
            preferencesName,
            ProfileScopedKey.of(patternKey),
            pattern?.trim()?.takeIf { it.isNotEmpty() },
        )
    }

    actual fun loadEnabledScreens(): Set<String>? =
        DesktopPreferences.getStringSet(preferencesName, ProfileScopedKey.of(enabledScreensKey))

    actual fun saveEnabledScreens(keys: Set<String>?) {
        val key = ProfileScopedKey.of(enabledScreensKey)
        if (keys == null) {
            DesktopPreferences.remove(preferencesName, key)
        } else {
            DesktopPreferences.putStringSet(preferencesName, key, keys)
        }
    }
}
