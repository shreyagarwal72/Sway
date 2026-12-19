package dev.vanshu.sway.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.ui.theme.LocalBloomEnabled
import dev.vanshu.sway.ui.theme.LocalExpressiveHeader
import dev.vanshu.sway.ui.theme.SmoothRoundedShape

private fun Modifier.spectraHeaderDecor(primary: Color, tertiary: Color): Modifier = drawWithCache {
    val brush1 = Brush.radialGradient(
        colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(size.width * 0.92f, size.height * 0.12f),
        radius = size.maxDimension * 0.65f,
    )
    val brush2 = Brush.radialGradient(
        colors = listOf(tertiary.copy(alpha = 0.12f), Color.Transparent),
        center = Offset(size.width * 0.12f, size.height * 1.05f),
        radius = size.maxDimension * 0.55f,
    )
    onDrawBehind {
        drawRect(brush1)
        drawRect(brush2)
    }
}

@Composable
fun SwayExpressiveHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val expressive = LocalExpressiveHeader.current
    val isDark = scheme.background.luminance() < 0.5f
    val containerColor = if (expressive) {
        lerp(scheme.surfaceContainer, scheme.primaryContainer, if (isDark) 0.30f else 0.42f)
    } else {
        scheme.surfaceContainer
    }
    val shape = SmoothRoundedShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = if (expressive) 36.dp else 28.dp,
        bottomEnd = if (expressive) 36.dp else 28.dp,
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        tonalElevation = 0.dp,
        shadowElevation = if (expressive) 3.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (expressive) Modifier.spectraHeaderDecor(scheme.primary, scheme.tertiary)
                    else Modifier
                )
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
    }
}

@Composable
fun SwayContainmentCard(
    modifier: Modifier = Modifier,
    isFirst: Boolean = true,
    isLast: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bloom = LocalBloomEnabled.current
    val top = if (isFirst) 26.dp else 6.dp
    val bottom = if (isLast) 26.dp else 6.dp
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val color = if (bloom) base.copy(alpha = 0.86f) else base

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = SmoothRoundedShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom),
        color = color,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/**
 * Spectra-style M3E expressive slider: thick capsule track with active gap & vertical pill thumb.
 */
@Composable
fun SwaySpectraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var dragging by remember { mutableStateOf(false) }
    val thumbWidth by animateDpAsState(
        targetValue = if (dragging) 4.dp else 6.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "thumbW",
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (dragging) 34.dp else 28.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "thumbH",
    )
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + f * span)
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val f = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + f * span)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
        ) {
            val trackH = 14.dp.toPx()
            val trackY = (size.height - trackH) / 2f
            val thumbW = thumbWidth.toPx()
            val thumbH = thumbHeight.toPx()
            val gap = 6.dp.toPx()
            val radius = CornerRadius(trackH / 2f, trackH / 2f)
            val thumbCenterX = (thumbW / 2f) + fraction * (size.width - thumbW)

            // Active track
            val activeEnd = (thumbCenterX - thumbW / 2f - gap).coerceAtLeast(0f)
            if (activeEnd > 0f) {
                drawRoundRect(
                    color = scheme.primary,
                    topLeft = Offset(0f, trackY),
                    size = Size(activeEnd, trackH),
                    cornerRadius = radius,
                )
            }

            // Inactive track
            val inactiveStart = (thumbCenterX + thumbW / 2f + gap).coerceAtMost(size.width)
            if (inactiveStart < size.width) {
                drawRoundRect(
                    color = scheme.surfaceContainerHighest,
                    topLeft = Offset(inactiveStart, trackY),
                    size = Size(size.width - inactiveStart, trackH),
                    cornerRadius = radius,
                )
            }

            // Vertical pill thumb
            drawRoundRect(
                color = scheme.primary,
                topLeft = Offset(thumbCenterX - thumbW / 2f, (size.height - thumbH) / 2f),
                size = Size(thumbW, thumbH),
                cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f),
            )
        }
    }
}

/**
 * Borderless tonal Spectra M3E segmented selector row using connected SmoothRoundedShape pills.
 */
@Composable
fun SwaySegmentedRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        items.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val isFirst = idx == 0
            val isLast = idx == items.lastIndex
            val outer = 22.dp
            val inner = 6.dp
            val shape = if (selected) {
                CircleShape
            } else {
                SmoothRoundedShape(
                    topStart = if (isFirst) outer else inner,
                    bottomStart = if (isFirst) outer else inner,
                    topEnd = if (isLast) outer else inner,
                    bottomEnd = if (isLast) outer else inner,
                )
            }
            val bg by animateColorAsState(
                targetValue = if (selected) scheme.primary else scheme.surfaceContainerHighest,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "segBg",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                label = "segFg",
            )
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .clickable { onSelect(idx) },
                shape = shape,
                color = bg,
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/**
 * Expressive morphing pill toggle button with spring corner & color transition.
 */
@Composable
fun SwayTogglePill(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val corner by animateDpAsState(
        targetValue = if (checked) 24.dp else 10.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "pillCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.surfaceContainerHighest,
        label = "pillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (checked) scheme.onPrimary else scheme.onSurfaceVariant,
        label = "pillFg",
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(corner),
        color = bg,
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

data class SwayNavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun SwayFloatingNavBar(
    items: List<SwayNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = scheme.surfaceContainerHighest,
            shadowElevation = 6.dp,
            tonalElevation = 3.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) scheme.primaryContainer else scheme.surfaceContainerHighest,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "navPill",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        label = "navTint",
                    )
                    val padH by animateDpAsState(
                        targetValue = if (selected) 16.dp else 12.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                        label = "navPad",
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { onSelect(index) }
                            .padding(horizontal = padH, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                        if (selected) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = iconTint,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}
