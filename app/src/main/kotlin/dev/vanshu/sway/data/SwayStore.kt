package dev.vanshu.sway.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class SwayStore {
    private var nextId by mutableLongStateOf(100L)

    var settings by mutableStateOf(SwaySettings())
        private set

    val tasks = mutableStateListOf(
        SwayTask(1, "Plan weekly goals", "Today · 9:00 AM", TaskPriority.HIGH),
        SwayTask(2, "Review project notes", "Today · 2:00 PM", TaskPriority.MEDIUM),
        SwayTask(3, "Grocery run", "Tomorrow", TaskPriority.LOW, completed = true),
        SwayTask(4, "Backup local workspace", "Fri", TaskPriority.MEDIUM),
    )

    val habits = mutableStateListOf(
        SwayHabit(10, "Hydration", unit = "glasses", target = 8, progress = 5, streakDays = 12),
        SwayHabit(11, "Deep Focus", unit = "min", target = 90, progress = 60, streakDays = 7),
        SwayHabit(12, "Evening Walk", unit = "", target = 1, progress = 1, streakDays = 19),
        SwayHabit(13, "Read", unit = "pages", target = 30, progress = 14, streakDays = 4),
    )

    val notes = mutableStateListOf(
        SwayNote(20, "App Ideas", "Offline-first M3E toolkit with spring physics and zero ads.", pinned = true),
        SwayNote(21, "Weekend Checklist", "Charge camera, download maps, pack snacks."),
        SwayNote(22, "Quick Thought", "Keep routines simple: 3 priorities max each morning."),
    )

    fun addTask(title: String, priority: TaskPriority, dueLabel: String = "Today") {
        val clean = title.trim()
        if (clean.isEmpty()) return
        tasks.add(0, SwayTask(nextId++, clean, dueLabel, priority))
    }

    fun toggleTask(id: Long) {
        val idx = tasks.indexOfFirst { it.id == id }
        if (idx >= 0) tasks[idx] = tasks[idx].copy(completed = !tasks[idx].completed)
    }

    fun deleteTask(id: Long) {
        tasks.removeAll { it.id == id }
    }

    fun updateTask(id: Long, title: String, priority: TaskPriority, dueLabel: String) {
        val idx = tasks.indexOfFirst { it.id == id }
        if (idx < 0) return
        tasks[idx] = tasks[idx].copy(
            title = title.trim().ifEmpty { tasks[idx].title },
            priority = priority,
            dueLabel = dueLabel.trim().ifEmpty { tasks[idx].dueLabel },
        )
    }

    fun addHabit(title: String, unit: String, target: Int) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        habits.add(SwayHabit(nextId++, clean, unit.trim(), target.coerceAtLeast(1)))
    }

    fun updateHabit(id: Long, title: String, unit: String, target: Int) {
        val idx = habits.indexOfFirst { it.id == id }
        if (idx < 0) return
        val h = habits[idx]
        val newTarget = target.coerceAtLeast(1)
        habits[idx] = h.copy(
            title = title.trim().ifEmpty { h.title },
            unit = unit.trim(),
            target = newTarget,
            progress = h.progress.coerceAtMost(newTarget),
        )
    }

    fun deleteHabit(id: Long) {
        habits.removeAll { it.id == id }
    }

    fun updateNote(id: Long, title: String, body: String) {
        val idx = notes.indexOfFirst { it.id == id }
        if (idx < 0) return
        notes[idx] = notes[idx].copy(title = title.trim().ifEmpty { "Untitled" }, body = body)
    }

    fun updateHabitProgress(id: Long, progress: Int) {
        val idx = habits.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val h = habits[idx]
            val clamped = progress.coerceIn(0, h.target)
            habits[idx] = h.copy(progress = clamped)
        }
    }

    fun addNote(title: String, body: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() && body.isBlank()) return
        notes.add(0, SwayNote(nextId++, cleanTitle.ifEmpty { "Untitled" }, body.trim()))
    }

    fun togglePinNote(id: Long) {
        val idx = notes.indexOfFirst { it.id == id }
        if (idx >= 0) notes[idx] = notes[idx].copy(pinned = !notes[idx].pinned)
    }

    fun deleteNote(id: Long) {
        notes.removeAll { it.id == id }
    }

    fun updateSettings(transform: (SwaySettings) -> SwaySettings) {
        settings = transform(settings)
    }
}
