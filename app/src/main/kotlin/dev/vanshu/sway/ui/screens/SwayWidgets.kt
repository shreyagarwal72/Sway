package dev.vanshu.sway.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.data.TaskPriority
import dev.vanshu.sway.ui.m3e.ExpressiveButtonGroup
import dev.vanshu.sway.ui.m3e.ExpressiveSegmentItem
import dev.vanshu.sway.ui.m3e.PetalButton
import dev.vanshu.sway.ui.m3e.PetalSwitch
import dev.vanshu.sway.ui.m3e.PetalTonalButton
import dev.vanshu.sway.ui.theme.SmoothRoundedShape

/** List padding that keeps lists clear of the header and the floating nav bar. */
internal fun PaddingValues.listPadding(): PaddingValues = PaddingValues(
    start = 16.dp,
    top = calculateTopPadding() + 12.dp,
    end = 16.dp,
    bottom = calculateBottomPadding() + 8.dp,
)

@Composable
internal fun RowScope.HeaderBadge(text: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
internal fun ProBadge(label: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Title (+ optional subtitle) with an official [Switch] trailing, as a [ListItem]. */
@Composable
internal fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    ListItem(
        headlineContent = { Text(title, style = MaterialTheme.typography.titleMedium) },
        supportingContent = if (!subtitle.isNullOrBlank()) {
            { Text(subtitle, style = MaterialTheme.typography.bodyMedium) }
        } else null,
        trailingContent = { PetalSwitch(checked = checked, onCheckedChange = onCheckedChange) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Composable
internal fun SwayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = minLines,
        shape = SmoothRoundedShape(18.dp),
        modifier = modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
internal fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, TaskPriority) -> Unit) {
    var title by remember { mutableStateOf("") }
    var priorityIndex by remember { mutableIntStateOf(1) }
    val priorities = TaskPriority.entries
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SwayTextField(title, { title = it }, "Task title")
                ExpressiveButtonGroup(
                    items = priorities.map { ExpressiveSegmentItem(it.name, it.label) },
                    selectedId = priorities[priorityIndex].name,
                    onItemSelected = { id -> priorityIndex = priorities.indexOfFirst { it.name == id } },
                )
            }
        },
        confirmButton = { PetalButton(onClick = { onAdd(title, priorities[priorityIndex]) }) { Text("Add") } },
        dismissButton = { PetalTonalButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
internal fun AddNoteDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SwayTextField(title, { title = it }, "Title")
                SwayTextField(body, { body = it }, "Body", singleLine = false, minLines = 3)
            }
        },
        confirmButton = { PetalButton(onClick = { onAdd(title, body) }) { Text("Save") } },
        dismissButton = { PetalTonalButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
internal fun AddHabitDialog(onDismiss: () -> Unit, onAdd: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("1") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Habit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SwayTextField(title, { title = it }, "Habit name")
                SwayTextField(unit, { unit = it }, "Unit (optional, e.g. glasses)")
                SwayTextField(target, { target = it.filter(Char::isDigit).take(3) }, "Daily target")
            }
        },
        confirmButton = {
            PetalButton(onClick = { onAdd(title, unit, target.toIntOrNull() ?: 1) }) { Text("Add") }
        },
        dismissButton = { PetalTonalButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
