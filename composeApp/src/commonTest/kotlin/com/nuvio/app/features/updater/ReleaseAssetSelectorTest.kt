package com.nuvio.app.features.updater

import kotlin.test.Test
import kotlin.test.assertEquals

class ReleaseAssetSelectorTest {
    private val assets = listOf(
        "Nuvio-playstore-arm64-v8a.apk",
        "Nuvio-full-x86_64.apk",
        "Nuvio-full-x86.apk",
        "Nuvio-full-arm64-v8a.apk",
        "Nuvio.exe",
        "Nuvio.msi",
    ).map { GitHubAssetDto(name = it, browserDownloadUrl = "https://example.com/$it") }

    @Test
    fun `flavor and abi are matched as whole tokens`() {
        assertEquals("Nuvio-full-arm64-v8a.apk", select(listOf("apk"), "full", listOf("arm64-v8a"))?.name)
        assertEquals("Nuvio-full-x86.apk", select(listOf("apk"), "full", listOf("x86"))?.name)
    }

    @Test
    fun `extension order decides the desktop installer`() {
        assertEquals("Nuvio.msi", select(listOf("msi", "exe"), "", emptyList())?.name)
    }

    @Test
    fun `changelog is read from between the release markers`() {
        val body = "Downloads\n<!-- nuvio:changelog:start -->\n- fix\n<!-- nuvio:changelog:end -->\nfooter"
        assertEquals("- fix", extractReleaseChangelog(body))
        assertEquals("plain", extractReleaseChangelog("plain"))
    }

    private fun select(extensions: List<String>, flavor: String, abis: List<String>) =
        ReleaseAssetSelector.select(assets, extensions, flavor, abis)
}
