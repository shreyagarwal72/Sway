package dev.vanshu.sway.data

import androidx.compose.runtime.Immutable

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

@Immutable
data class SwayTask(
    val id: Long,
    val title: String,
    val dueLabel: String = "Today",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val completed: Boolean = false,
)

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
