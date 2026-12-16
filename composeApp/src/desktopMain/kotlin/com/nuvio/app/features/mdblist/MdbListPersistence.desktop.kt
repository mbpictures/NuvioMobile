package com.nuvio.app.features.mdblist

import com.nuvio.app.desktop.DesktopPreferences

internal actual object PlatformMdbListAuthPersistence : MdbListAuthPersistence {
    private const val preferencesName = "nuvio_mdblist_auth"

    actual override fun read(profileId: Int): String? =
        DesktopPreferences.getString(preferencesName, "profile.$profileId")

    actual override fun write(profileId: Int, value: String?) {
        DesktopPreferences.putNullableString(preferencesName, "profile.$profileId", value)
    }

    actual override fun clear() {
        DesktopPreferences.clearNode(preferencesName)
    }
}

internal actual object PlatformMdbListSyncStorage : MdbListSyncStorage {
    private const val preferencesName = "nuvio_mdblist_sync"

    actual override suspend fun load(profileId: Int): String? =
        DesktopPreferences.getString(preferencesName, "profile.$profileId")

    actual override suspend fun save(profileId: Int, payload: String, checkScope: () -> Unit) {
        checkScope()
        DesktopPreferences.putString(preferencesName, "profile.$profileId", payload)
    }

    actual override suspend fun remove(profileId: Int, checkScope: () -> Unit) {
        checkScope()
        DesktopPreferences.remove(preferencesName, "profile.$profileId")
    }

    actual fun clearAll() {
        DesktopPreferences.clearNode(preferencesName)
    }
}
