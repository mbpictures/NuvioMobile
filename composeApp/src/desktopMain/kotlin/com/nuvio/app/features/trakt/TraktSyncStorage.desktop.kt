package com.nuvio.app.features.trakt

import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.desktop.DesktopPreferences

internal actual object TraktSyncStorage {
    private const val preferencesName = "nuvio_trakt_sync"
    private const val payloadKey = "trakt_sync_snapshot"
    private const val playbackKey = "trakt_sync_playback"
    private const val mappingsPreferencesName = "nuvio_trakt_episode_mappings"
    private const val mappingsKey = "trakt_episode_mappings"

    actual fun loadPayload(profileId: Int): String? =
        DesktopPreferences.getString(preferencesName, ProfileScopedKey.of(payloadKey, profileId))

    actual fun savePayload(profileId: Int, payload: String) {
        DesktopPreferences.putString(preferencesName, ProfileScopedKey.of(payloadKey, profileId), payload)
        DesktopPreferences.remove(preferencesName, ProfileScopedKey.of(playbackKey, profileId))
    }

    actual fun loadPlayback(profileId: Int): String? =
        DesktopPreferences.getString(preferencesName, ProfileScopedKey.of(playbackKey, profileId))

    actual fun savePlayback(profileId: Int, payload: String) {
        DesktopPreferences.putString(preferencesName, ProfileScopedKey.of(playbackKey, profileId), payload)
    }

    actual fun loadEpisodeMappings(profileId: Int): String? =
        DesktopPreferences.getString(mappingsPreferencesName, ProfileScopedKey.of(mappingsKey, profileId))

    actual fun saveEpisodeMappings(profileId: Int, payload: String) {
        DesktopPreferences.putString(mappingsPreferencesName, ProfileScopedKey.of(mappingsKey, profileId), payload)
    }

    actual fun removeProfile(profileId: Int) {
        DesktopPreferences.remove(preferencesName, ProfileScopedKey.of(payloadKey, profileId))
        DesktopPreferences.remove(preferencesName, ProfileScopedKey.of(playbackKey, profileId))
        DesktopPreferences.remove(mappingsPreferencesName, ProfileScopedKey.of(mappingsKey, profileId))
    }
}
