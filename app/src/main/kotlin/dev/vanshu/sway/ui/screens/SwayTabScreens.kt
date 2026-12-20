package dev.vanshu.sway.ui.screens

import dev.vanshu.sway.ui.m3e.SwayHapticEngine
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Checkbox
import dev.vanshu.sway.data.formatXp
import dev.vanshu.sway.data.resolveTitle
import dev.vanshu.sway.ui.profile.ProfileAvatar
import dev.vanshu.sway.ui.profile.avatarShapeById
import dev.vanshu.sway.ui.profile.borderById
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.ui.graphics.graphicsLayer
import dev.vanshu.sway.data.SwayTask
import dev.vanshu.sway.ui.components.SwayEmptyState
import dev.vanshu.sway.ui.components.SwayStreakGauge
import dev.vanshu.sway.ui.components.swayItem
import dev.vanshu.sway.ui.m3e.PetalSpring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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

@Composable
fun TasksScreen(store: SwayStore, nav: NavHostController) {
    var filterIndex by rememberSaveable { mutableIntStateOf(0) }
    val filters = listOf(ExpressiveSegmentItem("all", "All"), ExpressiveSegmentItem("open", "Open"), ExpressiveSegmentItem("done", "Done"))
    // Open tasks first (soonest due date on top), finished ones sink to the bottom.
    val visible = store.tasks
        .filter {
            when (filterIndex) {
                1 -> !it.completed
                2 -> it.completed
                else -> true
            }
        }
        .sortedWith(compareBy<SwayTask>({ it.completed }, { it.dueDate.ifEmpty { "9999-12-31" } }))
    SwayScaffold(
        title = "Sway",
        subtitle = "${store.tasks.count { !it.completed }} open tasks",
        headerActions = { HeaderBadge("${store.tasks.count { it.completed }}/${store.tasks.size}") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "filters") {
                ExpressiveButtonGroup(
                    items = filters,
                    selectedId = filters[filterIndex].id,
                    onItemSelected = { id -> filterIndex = filters.indexOfFirst { it.id == id } },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
            if (visible.isEmpty()) {
                item(key = "empty") {
                    SwayEmptyState(
                        icon = Icons.Rounded.CheckCircle,
                        title = when (filterIndex) {
                            2 -> "Nothing finished yet"
                            1 -> "All caught up"
                            else -> "No tasks yet"
                        },
                        subtitle = if (filterIndex == 0) "Tap + to add your first task." else "Switch the filter to see the rest.",
                    )
                }
            }
            itemsIndexed(visible, key = { _, t -> t.id }) { index, task ->
                TaskRow(
                    task = task,
                    store = store,
                    nav = nav,
                    isFirst = index == 0,
                    isLast = index == visible.lastIndex,
                    index = index,
                    modifier = swayItem(),
                )
            }
        }
    }
}

/** One task card: animated check circle, title, due date (red when overdue) and delete. Shared by Tasks and Calendar. */
@Composable
internal fun TaskRow(
    task: SwayTask,
    store: SwayStore,
    nav: NavHostController,
    isFirst: Boolean,
    isLast: Boolean,
    index: Int,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val textAlpha by animateFloatAsState(
        targetValue = if (task.completed) 0.55f else 1f,
        animationSpec = PetalSpring.defaultEffects(),
        label = "taskTextAlpha",
    )
    SwayContainmentCard(
        modifier = modifier.swayContainer("task_${task.id}", isPage = false).petalAppear(index = index),
        isFirst = isFirst,
        isLast = isLast,
        onClick = { nav.navigate(SwayRoutes.task(task.id)) },
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val context = LocalContext.current
            Checkbox(
                checked = task.completed,
                onCheckedChange = {
                    if (!task.completed) SwayHapticEngine.selectionChanged(context)
                    store.toggleTask(task.id)
                },
            )
            Column(Modifier.weight(1f).graphicsLayer { alpha = textAlpha }) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                )
                Text(
                    text = "${task.dueLabel} · ${task.priority.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (task.isOverdue) scheme.error else scheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { store.deleteTask(task.id) }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun HabitsScreen(store: SwayStore, nav: NavHostController) {
    val gate = FreeTierGate
    // Share of the last 30 days with any activity: real data for the Pro teaser instead of a fixed number.
    val activeFraction = run {
        val cutoff = java.time.LocalDate.now().minusDays(29).toString()
        (store.xpLog.count { it.date >= cutoff && it.xp > 0 } / 30f).coerceIn(0f, 1f)
    }
    SwayScaffold(
        title = "Habits",
        subtitle = "${store.habits.count { it.isDone }}/${store.habits.size} done today",
        headerActions = { HeaderBadge("${store.habits.count { it.isDone }}/${store.habits.size}") },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (store.habits.isEmpty()) {
                item(key = "empty") {
                    SwayEmptyState(
                        icon = Icons.Rounded.LocalFireDepartment,
                        title = "No habits yet",
                        subtitle = "Tap + to start one. Small and daily works best.",
                    )
                }
            }
            itemsIndexed(store.habits, key = { _, h -> h.id }) { index, habit ->
                SwayContainmentCard(
                    modifier = swayItem().swayContainer("habit_${habit.id}", isPage = false).petalAppear(index = index),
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
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${habit.streakDays}d",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (habit.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            SwayStreakGauge(habit.streakDays)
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
                    PetalLinearProgress(progress = { activeFraction }, modifier = Modifier.fillMaxWidth())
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
            if (sorted.isEmpty()) {
                item(key = "empty") {
                    SwayEmptyState(
                        icon = Icons.Rounded.EditNote,
                        title = if (pinnedOnly) "No pinned notes" else "No notes yet",
                        subtitle = if (pinnedOnly) "Pin a note to keep it at the top." else "Tap + to capture a quick thought.",
                    )
                }
            }
            itemsIndexed(sorted, key = { _, n -> n.id }) { index, note ->
                SwayContainmentCard(
                    modifier = swayItem().swayContainer("note_${note.id}", isPage = false).petalAppear(index = index),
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
                SwayContainmentCard(Modifier.petalAppear(), isFirst = false, isLast = false, contentPadding = PaddingValues(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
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
