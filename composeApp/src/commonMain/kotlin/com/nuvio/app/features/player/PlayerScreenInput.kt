package com.nuvio.app.features.player

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import com.nuvio.app.isDesktop

internal fun Modifier.playerKeyInput(onKeyEvent: (KeyEvent) -> Boolean): Modifier =
    if (isDesktop) onPreviewKeyEvent(onKeyEvent) else onKeyEvent(onKeyEvent)

internal fun Modifier.playerMouseWake(enabled: Boolean, onMouseMove: () -> Unit): Modifier =
    if (!isDesktop || !enabled) {
        this
    } else {
        pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val isMouseMove = (event.type == PointerEventType.Move || event.type == PointerEventType.Enter) &&
                        event.changes.any { it.type == PointerType.Mouse }
                    if (isMouseMove) onMouseMove()
                }
            }
        }
    }

internal fun PlayerScreenRuntime.handlePlayerKeyEvent(event: KeyEvent, playbackGesturesEnabled: Boolean): Boolean {
    if (event.type != KeyEventType.KeyDown || playerControlsLocked) return false
    when {
        event.key == Key.Spacebar -> togglePlayback()
        event.key == Key.DirectionLeft && playbackGesturesEnabled -> seekBy(-10_000L)
        event.key == Key.DirectionRight && playbackGesturesEnabled -> seekBy(10_000L)
        event.key == Key.DirectionUp -> changeVolumeBy(PlayerKeyVolumeStep)
        event.key == Key.DirectionDown -> changeVolumeBy(-PlayerKeyVolumeStep)
        event.key == Key.Escape && fullscreenController?.isFullscreen == true -> fullscreenController?.toggle()
        else -> return false
    }
    return true
}
