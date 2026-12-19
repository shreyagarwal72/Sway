package dev.vanshu.sway.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.vanshu.sway.data.AchievementState
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.TIER_NAMES
import dev.vanshu.sway.ui.m3e.ExpressiveButtonGroup
import dev.vanshu.sway.ui.m3e.ExpressiveSegmentItem
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.PetalTonalButton
import dev.vanshu.sway.ui.m3e.petalBounceClickable
import dev.vanshu.sway.ui.screens.listPadding

@Composable
fun AchievementCard(state: AchievementState, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val earned = state.tier > 0
    Surface(
        modifier = modifier.petalBounceClickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = CircleShape,
                color = if (earned) scheme.primary else scheme.surfaceContainerHighest,
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        state.def.icon, null,
                        tint = if (earned) scheme.onPrimary else scheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(state.def.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                if (earned) state.tierName else "Locked",
                style = MaterialTheme.typography.labelMedium,
                color = if (earned) scheme.primary else scheme.onSurfaceVariant,
            )
            PetalLinearProgress(progress = { state.fraction }, modifier = Modifier.fillMaxWidth())
            Text(
                if (state.next != null) "${state.current} / ${state.next}" else "Maxed out",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AchievementsScreen(store: SwayStore, nav: NavHostController) {
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    val states = store.achievementStates()
    val earned = states.sumOf { it.tier }
    val total = states.sumOf { it.def.thresholds.size }
    val shown = when (filter) {
        1 -> states.filter { it.tier > 0 }
        2 -> states.filter { it.next != null }
        else -> states
    }

    ProfilePage("achievements", "Achievements", "$earned of $total tiers earned", { nav.popBackStack() }) { inner ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ExpressiveButtonGroup(
                    items = listOf("All", "Earned", "In progress").mapIndexed { i, l -> ExpressiveSegmentItem(i.toString(), l) },
                    selectedId = filter.toString(),
                    onItemSelected = { filter = it.toInt() },
                )
            }
            items(shown, key = { it.def.id }) { s -> AchievementCard(s) { selectedId = s.def.id } }
        }
    }

    val sel = states.firstOrNull { it.def.id == selectedId }
    if (sel != null) {
        AlertDialog(
            onDismissRequest = { selectedId = null },
            title = { Text(sel.def.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(sel.def.desc, style = MaterialTheme.typography.bodyMedium)
                    sel.def.thresholds.forEachIndexed { i, need ->
                        val tier = i + 1
                        val done = sel.tier >= tier
                        val date = store.unlocked["${sel.def.id}:$tier"]
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                if (done) Icons.Rounded.Check else Icons.Rounded.Lock, null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Column(Modifier.weight(1f)) {
                                Text("${TIER_NAMES[(tier - 1).coerceAtMost(TIER_NAMES.lastIndex)]} · $need", style = MaterialTheme.typography.titleSmall)
                                if (done && date != null) Text("Unlocked $date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Text("Current: ${sel.current}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { PetalTonalButton(onClick = { selectedId = null }) { Text("Close") } },
        )
    }
}
