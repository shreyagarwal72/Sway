package dev.vanshu.sway.data

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Offline store. State is Compose-observable and persisted to [prefs] as JSON after every change
 * (see SwayStoreJson.kt). Passing null keeps everything in memory (previews / tests).
 */
class SwayStore(private val prefs: SharedPreferences? = null) {
    internal var nextId: Long = 100L

    var settings by mutableStateOf(SwaySettings())
        internal set

    val tasks = mutableStateListOf<SwayTask>()
    val habits = mutableStateListOf<SwayHabit>()
    val notes = mutableStateListOf<SwayNote>()

    // ---- profile / gamification state ----
    var profile by mutableStateOf(SwayProfile())
        internal set
    var xpTotal by mutableLongStateOf(0L)
        internal set
    var stats by mutableStateOf(SwayStats())
        internal set
    val xpLog = mutableStateListOf<XpDay>()
    /** "defId:tier" -> ISO date the tier was unlocked. */
    val unlocked = mutableStateMapOf<String, String>()
    /** Banner queue (level ups, achievement unlocks) consumed by the UI. */
    val events = mutableStateListOf<ProfileEvent>()
    /** One-shot XP keys so toggling things back and forth cannot farm XP. */
    internal val awarded = HashSet<String>()
    internal var lastDay: String = ""

    val level: Int get() = levelForXp(xpTotal)

    init {
        prefs?.getString(STATE_KEY, null)?.let { restoreFromJson(it) }
        rollover()
    }

    // ---- daily rollover ----

    /** Call on start and on resume: resets habit progress for a new day and breaks stale streaks. */
    fun rollover() {
        val today = todayKey()
        if (lastDay == today) return
        val yesterday = LocalDate.now().minusDays(1).toString()
        for (i in habits.indices) {
            val h = habits[i]
            val keep = h.lastDoneDate == yesterday || h.lastDoneDate == today
            habits[i] = h.copy(progress = 0, streakDays = if (keep) h.streakDays else 0)
        }
        awarded.removeAll { (it.startsWith("h:") || it.startsWith("p:")) && !it.endsWith(today) }
        val cutoff = LocalDate.now().minusDays(400).toString()
        xpLog.removeAll { it.date < cutoff }
        lastDay = today
        commit()
    }

    // ---- tasks ----

    fun addTask(title: String, priority: TaskPriority, dueLabel: String = "Today") {
        val clean = title.trim()
        if (clean.isEmpty()) return
        tasks.add(0, SwayTask(nextId++, clean, dueLabel, priority))
        stats = stats.copy(tasksCreated = stats.tasksCreated + 1)
        commit()
    }

    fun toggleTask(id: Long) {
        val idx = tasks.indexOfFirst { it.id == id }
        if (idx < 0) return
        val t = tasks[idx]
        val nowDone = !t.completed
        tasks[idx] = t.copy(completed = nowDone)
        if (nowDone && awarded.add("t:$id")) {
            stats = stats.copy(
                tasksCompleted = stats.tasksCompleted + 1,
                highDone = stats.highDone + if (t.priority == TaskPriority.HIGH) 1 else 0,
            )
            bumpTimeStats()
            award("Tasks", XpRewards.task(t.priority))
        }
        commit()
    }

    fun deleteTask(id: Long) {
        tasks.removeAll { it.id == id }
        commit()
    }

    fun updateTask(id: Long, title: String, priority: TaskPriority, dueLabel: String) {
        val idx = tasks.indexOfFirst { it.id == id }
        if (idx < 0) return
        tasks[idx] = tasks[idx].copy(
            title = title.trim().ifEmpty { tasks[idx].title },
            priority = priority,
            dueLabel = dueLabel.trim().ifEmpty { tasks[idx].dueLabel },
        )
        commit()
    }

    // ---- habits ----

    fun addHabit(title: String, unit: String, target: Int) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        habits.add(SwayHabit(nextId++, clean, unit.trim(), target.coerceAtLeast(1)))
        stats = stats.copy(habitsCreated = stats.habitsCreated + 1)
        commit()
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
        commit()
    }

    fun deleteHabit(id: Long) {
        habits.removeAll { it.id == id }
        commit()
    }

    fun updateHabitProgress(id: Long, progress: Int) {
        val idx = habits.indexOfFirst { it.id == id }
        if (idx < 0) return
        val h = habits[idx]
        val updated = h.copy(progress = progress.coerceIn(0, h.target))
        habits[idx] = updated
        if (!h.isDone && updated.isDone) onHabitCompleted(idx)
        commit()
    }

    private fun onHabitCompleted(idx: Int) {
        val today = todayKey()
        val yesterday = LocalDate.now().minusDays(1).toString()
        var h = habits[idx]
        val streak = when (h.lastDoneDate) {
            today -> h.streakDays
            yesterday -> h.streakDays + 1
            else -> 1
        }
        h = h.copy(streakDays = streak, lastDoneDate = today)
        habits[idx] = h
        stats = stats.copy(bestStreak = maxOf(stats.bestStreak, streak))
        if (awarded.add("h:${h.id}:$today")) {
            stats = stats.copy(habitCompletions = stats.habitCompletions + 1)
            bumpTimeStats()
            award("Habits", XpRewards.HABIT_DONE)
            if (streak in XpRewards.STREAK_STEPS && awarded.add("s:${h.id}:$streak")) {
                award("Streaks", XpRewards.STREAK_MILESTONE)
            }
        }
        if (habits.isNotEmpty() && habits.all { it.isDone } && awarded.add("p:$today")) {
            stats = stats.copy(perfectDays = stats.perfectDays + 1)
            award("Perfect day", XpRewards.PERFECT_DAY)
        }
    }

    // ---- notes ----

    fun addNote(title: String, body: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty() && body.isBlank()) return
        val note = SwayNote(nextId++, cleanTitle.ifEmpty { "Untitled" }, body.trim())
        notes.add(0, note)
        stats = stats.copy(notesCreated = stats.notesCreated + 1)
        val today = xpLog.firstOrNull { it.date == todayKey() }?.sources?.get("Notes") ?: 0
        if (today < XpRewards.NOTE_DAILY_CAP && awarded.add("n:${note.id}")) {
            bumpTimeStats()
            award("Notes", XpRewards.NOTE)
        }
        commit()
    }

    fun updateNote(id: Long, title: String, body: String) {
        val idx = notes.indexOfFirst { it.id == id }
        if (idx < 0) return
        notes[idx] = notes[idx].copy(title = title.trim().ifEmpty { "Untitled" }, body = body)
        commit()
    }

    fun togglePinNote(id: Long) {
        val idx = notes.indexOfFirst { it.id == id }
        if (idx < 0) return
        val pinned = !notes[idx].pinned
        notes[idx] = notes[idx].copy(pinned = pinned)
        if (pinned && awarded.add("pin:$id")) stats = stats.copy(notesPinned = stats.notesPinned + 1)
        commit()
    }

    fun deleteNote(id: Long) {
        notes.removeAll { it.id == id }
        commit()
    }

    // ---- settings / profile ----

    fun updateSettings(transform: (SwaySettings) -> SwaySettings) {
        settings = transform(settings)
        stats = stats.copy(
            fontsMask = stats.fontsMask or (1 shl settings.fontPresetIndex.coerceIn(0, 3)),
            amoledUsed = if (settings.amoled) 1 else stats.amoledUsed,
        )
        commit()
    }

    fun updateProfile(transform: (SwayProfile) -> SwayProfile) {
        val before = profile
        profile = transform(before)
        if (profile.borderId.isNotEmpty() && profile.borderId != before.borderId) {
            stats = stats.copy(borderEquipped = 1)
        }
        commit()
    }

    fun markShared() {
        stats = stats.copy(shared = stats.shared + 1)
        commit()
    }

    fun consumeEvent() {
        if (events.isNotEmpty()) events.removeAt(0)
    }

    // ---- derived profile data ----

    val activeDays: Int get() = xpLog.count { it.xp > 0 }

    fun statsView(): StatsView {
        val (_, best) = activeStreaks(xpLog.filter { it.xp > 0 }.map { it.date })
        return StatsView(stats, profile, xpTotal, level, activeDays, best, xpLog.maxOfOrNull { it.xp } ?: 0)
    }

    fun achievementStates(): List<AchievementState> = buildAchievementStates(statsView())

    fun currentActiveStreak(): Int = activeStreaks(xpLog.filter { it.xp > 0 }.map { it.date }).first

    fun xpToday(): Int = xpLog.firstOrNull { it.date == todayKey() }?.xp ?: 0

    // ---- internals ----

    private fun bumpTimeStats() {
        val now = LocalDateTime.now()
        val weekend = now.dayOfWeek == DayOfWeek.SATURDAY || now.dayOfWeek == DayOfWeek.SUNDAY
        stats = stats.copy(
            earlyActions = stats.earlyActions + if (now.hour < 8) 1 else 0,
            nightActions = stats.nightActions + if (now.hour >= 22 || now.hour < 4) 1 else 0,
            weekendActions = stats.weekendActions + if (weekend) 1 else 0,
        )
    }

    private fun award(source: String, amount: Int) {
        if (amount <= 0) return
        val before = level
        xpTotal += amount
        val d = todayKey()
        val i = xpLog.indexOfFirst { it.date == d }
        if (i >= 0) {
            val cur = xpLog[i]
            xpLog[i] = cur.copy(sources = cur.sources + (source to ((cur.sources[source] ?: 0) + amount)))
        } else {
            xpLog.add(XpDay(d, mapOf(source to amount)))
        }
        val after = level
        if (after > before) events.add(ProfileEvent.LevelUp(after))
    }

    /** Records newly reached achievement tiers (with date + banner) and saves. */
    private fun commit() {
        val today = todayKey()
        for (s in achievementStates()) {
            for (tier in 1..s.tier) {
                val key = "${s.def.id}:$tier"
                if (key !in unlocked) {
                    unlocked[key] = today
                    events.add(ProfileEvent.Unlock(s.def.id, tier))
                }
            }
        }
        prefs?.edit()?.putString(STATE_KEY, toJsonString())?.apply()
    }

    private companion object {
        const val STATE_KEY = "state_v1"
    }
}
