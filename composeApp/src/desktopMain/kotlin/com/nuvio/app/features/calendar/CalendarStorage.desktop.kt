package com.nuvio.app.features.calendar

import com.nuvio.app.core.storage.ProfileScopedKey
import com.nuvio.app.desktop.DesktopPreferences

internal actual object CalendarStorage {
    private const val preferencesName = "nuvio_calendar"
    private const val payloadKey = "calendar_payload"
    private const val viewModeKey = "calendar_view_mode"

    actual fun loadPayload(profileId: Int): String? =
        DesktopPreferences.getString(preferencesName, ProfileScopedKey.of(payloadKey, profileId))

    actual fun savePayload(profileId: Int, payload: String) {
        DesktopPreferences.putString(preferencesName, ProfileScopedKey.of(payloadKey, profileId), payload)
    }

    actual fun loadViewMode(): String? =
        DesktopPreferences.getString(preferencesName, ProfileScopedKey.of(viewModeKey))

    actual fun saveViewMode(value: String) {
        DesktopPreferences.putString(preferencesName, ProfileScopedKey.of(viewModeKey), value)
    }
}
