package dev.vanshu.sway.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.UndoPrompt
import dev.vanshu.sway.data.XpRewards
import dev.vanshu.sway.ui.m3e.PetalSpring
import dev.vanshu.sway.ui.m3e.SwayHapticEngine
import dev.vanshu.sway.ui.m3e.SwayNavBarInset
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.m3e.petalPressScale
import dev.vanshu.sway.ui.theme.SmoothRoundedShape
import kotlinx.coroutines.delay

/**
 * Round check circle. The fill, the tick (springs in with a small overshoot) and the press scale are
 * animated, and completing something gives a haptic tick.
 */
@Composable
fun SwayCheck(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val fill by animateColorAsState(
        targetValue = if (checked) scheme.primary else Color.Transparent,
        animationSpec = PetalSpring.defaultEffects(),
        label = "checkFill",
    )
    val edge by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.outline,
        animationSpec = PetalSpring.defaultEffects(),
        label = "checkEdge",
    )
    val tick by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = PetalSpring.fastSpatial(),
        label = "checkTick",
    )
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(48.dp)
            .petalPressScale(source, 0.88f)
            .clickable(interactionSource = source, indication = null, role = Role.Checkbox) {
                if (!checked) SwayHapticEngine.selectionChanged(context)
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(fill)
                .border(2.dp, edge, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = scheme.onPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        scaleX = tick
                        scaleY = tick
                        alpha = tick.coerceIn(0f, 1f)
                    },
            )
        }
    }
}

/** Friendly empty list state: icon, one line of what this is, one line of what to do. */
@Composable
fun SwayEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 40.dp)
            .petalAppear(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** "Deleted. Undo" snackbar. Sits above the floating nav bar and hides itself after five seconds. */
@Composable
fun SwayUndoHost(store: SwayStore, modifier: Modifier = Modifier) {
    val prompt = store.undoPrompt
    var lastShown by remember { mutableStateOf<UndoPrompt?>(null) }
    if (prompt != null) lastShown = prompt

    LaunchedEffect(prompt?.token) {
        if (prompt != null) {
            delay(5_000L)
            store.dismissUndo()
        }
    }

    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    AnimatedVisibility(
        visible = prompt != null,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = SwayNavBarInset + navInset + 8.dp),
        enter = fadeIn(PetalSpring.defaultEffects()) + slideInVertically(PetalSpring.defaultSpatial()) { it / 2 },
        exit = fadeOut(PetalSpring.fastEffects()) + slideOutVertically(PetalSpring.fastSpatial()) { it / 2 },
    ) {
        Surface(
            shape = SmoothRoundedShape(20.dp),
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = lastShown?.message.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f, fill = false),
                )
                TextButton(onClick = { store.runUndo() }) {
                    Text("Undo", color = MaterialTheme.colorScheme.inversePrimary)
                }
            }
        }
    }
}

/**
 * Habit streak gauge: six pills that fill towards the next streak milestone (3, 7, 14, 30 ...).
 * Filled pills grow taller and shift from the primary to the tertiary colour.
 */
@Composable
fun SwayStreakGauge(streakDays: Int, modifier: Modifier = Modifier) {
    val steps = remember { XpRewards.STREAK_STEPS.sorted() }
    val previous = steps.lastOrNull { it <= streakDays } ?: 0
    val next = steps.firstOrNull { it > streakDays } ?: previous
    val fraction = if (next <= previous) 1f else (streakDays - previous).toFloat() / (next - previous)
    val segments = 6
    val filled = (fraction * segments).toInt().coerceIn(0, segments)
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(segments) { i ->
            val on = i < filled
            val color by animateColorAsState(
                targetValue = if (on) lerp(scheme.primary, scheme.tertiary, i / (segments - 1f)) else scheme.surfaceContainerHighest,
                animationSpec = PetalSpring.defaultEffects(),
                label = "streakColor$i",
            )
            val barHeight by animateDpAsState(
                targetValue = if (on) 12.dp else 6.dp,
                animationSpec = PetalSpring.fastSpatial(),
                label = "streakHeight$i",
            )
            Box(
                Modifier
                    .width(9.dp)
                    .height(barHeight.coerceAtLeast(2.dp))
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

/** Lazy list item animation: rows slide to their new place and fade in or out using the Sway motion tokens. */
fun LazyItemScope.swayItem(): Modifier = Modifier.animateItem(
    fadeInSpec = PetalSpring.defaultEffects(),
    placementSpec = PetalSpring.defaultSpatial(),
    fadeOutSpec = PetalSpring.fastEffects(),
)
