package dev.vanshu.sway

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import dev.vanshu.sway.ui.components.SwaySegmentedRow
import dev.vanshu.sway.ui.theme.SmoothRoundedShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import dev.vanshu.sway.data.FreeTierGate
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.TaskPriority
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwayExpressiveHeader
import dev.vanshu.sway.ui.components.SwayFloatingNavBar
import dev.vanshu.sway.ui.components.SwayNavDestination
import dev.vanshu.sway.ui.components.SwaySpectraSlider
import dev.vanshu.sway.ui.components.SwayTogglePill
import dev.vanshu.sway.ui.theme.SwayTheme
import dev.vanshu.sway.ui.theme.fontPresetLabel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val store = remember { SwayStore() }
            SwayApp(store)
        }
    }
}

@Composable
private fun SwayApp(store: SwayStore) {
    val s = store.settings
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showAddTask by remember { mutableStateOf(false) }
    var showAddNote by remember { mutableStateOf(false) }

    BackHandler(enabled = tab != 0) {
        tab = 0
    }

    val navItems = remember {
        listOf(
            SwayNavDestination("Tasks", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
            SwayNavDestination("Habits", Icons.Rounded.LocalFireDepartment, Icons.Outlined.LocalFireDepartment),
            SwayNavDestination("Notes", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
            SwayNavDestination("Cal", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
            SwayNavDestination("Prefs", Icons.Rounded.Settings, Icons.Outlined.Settings),
        )
    }

    SwayTheme(
        dynamicColor = s.dynamicColor,
        solidIcons = s.solidIcons,
        expressiveHeader = s.expressiveHeader,
        bloomEnabled = s.bloomEnabled,
        fontPresetIndex = s.fontPresetIndex,
    ) {
        Scaffold(
            topBar = {
                val (title, subtitle) = when (tab) {
                    0 -> "Sway" to "${store.tasks.count { !it.completed }} open tasks"
                    1 -> "Habits" to "${store.habits.count { it.isDone }}/${store.habits.size} done today"
                    2 -> "Notes" to "${store.notes.size} quick notes"
                    3 -> "Calendar" to "Today's schedule"
                    else -> "Settings" to "M3E · ${fontPresetLabel(s.fontPresetIndex)}"
                }
                SwayExpressiveHeader(
                    title = title,
                    subtitle = subtitle,
                    trailing = {
                        val badgeText = when (tab) {
                            0 -> "${store.tasks.count { it.completed }}/${store.tasks.size}"
                            1 -> "${store.habits.count { it.isDone }}/${store.habits.size}"
                            2 -> "${store.notes.count { it.pinned }} pin"
                            else -> "v0.1"
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = badgeText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                SwayFloatingNavBar(
                    items = navItems,
                    selectedIndex = tab,
                    onSelect = { tab = it },
                )
            },
            floatingActionButton = {
                if (tab == 0 || tab == 2) {
                    FloatingActionButton(
                        onClick = { if (tab == 0) showAddTask = true else showAddNote = true },
                        shape = CircleShape,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add")
                    }
                }
            },
        ) { innerPadding ->
            Crossfade(
                targetState = tab,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "swayTab",
            ) { currentTab ->
                when (currentTab) {
                    0 -> TasksTab(store)
                    1 -> HabitsTab(store)
                    2 -> NotesTab(store)
                    3 -> CalendarTab(store)
                    else -> SettingsTab(store)
                }
            }
        }

        if (showAddTask) {
            AddTaskDialog(
                onDismiss = { showAddTask = false },
                onAdd = { title, priority ->
                    store.addTask(title, priority)
                    showAddTask = false
                },
            )
        }
        if (showAddNote) {
            AddNoteDialog(
                onDismiss = { showAddNote = false },
                onAdd = { title, body ->
                    store.addNote(title, body)
                    showAddNote = false
                },
            )
        }
    }
}

@Composable
private fun TasksTab(store: SwayStore) {
    var filterIndex by remember { mutableIntStateOf(0) }
    val filters = listOf("All", "Open", "Done")
    val visible = store.tasks.filter {
        when (filterIndex) {
            1 -> !it.completed
            2 -> it.completed
            else -> true
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            SwaySegmentedRow(
                items = filters,
                selectedIndex = filterIndex,
                onSelect = { filterIndex = it },
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        itemsIndexed(visible, key = { _, t -> t.id }) { index, task ->
            SwayContainmentCard(
                isFirst = index == 0,
                isLast = index == visible.lastIndex,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = task.completed,
                        onCheckedChange = { store.toggleTask(task.id) },
                    )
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

@Composable
private fun HabitsTab(store: SwayStore) {
    val gate = FreeTierGate
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            SwayContainmentCard {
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
                LinearProgressIndicator(
                    progress = { 0.72f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (!gate.canAddHabit(store.habits.size)) {
            item {
                SwayContainmentCard {
                    Text("You're on a roll! (${store.habits.size}/${gate.maxFreeHabits} free habits)", style = MaterialTheme.typography.titleMedium)
                    Text("Upgrade to Sway Pro for unlimited habits and streak freezes.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        itemsIndexed(store.habits, key = { _, h -> h.id }) { _, habit ->
            SwayContainmentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(habit.title, style = MaterialTheme.typography.titleMedium)
                        val progressText = if (habit.isNumeric) {
                            "${habit.progress}/${habit.target} ${habit.unit}"
                        } else {
                            if (habit.isDone) "Completed today" else "Tap to complete"
                        }
                        Text(progressText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (habit.isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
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
                    SwaySpectraSlider(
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
                        LinearProgressIndicator(
                            progress = { habit.fraction },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        )
                        Switch(
                            checked = habit.isDone,
                            onCheckedChange = { store.updateHabitProgress(habit.id, if (it) habit.target else 0) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesTab(store: SwayStore) {
    var pinnedOnly by remember { mutableStateOf(false) }
    val sorted = store.notes
        .filter { !pinnedOnly || it.pinned }
        .sortedByDescending { it.pinned }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SwayTogglePill(label = "All", checked = !pinnedOnly, onCheckedChange = { pinnedOnly = false })
                SwayTogglePill(label = "Pinned", checked = pinnedOnly, onCheckedChange = { pinnedOnly = true })
            }
        }
        itemsIndexed(sorted, key = { _, n -> n.id }) { _, note ->
            SwayContainmentCard {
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
                            tint = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = { store.deleteNote(note.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(20.dp))
                    }
                }
                if (note.body.isNotBlank()) {
                    Text(note.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CalendarTab(store: SwayStore) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var selectedDay by remember { mutableIntStateOf(5) }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SwaySegmentedRow(
                items = days,
                selectedIndex = selectedDay,
                onSelect = { selectedDay = it },
            )
        }
        item {
            SwayContainmentCard {
                Text("Agenda · ${days[selectedDay]}", style = MaterialTheme.typography.titleMedium)
                store.tasks.take(3).forEach { task ->
                    Text("• ${task.title} (${task.dueLabel})", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            SwayContainmentCard {
                Text("Habit Targets", style = MaterialTheme.typography.titleMedium)
                store.habits.forEach { h ->
                    Text("• ${h.title}: ${h.progress}/${h.target} ${h.unit}".trim(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(store: SwayStore) {
    val s = store.settings
    val presets = listOf("Expr", "Neo", "Imp", "Airy")
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            SwayContainmentCard(isFirst = true, isLast = false) {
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
            SwayContainmentCard(isFirst = false, isLast = false) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Google Sans Flex Preset", style = MaterialTheme.typography.titleMedium)
                    ProBadge("Preview")
                }
                SwaySegmentedRow(
                    items = presets,
                    selectedIndex = s.fontPresetIndex,
                    onSelect = { idx -> store.updateSettings { it.copy(fontPresetIndex = idx) } },
                )
            }
        }
        item {
            SwayContainmentCard(isFirst = false, isLast = false) {
                SettingToggle("Solid M3E Icons", s.solidIcons) { v -> store.updateSettings { it.copy(solidIcons = v) } }
                SettingToggle("Expressive Header", s.expressiveHeader) { v -> store.updateSettings { it.copy(expressiveHeader = v) } }
                SettingToggle("Bloom Surfaces (Pro)", s.bloomEnabled) { v -> store.updateSettings { it.copy(bloomEnabled = v) } }
                SettingToggle("Dynamic Material You", s.dynamicColor) { v -> store.updateSettings { it.copy(dynamicColor = v) } }
            }
        }
        item {
            SwayContainmentCard(isFirst = false, isLast = false) {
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
            SwayContainmentCard(isFirst = false, isLast = true) {
                Text("Sway v0.1.0", style = MaterialTheme.typography.titleMedium)
                Text("100% original offline M3E app · dev.vanshu.sway", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ProBadge(label: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, TaskPriority) -> Unit) {
    var title by remember { mutableStateOf("") }
    var priorityIndex by remember { mutableIntStateOf(1) }
    val priorities = TaskPriority.entries
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task title") },
                    singleLine = true,
                    shape = SmoothRoundedShape(18.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                )
                SwaySegmentedRow(
                    items = priorities.map { it.label },
                    selectedIndex = priorityIndex,
                    onSelect = { priorityIndex = it },
                )
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(title, priorities[priorityIndex]) }) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddNoteDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    shape = SmoothRoundedShape(18.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                )
                TextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Body") },
                    minLines = 3,
                    shape = SmoothRoundedShape(18.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(title, body) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
