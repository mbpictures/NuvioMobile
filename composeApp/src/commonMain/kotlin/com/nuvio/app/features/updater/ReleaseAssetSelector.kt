package com.nuvio.app.features.updater

internal object ReleaseAssetSelector {
    private val knownFlavors = listOf("full", "playstore")

    fun select(
        assets: List<GitHubAssetDto>,
        extensions: List<String>,
        flavor: String,
        supportedAbis: List<String>,
    ): GitHubAssetDto? = extensions
        .firstNotNullOfOrNull { extension ->
            assets.filter { it.matchesExtension(extension) }.takeIf { it.isNotEmpty() }
        }
        ?.filterByFlavor(flavor)
        ?.bestForAbis(supportedAbis)

    private fun GitHubAssetDto.matchesExtension(extension: String): Boolean =
        name.endsWith(".$extension", ignoreCase = true) ||
            (extension.equals("apk", ignoreCase = true) && contentType == "application/vnd.android.package-archive")

    private fun List<GitHubAssetDto>.filterByFlavor(flavor: String): List<GitHubAssetDto> {
        if (flavor.isBlank()) return this
        filter { it.name.containsToken(flavor) }.takeIf { it.isNotEmpty() }?.let { return it }
        val otherFlavors = knownFlavors.filterNot { it.equals(flavor, ignoreCase = true) }
        return filterNot { asset -> otherFlavors.any(asset.name::containsToken) }.ifEmpty { this }
    }

    private fun List<GitHubAssetDto>.bestForAbis(supportedAbis: List<String>): GitHubAssetDto? {
        if (size == 1) return first()
        return supportedAbis.firstNotNullOfOrNull { abi -> firstOrNull { it.name.containsToken(abi) } }
            ?: firstOrNull { asset ->
                val name = asset.name.lowercase()
                name.contains("universal") || name.contains("all")
            }
            ?: firstOrNull()
    }
}

private fun String.containsToken(token: String): Boolean {
    if (token.isEmpty()) return false
    var fromIndex = 0
    while (true) {
        val index = indexOf(token, startIndex = fromIndex, ignoreCase = true)
        if (index < 0) return false
        val end = index + token.length
        val startsToken = index == 0 || !this[index - 1].isTokenChar()
        val endsToken = end >= length || !this[end].isTokenChar()
        if (startsToken && endsToken) return true
        fromIndex = index + 1
    }
}

private fun Char.isTokenChar(): Boolean = isLetterOrDigit() || this == '_'
