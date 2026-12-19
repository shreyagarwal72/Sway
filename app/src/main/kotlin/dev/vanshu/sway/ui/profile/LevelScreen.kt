package dev.vanshu.sway.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.formatXp
import dev.vanshu.sway.data.levelProgress
import dev.vanshu.sway.data.resolveTitle
import dev.vanshu.sway.data.xpForLevel
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwaySectionLabel
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.screens.ProBadge
import dev.vanshu.sway.ui.screens.listPadding

@Composable
private fun RewardPreview(r: Reward, name: String) {
    when (r.kind) {
        RewardKind.BORDER -> ProfileAvatar("", name, AVATAR_SHAPES.first().shape, borderById(r.id), 40.dp)
        RewardKind.SHAPE -> AVATAR_SHAPES.firstOrNull { it.id == r.id }?.let {
            Box(Modifier.size(34.dp).clip(it.shape).background(MaterialTheme.colorScheme.primary))
        }
        RewardKind.BACKDROP -> HERO_SHAPES.firstOrNull { it.id == r.id }?.let {
            Box(Modifier.size(34.dp).clip(it.shape).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)))
        }
        RewardKind.TITLE -> Text(r.name.take(2), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LevelScreen(store: SwayStore, nav: NavHostController) {
    val level = store.level
    val next = nextReward(level)
    val groups = ALL_REWARDS.groupBy { it.level }.toList()
    val nextLevelWithReward = next?.level

    ProfilePage("level", "Level", "${formatXp(store.xpTotal)} XP total", { nav.popBackStack() }) { inner ->
        LazyColumn(contentPadding = inner.listPadding(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = true, isLast = false) {
                    Text("Level $level", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Text(
                        resolveTitle(store.profile.titleId, level).name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    PetalLinearProgress(progress = { levelProgress(store.xpTotal) }, modifier = Modifier.fillMaxWidth())
                    Text(
                        "${formatXp((xpForLevel(level + 1) - store.xpTotal).coerceAtLeast(0))} XP to level ${level + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = true) {
                    Text("How to earn XP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    listOf(
                        "Complete a task" to "6 / 10 / 15 XP by priority",
                        "Finish a habit" to "15 XP (once per day)",
                        "Streak milestone" to "50 XP at 3, 7, 14, 30 days…",
                        "Perfect day" to "25 XP for finishing every habit",
                        "New note" to "5 XP (up to 25 per day)",
                    ).forEach { (a, b) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(a, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(b, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item { SwaySectionLabel("Roadmap") }
            items(groups, key = { it.first }) { (lv, rewards) ->
                val unlocked = lv <= level
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Level $lv", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        when {
                            unlocked -> Icon(Icons.Rounded.Check, "Unlocked", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            lv == nextLevelWithReward -> ProBadge("Next")
                            else -> Icon(Icons.Rounded.Lock, "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                    rewards.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                RewardPreview(r, store.profile.displayName)
                            }
                            Column {
                                Text(r.name, style = MaterialTheme.typography.titleSmall)
                                Text(r.kind.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

