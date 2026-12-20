package dev.vanshu.sway.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import dev.vanshu.sway.ui.m3e.petalAppear
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.XpRewards
import dev.vanshu.sway.ui.m3e.SwayNavBarInset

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

/** "Deleted. Undo" snackbar (official SnackbarHost + Snackbar action). Sits above the floating nav bar. */
@Composable
fun SwayUndoHost(store: SwayStore, modifier: Modifier = Modifier) {
    val prompt = store.undoPrompt
    val hostState = remember { SnackbarHostState() }

    LaunchedEffect(prompt?.token) {
        if (prompt != null) {
            val result = hostState.showSnackbar(
                message = prompt.message,
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            when (result) {
                SnackbarResult.ActionPerformed -> store.runUndo()
                SnackbarResult.Dismissed -> store.dismissUndo()
            }
        }
    }

    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(start = 4.dp, end = 4.dp, bottom = SwayNavBarInset + navInset),
    )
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
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "streakColor$i",
            )
            val barHeight by animateDpAsState(
                targetValue = if (on) 12.dp else 6.dp,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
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
@Composable
fun LazyItemScope.swayItem(): Modifier = Modifier.animateItem(
    fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
    placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
    fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
)
