package com.origin.browser.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.origin.browser.ui.theme.OriginDarkBackground
import com.origin.browser.ui.theme.OriginWhite

@Composable
fun OriginPill(
    modifier: Modifier = Modifier,
    innerPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(20.dp),
    content: @Composable RowScope.() -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f)
            ) + scaleIn(
                initialScale = 0.01f,
                animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f)
            ) + fadeIn(animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f)
            ) + scaleOut(
                targetScale = 0.01f,
                animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f)
            ) + fadeOut(animationSpec = spring(dampingRatio = 1.0f, stiffness = 260f))
        ) {
            Surface(
                color = OriginDarkBackground.copy(alpha = 0.75f),
                shape = CircleShape,
                modifier = Modifier
                    .border(1.dp, OriginWhite, CircleShape)
                    .wrapContentSize()
            ) {
                Row(
                    modifier = Modifier.padding(innerPadding),
                    horizontalArrangement = horizontalArrangement,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

@Composable
fun PillIconButton(
    onClick: () -> Unit,
    painter: Painter,
    contentDescription: String?,
    size: Dp = 48.dp,
    iconSize: Dp = 28.dp
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(size)
    ) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize)
        )
    }
}
