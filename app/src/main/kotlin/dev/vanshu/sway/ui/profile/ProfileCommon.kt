package dev.vanshu.sway.ui.profile

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import dev.vanshu.sway.data.ACHIEVEMENTS
import dev.vanshu.sway.data.ProfileEvent
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.TIER_NAMES
import dev.vanshu.sway.ui.components.SwayScaffold
import dev.vanshu.sway.ui.m3e.LocalSwayHeaderShared
import dev.vanshu.sway.ui.m3e.petalBounceClickable
import dev.vanshu.sway.ui.m3e.swayContainer
import kotlinx.coroutines.delay

/** Page chrome shared by the profile pages (container-transform out of the Settings card). */
@Composable
fun ProfilePage(
    containerKey: String,
    title: String,
    subtitle: String?,
    onBack: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    CompositionLocalProvider(LocalSwayHeaderShared provides false) {
        SwayScaffold(
            title = title,
            subtitle = subtitle,
            onBack = onBack,
            modifier = Modifier.swayContainer(containerKey, isPage = true),
            content = content,
        )
    }
}

/** Small stat tile (official [Card]). */
@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Level-up / achievement banner that slides in from the top and clears itself. */
@Composable
fun ProfileEventBanner(store: SwayStore, modifier: Modifier = Modifier) {
    val event = store.events.firstOrNull()
    LaunchedEffect(event) {
        if (event != null) {
            delay(3800)
            store.consumeEvent()
        }
    }
    AnimatedVisibility(
        visible = event != null,
        modifier = modifier,
        enter = slideInVertically { -it },
        exit = slideOutVertically { -it },
    ) {
        val (title, text) = when (event) {
            is ProfileEvent.LevelUp -> "Level ${event.level}" to (nextRewardText(event.level))
            is ProfileEvent.Unlock -> {
                val def = ACHIEVEMENTS.firstOrNull { it.id == event.defId }
                (def?.title ?: "Achievement") to "${TIER_NAMES[(event.tier - 1).coerceIn(0, TIER_NAMES.lastIndex)]} tier unlocked"
            }
            null -> "" to ""
        }
        Surface(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth()
                .petalBounceClickable { store.consumeEvent() },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shadowElevation = 8.dp,
        ) {
            Row(
                Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    if (event is ProfileEvent.LevelUp) Icons.AutoMirrored.Rounded.TrendingUp else Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun nextRewardText(level: Int): String {
    val r = ALL_REWARDS.filter { it.level == level }
    return if (r.isNotEmpty()) "Unlocked: " + r.joinToString { it.name } else {
        nextReward(level)?.let { "Next unlock: ${it.name} at level ${it.level}" } ?: "Max rewards unlocked"
    }
}

