package dev.vanshu.sway.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.SwayTask
import dev.vanshu.sway.data.dueLabelFor
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwayEmptyState
import dev.vanshu.sway.ui.components.SwayScaffold
import dev.vanshu.sway.ui.components.SwaySectionLabel
import dev.vanshu.sway.ui.components.swayItem
import dev.vanshu.sway.ui.m3e.ExpressiveButtonGroup
import dev.vanshu.sway.ui.m3e.ExpressiveSegmentItem
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.m3e.petalBounceClickable
import dev.vanshu.sway.ui.theme.SmoothRoundedShape
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val WeekdayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

@Composable
fun CalendarScreen(store: SwayStore, nav: NavHostController) {
    val today = remember { LocalDate.now() }
    var selectedIso by rememberSaveable { mutableStateOf(today.toString()) }
    var monthMode by rememberSaveable { mutableStateOf(false) }
    val selected = remember(selectedIso) { LocalDate.parse(selectedIso) }

    val busyDays by remember {
        derivedStateOf { store.tasks.filter { !it.completed && it.dueDate.isNotEmpty() }.map { it.dueDate }.toSet() }
    }
    val dayTasks = store.tasks
        .filter { it.dueDate == selectedIso }
        .sortedWith(compareBy<SwayTask>({ it.completed }, { -it.priority.ordinal }))
    val overdue = if (selected == today) store.tasks.filter { it.isOverdue }.sortedBy { it.dueDate } else emptyList()

    val modes = listOf(ExpressiveSegmentItem("week", "Week"), ExpressiveSegmentItem("month", "Month"))
    val titleFormat = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
    val subtitleFormat = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()) }

    SwayScaffold(
        title = "Calendar",
        subtitle = selected.format(subtitleFormat),
        headerActions = {
            if (selected != today) {
                IconButton(onClick = { selectedIso = today.toString() }) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = "Jump to today")
                }
            }
        },
    ) { inner ->
        LazyColumn(
            contentPadding = inner.listPadding(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "mode") {
                ExpressiveButtonGroup(
                    items = modes,
                    selectedId = if (monthMode) "month" else "week",
                    onItemSelected = { monthMode = it == "month" },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            item(key = "calendar") {
                SwayContainmentCard(Modifier.petalAppear().animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec())) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = selected.format(titleFormat),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = {
                            selectedIso = (if (monthMode) selected.minusMonths(1) else selected.minusWeeks(1)).toString()
                        }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous") }
                        IconButton(onClick = {
                            selectedIso = (if (monthMode) selected.plusMonths(1) else selected.plusWeeks(1)).toString()
                        }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Next") }
                    }
                    val motion = MaterialTheme.motionScheme
                    AnimatedContent(
                        targetState = monthMode,
                        transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
                        label = "calendarMode",
                    ) { month ->
                        if (month) {
                            MonthGrid(selected, today, busyDays) { selectedIso = it.toString() }
                        } else {
                            WeekStrip(selected, today, busyDays) { selectedIso = it.toString() }
                        }
                    }
                }
            }

            if (overdue.isNotEmpty()) {
                item(key = "overdue-label") { SwaySectionLabel("Overdue") }
                itemsIndexed(overdue, key = { _, t -> "o${t.id}" }) { i, task ->
                    TaskRow(task, store, nav, i == 0, i == overdue.lastIndex, i, swayItem())
                }
            }

            item(key = "agenda-label") {
                SwaySectionLabel("Agenda · ${dueLabelFor(selected, today)}")
            }
            if (dayTasks.isEmpty()) {
                item(key = "agenda-empty") {
                    SwayEmptyState(
                        icon = Icons.Rounded.CalendarMonth,
                        title = "Nothing planned",
                        subtitle = "Give a task a due date and it shows up here.",
                    )
                }
            } else {
                itemsIndexed(dayTasks, key = { _, t -> "d${t.id}" }) { i, task ->
                    TaskRow(task, store, nav, i == 0, i == dayTasks.lastIndex, i, swayItem())
                }
            }

            if (selected == today && store.habits.isNotEmpty()) {
                item(key = "habits-label") { SwaySectionLabel("Habits today") }
                item(key = "habits") {
                    SwayContainmentCard(Modifier.petalAppear()) {
                        store.habits.forEach { h ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(h.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (h.isNumeric) "${h.progress}/${h.target} ${h.unit}".trim()
                                        else if (h.isDone) "Done" else "Not done yet",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                PetalLinearProgress(progress = { h.fraction }, modifier = Modifier.weight(0.6f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekStrip(
    selected: LocalDate,
    today: LocalDate,
    busyDays: Set<String>,
    onSelect: (LocalDate) -> Unit,
) {
    val start = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until 7) {
            val date = start.plusDays(i.toLong())
            DayCell(
                date = date,
                weekdayLetter = WeekdayLetters[i],
                selected = date == selected,
                isToday = date == today,
                hasTasks = date.toString() in busyDays,
                onClick = { onSelect(date) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MonthGrid(
    selected: LocalDate,
    today: LocalDate,
    busyDays: Set<String>,
    onSelect: (LocalDate) -> Unit,
) {
    val month = YearMonth.from(selected)
    val offset = month.atDay(1).dayOfWeek.value - 1 // Monday = 0
    val rows = (offset + month.lengthOfMonth() + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth()) {
            WeekdayLetters.forEach { letter ->
                Text(
                    text = letter,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        for (row in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (col in 0 until 7) {
                    val dayNumber = row * 7 + col - offset + 1
                    if (dayNumber < 1 || dayNumber > month.lengthOfMonth()) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        val date = month.atDay(dayNumber)
                        DayCell(
                            date = date,
                            weekdayLetter = null,
                            selected = date == selected,
                            isToday = date == today,
                            hasTasks = date.toString() in busyDays,
                            onClick = { onSelect(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    weekdayLetter: String?,
    selected: Boolean,
    isToday: Boolean,
    hasTasks: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = SmoothRoundedShape(18.dp)
    val fill by animateColorAsState(
        targetValue = if (selected) scheme.primary else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "dayFill",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selected -> scheme.onPrimary
            isToday -> scheme.primary
            else -> scheme.onSurface
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "dayText",
    )
    val dotAlpha by animateFloatAsState(
        targetValue = if (hasTasks) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "dayDot",
    )
    Column(
        modifier = modifier
            .height(if (weekdayLetter != null) 68.dp else 46.dp)
            .background(fill, shape)
            .then(if (isToday && !selected) Modifier.border(1.5.dp, scheme.primary, shape) else Modifier)
            .clip(shape)
            .petalBounceClickable(targetScale = 0.92f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (weekdayLetter != null) {
            Text(
                text = weekdayLetter,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isToday || selected) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
        )
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(5.dp)
                .background(
                    (if (selected) scheme.onPrimary else scheme.primary).copy(alpha = dotAlpha),
                    CircleShape,
                ),
        )
    }
}
