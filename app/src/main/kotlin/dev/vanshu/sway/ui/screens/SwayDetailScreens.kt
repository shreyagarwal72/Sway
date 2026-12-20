package dev.vanshu.sway.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.data.SwayHabit
import dev.vanshu.sway.data.SwayNote
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.SwayTask
import dev.vanshu.sway.data.TaskPriority
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwaySectionLabel
import dev.vanshu.sway.ui.components.SwayScaffold
import dev.vanshu.sway.ui.m3e.ExpressiveButtonGroup
import dev.vanshu.sway.ui.m3e.ExpressiveSegmentItem
import dev.vanshu.sway.ui.m3e.LocalSwayHeaderShared
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.PetalSliderRow
import dev.vanshu.sway.ui.m3e.PetalTonalButton
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.m3e.swayContainer
import dev.vanshu.sway.ui.theme.fontPresetLabel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Detail pages morph out of the card that opened them (container transform), so their header opts out of
 * the shared "header continuity" transition.
 */
@Composable
private fun DetailPage(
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

@Composable
private fun DetailColumn(inner: PaddingValues, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(inner.listPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(store: SwayStore, id: Long, onBack: () -> Unit) {
    // Keep showing the last known task while the page animates out after a delete.
    var last by remember { mutableStateOf<SwayTask?>(null) }
    store.tasks.firstOrNull { it.id == id }?.let { last = it }
    val task = last
    DetailPage("task_$id", "Task", task?.let { "${it.dueLabel} · ${it.priority.label}" }, onBack) { inner ->
        if (task == null) {
            LaunchedEffect(Unit) { onBack() }
            return@DetailPage
        }
        var title by remember(id) { mutableStateOf(task.title) }
        var showPicker by remember { mutableStateOf(false) }
        val priorities = TaskPriority.entries
        val today = remember { LocalDate.now() }
        val dueChoice = when (task.due) {
            null -> "none"
            today -> "today"
            today.plusDays(1) -> "tomorrow"
            else -> "pick"
        }
        DetailColumn(inner) {
            SwayContainmentCard(Modifier.petalAppear()) {
                SwayTextField(title, { v ->
                    title = v
                    store.updateTask(id, v, task.priority)
                }, "Title")
            }
            SwayContainmentCard(Modifier.petalAppear()) {
                Text("Due", style = MaterialTheme.typography.titleMedium)
                Text(
                    task.dueLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (task.isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ExpressiveButtonGroup(
                    items = listOf(
                        ExpressiveSegmentItem("today", "Today"),
                        ExpressiveSegmentItem("tomorrow", "Tmrw"),
                        ExpressiveSegmentItem("pick", "Pick"),
                        ExpressiveSegmentItem("none", "None"),
                    ),
                    selectedId = dueChoice,
                    onItemSelected = { choice ->
                        when (choice) {
                            "today" -> store.setTaskDue(id, today)
                            "tomorrow" -> store.setTaskDue(id, today.plusDays(1))
                            "none" -> store.setTaskDue(id, null)
                            else -> showPicker = true
                        }
                    },
                )
            }
            SwayContainmentCard(Modifier.petalAppear()) {
                Text("Priority", style = MaterialTheme.typography.titleMedium)
                ExpressiveButtonGroup(
                    items = priorities.map { ExpressiveSegmentItem(it.name, it.label) },
                    selectedId = task.priority.name,
                    onItemSelected = { pid ->
                        store.updateTask(id, title, priorities.first { it.name == pid })
                    },
                )
            }
            SwayContainmentCard(Modifier.petalAppear(), contentPadding = PaddingValues(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SwitchRow(
                    title = "Completed",
                    checked = task.completed,
                    onCheckedChange = { store.toggleTask(id) },
                )
            }
            PetalTonalButton(
                onClick = {
                    store.deleteTask(id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null)
                Text("  Delete task")
            }
        }
        if (showPicker) {
            val pickerState = rememberDatePickerState(
                initialSelectedDateMillis = (task.due ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            )
            DatePickerDialog(
                onDismissRequest = { showPicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { ms ->
                            store.setTaskDue(id, Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showPicker = false
                    }) { Text("Set date") }
                },
                dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } },
            ) { DatePicker(state = pickerState) }
        }
    }
}

@Composable
fun NoteDetailScreen(store: SwayStore, id: Long, onBack: () -> Unit) {
    var last by remember { mutableStateOf<SwayNote?>(null) }
    store.notes.firstOrNull { it.id == id }?.let { last = it }
    val note = last
    DetailPage("note_$id", "Note", if (note?.pinned == true) "Pinned" else null, onBack) { inner ->
        if (note == null) {
            LaunchedEffect(Unit) { onBack() }
            return@DetailPage
        }
        var title by remember(id) { mutableStateOf(note.title) }
        var body by remember(id) { mutableStateOf(note.body) }
        DetailColumn(inner) {
            SwayContainmentCard(Modifier.petalAppear()) {
                SwayTextField(title, { v ->
                    title = v
                    store.updateNote(id, v, body)
                }, "Title")
                SwayTextField(body, { v ->
                    body = v
                    store.updateNote(id, title, v)
                }, "Body", singleLine = false, minLines = 8)
            }
            SwayContainmentCard(Modifier.petalAppear(), contentPadding = PaddingValues(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SwitchRow(
                    title = "Pinned",
                    subtitle = "Pinned notes stay at the top of the list.",
                    checked = note.pinned,
                    onCheckedChange = { store.togglePinNote(id) },
                )
            }
            PetalTonalButton(
                onClick = {
                    store.deleteNote(id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null)
                Text("  Delete note")
            }
        }
    }
}

@Composable
fun HabitDetailScreen(store: SwayStore, id: Long, onBack: () -> Unit) {
    var last by remember { mutableStateOf<SwayHabit?>(null) }
    store.habits.firstOrNull { it.id == id }?.let { last = it }
    val habit = last
    DetailPage("habit_$id", "Habit", habit?.let { "${it.streakDays} day streak" }, onBack) { inner ->
        if (habit == null) {
            LaunchedEffect(Unit) { onBack() }
            return@DetailPage
        }
        var title by remember(id) { mutableStateOf(habit.title) }
        var unit by remember(id) { mutableStateOf(habit.unit) }
        DetailColumn(inner) {
            SwayContainmentCard(Modifier.petalAppear()) {
                SwayTextField(title, { v ->
                    title = v
                    store.updateHabit(id, v, unit, habit.target)
                }, "Habit name")
                SwayTextField(unit, { v ->
                    unit = v
                    store.updateHabit(id, title, v, habit.target)
                }, "Unit")
            }
            SwayContainmentCard(Modifier.petalAppear()) {
                PetalSliderRow(
                    title = "Daily target",
                    valueLabel = "${habit.target} ${habit.unit}".trim(),
                    value = habit.target.toFloat(),
                    onValueChange = { v -> store.updateHabit(id, title, unit, v.toInt()) },
                    valueRange = 1f..120f,
                )
            }
            if (habit.isNumeric) {
                SwayContainmentCard(Modifier.petalAppear()) {
                    PetalSliderRow(
                        title = "Today's progress",
                        valueLabel = "${habit.progress}/${habit.target}",
                        value = habit.progress.toFloat(),
                        onValueChange = { v -> store.updateHabitProgress(id, v.toInt()) },
                        valueRange = 0f..habit.target.toFloat(),
                    )
                }
            } else {
                SwayContainmentCard(Modifier.petalAppear(), contentPadding = PaddingValues(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    SwitchRow(
                        title = "Done today",
                        checked = habit.isDone,
                        onCheckedChange = { store.updateHabitProgress(id, if (it) habit.target else 0) },
                    )
                    PetalLinearProgress(progress = { habit.fraction }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                }
            }
            PetalTonalButton(
                onClick = {
                    store.deleteHabit(id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Delete, contentDescription = null)
                Text("  Delete habit")
            }
        }
    }
}

@Composable
fun AppearanceScreen(store: SwayStore, onBack: () -> Unit) {
    val s = store.settings
    val presets = listOf("Expr", "Neo", "Imp", "Airy")
    DetailPage("appearance", "Appearance", "Font preset · ${fontPresetLabel(s.fontPresetIndex)}", onBack) { inner ->
        DetailColumn(inner) {
            SwaySectionLabel("Typography")
            SwayContainmentCard(Modifier.petalAppear()) {
                Text("Google Sans Flex preset", style = MaterialTheme.typography.titleMedium)
                ExpressiveButtonGroup(
                    items = presets.mapIndexed { i, label -> ExpressiveSegmentItem(i.toString(), label) },
                    selectedId = s.fontPresetIndex.toString(),
                    onItemSelected = { id -> store.updateSettings { it.copy(fontPresetIndex = id.toInt()) } },
                )
            }
            SwaySectionLabel("Surfaces")
            SwayContainmentCard(Modifier.petalAppear(), contentPadding = PaddingValues(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SwitchRow("Solid M3E icons", s.solidIcons, { v -> store.updateSettings { it.copy(solidIcons = v) } })
                SwitchRow("Expressive header", s.expressiveHeader, { v -> store.updateSettings { it.copy(expressiveHeader = v) } })
                SwitchRow("Bloom surfaces (Pro)", s.bloomEnabled, { v -> store.updateSettings { it.copy(bloomEnabled = v) } })
            }
            SwaySectionLabel("Color")
            SwayContainmentCard(Modifier.petalAppear(), contentPadding = PaddingValues(0.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                SwitchRow("Dynamic Material You", s.dynamicColor, { v -> store.updateSettings { it.copy(dynamicColor = v) } })
                SwitchRow(
                    title = "AMOLED black",
                    subtitle = "Pure black background in dark mode.",
                    checked = s.amoled,
                    onCheckedChange = { v -> store.updateSettings { it.copy(amoled = v) } },
                )
            }
        }
    }
}
