package dev.vanshu.sway.ui.screens

import dev.vanshu.sway.data.formatXp
import dev.vanshu.sway.data.resolveTitle
import dev.vanshu.sway.ui.profile.ProfileAvatar
import dev.vanshu.sway.ui.profile.avatarShapeById
import dev.vanshu.sway.ui.profile.borderById
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.vanshu.sway.data.FreeTierGate
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwayScaffold
import dev.vanshu.sway.ui.m3e.ExpressiveButtonGroup
import dev.vanshu.sway.ui.m3e.ExpressiveSegmentItem
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.PetalSlider
import dev.vanshu.sway.ui.m3e.PetalSliderRow
import dev.vanshu.sway.ui.m3e.PetalSwitch
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.m3e.swayContainer
import dev.vanshu.sway.ui.navigation.SwayRoutes
import dev.vanshu.sway.ui.theme.fontPresetLabel
import androidx.compose.foundation.shape.CircleShape

@Composable
fun TasksScreen(store: SwayStore, nav: NavHostController) {
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val filters = listOf(ExpressiveSegmentItem("all", "All"), ExpressiveSegmentItem("open", "Open"), ExpressiveSegmentItem("done", "Done"))
    val visible = store.tasks.filter {
        when (filterIndex) {
            1 -> !it.completed
            2 -> it.completed
            else -> true
        }
    }
    SwayScaffold(
        title = "Sway",
        subtitle = "${store.tasks.count { !it.completed }} open tasks",
        headerActions = { HeaderBadge("${store.tasks.count { it.completed }}/${store.tasks.size}") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                ExpressiveButtonGroup(
                    items = filters,
                    selectedId = filters[filterIndex].id,
                    onItemSelected = { id -> filterIndex = filters.indexOfFirst { it.id == id } },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
            if (visible.isEmpty()) {
                item {
                    Text(
                        "Nothing here yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            itemsIndexed(visible, key = { _, t -> t.id }) { index, task ->
                SwayContainmentCard(
                    modifier = Modifier.swayContainer("task_${task.id}", isPage = false).petalAppear(),
                    isFirst = index == 0,
                    isLast = index == visible.lastIndex,
                    onClick = { nav.navigate(SwayRoutes.task(task.id)) },
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.completed, onCheckedChange = { store.toggleTask(task.id) })
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                            )
                            Text(
                                text = "${task.dueLabel} · ${task.priority.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { store.deleteTask(task.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HabitsScreen(store: SwayStore, nav: NavHostController) {
    val gate = FreeTierGate
    SwayScaffold(
        title = "Habits",
        subtitle = "${store.habits.count { it.isDone }}/${store.habits.size} done today",
        headerActions = { HeaderBadge("${store.habits.count { it.isDone }}/${store.habits.size}") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SwayContainmentCard(Modifier.petalAppear()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("30-Day Rhythm", style = MaterialTheme.typography.titleMedium)
                        ProBadge("Pro")
                    }
                    Text(
                        "Unlock full habit heatmaps, completion rings, and weekly trend charts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    PetalLinearProgress(progress = { 0.72f }, modifier = Modifier.fillMaxWidth())
                }
            }
            if (!gate.canAddHabit(store.habits.size)) {
                item {
                    SwayContainmentCard(Modifier.petalAppear()) {
                        Text(
                            "You're on a roll! (${store.habits.size}/${gate.maxFreeHabits} free habits)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "Upgrade to Sway Pro for unlimited habits and streak freezes.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            itemsIndexed(store.habits, key = { _, h -> h.id }) { _, habit ->
                SwayContainmentCard(
                    modifier = Modifier.swayContainer("habit_${habit.id}", isPage = false).petalAppear(),
                    onClick = { nav.navigate(SwayRoutes.habit(habit.id)) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.titleMedium)
                            val progressText = if (habit.isNumeric) {
                                "${habit.progress}/${habit.target} ${habit.unit}".trim()
                            } else {
                                if (habit.isDone) "Completed today" else "Tap to complete"
                            }
                            Text(
                                progressText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (habit.isDone) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        ) {
                            Text(
                                text = "${habit.streakDays}d",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (habit.isNumeric) {
                        PetalSlider(
                            value = habit.progress.toFloat(),
                            onValueChange = { store.updateHabitProgress(habit.id, it.toInt()) },
                            valueRange = 0f..habit.target.toFloat(),
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PetalLinearProgress(
                                progress = { habit.fraction },
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                            )
                            PetalSwitch(
                                checked = habit.isDone,
                                onCheckedChange = { store.updateHabitProgress(habit.id, if (it) habit.target else 0) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreen(store: SwayStore, nav: NavHostController) {
    var pinnedOnly by rememberSaveable { mutableStateOf(false) }
    val filters = listOf(ExpressiveSegmentItem("all", "All"), ExpressiveSegmentItem("pinned", "Pinned"))
    val sorted = store.notes.filter { !pinnedOnly || it.pinned }.sortedByDescending { it.pinned }
    SwayScaffold(
        title = "Notes",
        subtitle = "${store.notes.size} quick notes",
        headerActions = { HeaderBadge("${store.notes.count { it.pinned }} pin") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                ExpressiveButtonGroup(
                    items = filters,
                    selectedId = if (pinnedOnly) "pinned" else "all",
                    onItemSelected = { pinnedOnly = it == "pinned" },
                )
            }
            itemsIndexed(sorted, key = { _, n -> n.id }) { _, note ->
                SwayContainmentCard(
                    modifier = Modifier.swayContainer("note_${note.id}", isPage = false).petalAppear(),
                    onClick = { nav.navigate(SwayRoutes.note(note.id)) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        IconButton(onClick = { store.togglePinNote(note.id) }) {
                            Icon(
                                Icons.Rounded.PushPin,
                                contentDescription = "Pin",
                                tint = if (note.pinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        IconButton(onClick = { store.deleteNote(note.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                        }
                    }
                    if (note.body.isNotBlank()) {
                        Text(
                            note.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(store: SwayStore) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by rememberSaveable { mutableIntStateOf(5) }
    SwayScaffold(title = "Calendar", subtitle = "Today's schedule") { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ExpressiveButtonGroup(
                    items = days.map { ExpressiveSegmentItem(it, it.take(1)) },
                    selectedId = days[selectedDay],
                    onItemSelected = { id -> selectedDay = days.indexOf(id) },
                )
            }
            item {
                SwayContainmentCard(Modifier.petalAppear()) {
                    Text("Agenda · ${days[selectedDay]}", style = MaterialTheme.typography.titleMedium)
                    store.tasks.take(3).forEach { task ->
                        Text("• ${task.title} (${task.dueLabel})", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear()) {
                    Text("Habit Targets", style = MaterialTheme.typography.titleMedium)
                    store.habits.forEach { h ->
                        Text("• ${h.title}: ${h.progress}/${h.target} ${h.unit}".trim(), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(store: SwayStore, nav: NavHostController) {
    val s = store.settings
    SwayScaffold(
        title = "Settings",
        subtitle = "M3E · ${fontPresetLabel(s.fontPresetIndex)}",
        headerActions = { HeaderBadge("v0.1") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item {
                SwayContainmentCard(
                    modifier = Modifier.swayContainer("profile", isPage = false).petalAppear(),
                    isFirst = true,
                    isLast = false,
                    onClick = { nav.navigate(SwayRoutes.PROFILE) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val level = store.level
                        ProfileAvatar(
                            imagePath = store.profile.avatarPath,
                            initial = store.profile.displayName,
                            shape = avatarShapeById(store.profile.shapeId, level).shape,
                            border = borderById(store.profile.borderId)?.takeIf { it.level <= level },
                            size = 64.dp,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(store.profile.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Level $level · ${formatXp(store.xpTotal)} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ProBadge(resolveTitle(store.profile.titleId, level).name)
                    }
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Founder's Edition", style = MaterialTheme.typography.titleMedium)
                        ProBadge("v0.x Offer")
                    }
                    Text(
                        "One-time \$2.99 unlock for early supporters — unlimited habits, widgets, all font presets & encrypted sync.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SwayContainmentCard(
                    modifier = Modifier.swayContainer("appearance", isPage = false).petalAppear(),
                    isFirst = false,
                    isLast = false,
                    onClick = { nav.navigate(SwayRoutes.APPEARANCE) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        ProBadge(fontPresetLabel(s.fontPresetIndex))
                    }
                    Text(
                        "Fonts, icons, header, Material You and AMOLED black.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false) {
                    SwitchRow(
                        title = "Navbar labels",
                        subtitle = "Show the name of the selected tab in the bottom bar.",
                        checked = s.navbarLabels,
                        onCheckedChange = { v -> store.updateSettings { it.copy(navbarLabels = v) } },
                    )
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false) {
                    PetalSliderRow(
                        title = "Animation speed",
                        subtitle = "Left is faster, right is slower.",
                        valueLabel = "${"%.2f".format(s.animationSpeed)}x",
                        value = s.animationSpeed,
                        onValueChange = { v -> store.updateSettings { it.copy(animationSpeed = v) } },
                        valueRange = 0.5f..2f,
                    )
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Home-Screen Widgets", style = MaterialTheme.typography.titleMedium)
                        ProBadge("Pro")
                    }
                    Text(
                        "Pin interactive habit check-off and numeric progress widgets right on your launcher.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = true) {
                    Text("Sway v0.1.0", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "100% original offline M3E app · dev.vanshu.sway",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
