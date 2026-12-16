package com.nuvio.app.features.updater

private const val ChangelogStartMarker = "<!-- nuvio:changelog:start -->"
private const val ChangelogEndMarker = "<!-- nuvio:changelog:end -->"

internal fun extractReleaseChangelog(body: String?): String {
    val raw = body.orEmpty().trim()
    if (ChangelogStartMarker !in raw) return raw
    return raw
        .substringAfter(ChangelogStartMarker)
        .substringBefore(ChangelogEndMarker)
        .trim()
        .ifBlank { raw }
}
