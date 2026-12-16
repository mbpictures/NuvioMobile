package com.nuvio.app.features.streams

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.streams_checking_more_addons
import nuvio.composeapp.generated.resources.streams_fetching
import nuvio.composeapp.generated.resources.streams_finding_streams
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmbeddedStreamsLayout(
    uiState: StreamsUiState,
    debridEnabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    resumePositionMs: Long?,
    resumeProgressFraction: Float?,
    onStreamSelected: (stream: StreamItem, resumePositionMs: Long?, resumeProgressFraction: Float?) -> Unit,
    onStreamLongPress: (StreamItem) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if ((resumePositionMs != null && resumePositionMs > 0L) ||
            (resumeProgressFraction != null && resumeProgressFraction > 0f)
        ) {
            ResumeBanner(
                positionMs = resumePositionMs,
                progressFraction = resumeProgressFraction,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        ProviderFilterRow(
            groups = uiState.groups,
            selectedFilter = uiState.selectedFilter,
            onFilterSelected = { addonId -> StreamsRepository.selectFilter(addonId) },
            onRefresh = onRefresh,
        )
        CompositionLocalProvider(LocalStreamSizeLabelFormat provides rememberStreamSizeLabelFormat()) {
            EmbeddedStreamList(
                uiState = uiState,
                debridEnabled = debridEnabled,
                appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
                onStreamSelected = { stream ->
                    onStreamSelected(stream, resumePositionMs, resumeProgressFraction)
                },
                onStreamLongPress = onStreamLongPress,
            )
        }
    }
}

@Composable
private fun EmbeddedStreamList(
    uiState: StreamsUiState,
    debridEnabled: Boolean,
    appendInstantServiceToDefaultName: Boolean,
    onStreamSelected: (StreamItem) -> Unit,
    onStreamLongPress: (StreamItem) -> Unit,
) {
    val filteredGroups = uiState.filteredGroups
    val hasAnyStreams = filteredGroups.any { it.streams.isNotEmpty() }
    val anyLoading = filteredGroups.any { it.isLoading }
    val fetchingText = stringResource(Res.string.streams_fetching)
    val streamBadgeSettings by remember {
        StreamBadgeSettingsRepository.ensureLoaded()
        StreamBadgeSettingsRepository.uiState
    }.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        when {
            filteredGroups.isNotEmpty() && anyLoading && !hasAnyStreams -> {
                LoadingStateBlock(findingStreamsText = stringResource(Res.string.streams_finding_streams))
            }

            !hasAnyStreams && !uiState.isAnyLoading -> {
                EmptyStateBlock(reason = uiState.emptyStateReason)
            }

            else -> {
                filteredGroups.forEach { group ->
                    if (group.streams.isEmpty() && !group.isLoading) return@forEach

                    if (uiState.selectedFilter == null) {
                        StreamSectionHeader(
                            addonName = group.addonName,
                            isLoading = group.isLoading,
                            fetchingText = fetchingText,
                        )
                    }

                    val streamsBySource = group.streams.groupBy { stream ->
                        stream.sourceName?.takeIf { it.isNotBlank() } ?: stream.addonName
                    }
                    val sortedSources = streamsBySource.keys.sortedBy { it.lowercase() }

                    sortedSources.forEach { sourceName ->
                        if (sortedSources.size > 1) {
                            StreamSourceHeader(sourceName = sourceName)
                        }
                        streamsBySource[sourceName].orEmpty().forEach { stream ->
                            val isSelectable = stream.isSelectableForPlayback(debridEnabled)
                            StreamCard(
                                stream = stream,
                                enabled = isSelectable,
                                appendInstantServiceToDefaultName = appendInstantServiceToDefaultName,
                                showFileSizeBadges = streamBadgeSettings.showFileSizeBadges,
                                showAddonLogo = streamBadgeSettings.showAddonLogo,
                                badgePlacement = streamBadgeSettings.badgePlacement,
                                onClick = { if (isSelectable) onStreamSelected(stream) },
                                onLongClick = {
                                    if (stream.playableDirectUrl != null) {
                                        onStreamLongPress(stream)
                                    }
                                },
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
                if (anyLoading) {
                    FooterLoadingBlock(
                        checkingMoreAddonsText = stringResource(Res.string.streams_checking_more_addons),
                    )
                }
            }
        }
    }
}
