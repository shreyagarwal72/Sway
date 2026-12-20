package dev.vanshu.sway.data

import androidx.compose.runtime.Immutable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

@Immutable
data class SwayTask(
    val id: Long,
    val title: String,
    /** ISO date (yyyy-MM-dd) the task is due, or "" when it has no date. */
    val dueDate: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val completed: Boolean = false,
) {
    val due: LocalDate? get() = parseIsoDate(dueDate)

    /** Human label such as "Today", "Tomorrow" or "Mon, 22 Dec". */
    val dueLabel: String get() = dueLabelFor(due)

    val isOverdue: Boolean get() = !completed && due?.isBefore(LocalDate.now()) == true
}

fun parseIsoDate(value: String): LocalDate? =
    if (value.isBlank()) null else runCatching { LocalDate.parse(value) }.getOrNull()

fun dueLabelFor(date: LocalDate?, today: LocalDate = LocalDate.now()): String = when {
    date == null -> "No date"
    date == today -> "Today"
    date == today.plusDays(1) -> "Tomorrow"
    date == today.minusDays(1) -> "Yesterday"
    date.year == today.year -> date.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
    else -> date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
}

/** Best-effort migration of the old free-text due labels ("Today · 9:00 AM", "Tomorrow", "Fri"). */
fun migrateDueLabel(label: String, today: LocalDate = LocalDate.now()): String {
    val l = label.trim().lowercase(Locale.ROOT)
    return when {
        l.startsWith("today") -> today.toString()
        l.startsWith("tomorrow") -> today.plusDays(1).toString()
        else -> ""
    }
}

@Immutable
data class SwayHabit(
    val id: Long,
    val title: String,
    val unit: String = "",
    val target: Int = 1,
    val progress: Int = 0,
    val streakDays: Int = 0,
    /** ISO date (yyyy-MM-dd) of the last day this habit was completed. */
    val lastDoneDate: String = "",
) {
    val isNumeric: Boolean get() = target > 1
    val isDone: Boolean get() = progress >= target
    val fraction: Float get() = if (target <= 0) 0f else (progress.toFloat() / target).coerceIn(0f, 1f)
}

@Immutable
data class SwayNote(
    val id: Long,
    val title: String,
    val body: String,
    val pinned: Boolean = false,
)

@Immutable
data class SwaySettings(
    val solidIcons: Boolean = true,
    val expressiveHeader: Boolean = true,
    val bloomEnabled: Boolean = false,
    val dynamicColor: Boolean = true,
    val fontPresetIndex: Int = 0, // 0=Expressive, 1=Neo, 2=Impact, 3=Airy
    val amoled: Boolean = false,
    val navbarLabels: Boolean = false,
    /** Animation speed multiplier: 0.5 = twice as fast, 1 = default, 2 = twice as slow. */
    val animationSpeed: Float = 1f,
)
