package com.nuvio.app.features.settings

import com.nuvio.app.desktop.DesktopPreferences

/**
 * Desktop has no launcher-alias / alternate-icon mechanism, so the app always runs with the
 * original icon and icon activation is a no-op.
 */
internal actual object AppIconPlatform {
    private const val preferencesName = "app_icon_settings"
    private const val selectedIconKey = "selected_app_icon"

    actual val requiresCloseConfirmation: Boolean = false

    actual fun loadSelectedIconKey(): String? = DesktopPreferences.getString(preferencesName, selectedIconKey)

    actual fun saveSelectedIconKey(key: String) {
        DesktopPreferences.putString(preferencesName, selectedIconKey, key)
    }

    actual fun currentIconName(): String? = null

    actual suspend fun activateIcon(name: String?): Boolean = name == null
}
