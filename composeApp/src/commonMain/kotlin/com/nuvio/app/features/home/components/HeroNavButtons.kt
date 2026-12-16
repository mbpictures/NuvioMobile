package com.nuvio.app.features.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.action_next
import nuvio.composeapp.generated.resources.action_previous
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BoxScope.HeroNavButtons(
    horizontalPadding: Dp,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    HeroNavButton(
        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
        contentDescription = stringResource(Res.string.action_previous),
        onClick = onPrevious,
        modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = horizontalPadding),
    )
    HeroNavButton(
        icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = stringResource(Res.string.action_next),
        onClick = onNext,
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = horizontalPadding),
    )
}

@Composable
private fun HeroNavButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.4f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(28.dp),
        )
    }
}
