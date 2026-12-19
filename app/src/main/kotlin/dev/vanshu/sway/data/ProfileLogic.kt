package dev.vanshu.sway.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import kotlin.math.pow

// ---- XP / level maths (Sway's own curve) -------------------------------------------------------

const val XP_BASE = 100.0
const val XP_CURVE = 1.4

fun xpForLevel(level: Int): Long =
    if (level <= 1) 0L else (XP_BASE * (level - 1).toDouble().pow(XP_CURVE)).toLong()

fun levelForXp(xp: Long): Int {
    var level = 1
    while (level < 500 && xp >= xpForLevel(level + 1)) level++
    return level
}

fun levelProgress(xp: Long): Float {
    val level = levelForXp(xp)
    val cur = xpForLevel(level)
    val next = xpForLevel(level + 1)
    return if (next <= cur) 1f else ((xp - cur).toFloat() / (next - cur)).coerceIn(0f, 1f)
}

fun formatXp(xp: Long): String = when {
    xp >= 1_000_000L -> "%.1fM".format(java.util.Locale.US, xp / 1_000_000.0).replace(".0M", "M")
    xp >= 1_000L -> "%.1fK".format(java.util.Locale.US, xp / 1_000.0).replace(".0K", "K")
    else -> xp.toString()
}

fun todayKey(): String = LocalDate.now().toString()

/** XP values, kept in one place so they are easy to tune. */
object XpRewards {
    fun task(priority: TaskPriority) = when (priority) {
        TaskPriority.HIGH -> 15
        TaskPriority.MEDIUM -> 10
        TaskPriority.LOW -> 6
    }
    const val HABIT_DONE = 15
    const val STREAK_MILESTONE = 50
    const val PERFECT_DAY = 25
    const val NOTE = 5
    const val NOTE_DAILY_CAP = 25
    val STREAK_STEPS = setOf(3, 7, 14, 30, 60, 100, 180, 365)
}

// ---- Profile model ------------------------------------------------------------------------------

@Immutable
data class SwayProfile(
    val name: String = "",
    val bio: String = "",
    val avatarPath: String = "",
    val bannerPath: String = "",
    val borderId: String = "",
    val shapeId: String = "circle",
    val heroShapeId: String = "sunny",
    val titleId: String = "",
) {
    val displayName: String get() = name.ifBlank { "Sway User" }
}

@Immutable
data class XpDay(val date: String, val sources: Map<String, Int>) {
    val xp: Int get() = sources.values.sum()
}

@Immutable
data class SwayStats(
    val tasksCreated: Int = 0,
    val tasksCompleted: Int = 0,
    val highDone: Int = 0,
    val habitsCreated: Int = 0,
    val habitCompletions: Int = 0,
    val bestStreak: Int = 0,
    val perfectDays: Int = 0,
    val notesCreated: Int = 0,
    val notesPinned: Int = 0,
    val earlyActions: Int = 0,
    val nightActions: Int = 0,
    val weekendActions: Int = 0,
    val fontsMask: Int = 1,
    val amoledUsed: Int = 0,
    val shared: Int = 0,
    val borderEquipped: Int = 0,
)

data class LevelTitle(val id: String, val name: String, val level: Int)

val LEVEL_TITLES = listOf(
    LevelTitle("drifter", "Drifter", 1),
    LevelTitle("tinkerer", "Tinkerer", 3),
    LevelTitle("planner", "Planner", 6),
    LevelTitle("doer", "Doer", 10),
    LevelTitle("streaker", "Streaker", 15),
    LevelTitle("orchestrator", "Orchestrator", 20),
    LevelTitle("maestro", "Maestro", 26),
    LevelTitle("virtuoso", "Virtuoso", 33),
    LevelTitle("sage", "Sage", 40),
    LevelTitle("legend", "Legend", 50),
)

fun autoTitleFor(level: Int): LevelTitle = LEVEL_TITLES.last { it.level <= level }

fun resolveTitle(titleId: String, level: Int): LevelTitle =
    LEVEL_TITLES.firstOrNull { it.id == titleId && it.level <= level } ?: autoTitleFor(level)

// ---- Events shown as banners --------------------------------------------------------------------

sealed interface ProfileEvent {
    data class LevelUp(val level: Int) : ProfileEvent
    data class Unlock(val defId: String, val tier: Int) : ProfileEvent
}

// ---- Achievements -------------------------------------------------------------------------------

class StatsView(
    val stats: SwayStats,
    val profile: SwayProfile,
    val xpTotal: Long,
    val level: Int,
    val activeDays: Int,
    val bestActiveStreak: Int,
    val maxDayXp: Int,
)

class AchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val thresholds: List<Long>,
    val value: (StatsView) -> Long,
)

val TIER_NAMES = listOf("Bronze", "Silver", "Gold", "Platinum", "Diamond")

@Immutable
data class AchievementState(
    val def: AchievementDef,
    val current: Long,
    val tier: Int,
    val next: Long?,
    val fraction: Float,
) {
    val tierName: String get() = if (tier == 0) "Locked" else TIER_NAMES[(tier - 1).coerceAtMost(TIER_NAMES.lastIndex)]
}

private fun t(vararg v: Int): List<Long> = v.map { it.toLong() }

val ACHIEVEMENTS: List<AchievementDef> = listOf(
    AchievementDef("task_master", "Task Master", "Complete tasks.", Icons.Rounded.CheckCircle, t(1, 10, 50, 150, 500)) { it.stats.tasksCompleted.toLong() },
    AchievementDef("planner", "Planner", "Create tasks.", Icons.Rounded.Checklist, t(1, 10, 50, 200)) { it.stats.tasksCreated.toLong() },
    AchievementDef("priority_pro", "Priority Pro", "Finish high-priority tasks.", Icons.Rounded.Flag, t(1, 10, 40, 120)) { it.stats.highDone.toLong() },
    AchievementDef("habit_builder", "Habit Builder", "Create habits.", Icons.Rounded.AutoAwesome, t(1, 3, 5, 10)) { it.stats.habitsCreated.toLong() },
    AchievementDef("habit_hero", "Habit Hero", "Complete habits.", Icons.Rounded.LocalFireDepartment, t(1, 14, 60, 200, 600)) { it.stats.habitCompletions.toLong() },
    AchievementDef("streak_keeper", "Streak Keeper", "Reach a habit streak (days).", Icons.Rounded.Bolt, t(3, 7, 21, 60, 180)) { it.stats.bestStreak.toLong() },
    AchievementDef("perfect_day", "Perfect Day", "Finish every habit in a day.", Icons.Rounded.Star, t(1, 5, 20, 60)) { it.stats.perfectDays.toLong() },
    AchievementDef("note_taker", "Note Taker", "Capture notes.", Icons.Rounded.EditNote, t(1, 10, 40, 120)) { it.stats.notesCreated.toLong() },
    AchievementDef("curator", "Curator", "Pin notes.", Icons.Rounded.PushPin, t(1, 5, 20)) { it.stats.notesPinned.toLong() },
    AchievementDef("early_bird", "Early Bird", "Get things done before 8 AM.", Icons.Rounded.WbSunny, t(1, 10, 50)) { it.stats.earlyActions.toLong() },
    AchievementDef("night_owl", "Night Owl", "Get things done after 10 PM.", Icons.Rounded.NightsStay, t(1, 10, 50)) { it.stats.nightActions.toLong() },
    AchievementDef("weekend_warrior", "Weekend Warrior", "Stay productive on weekends.", Icons.Rounded.Event, t(1, 10, 40)) { it.stats.weekendActions.toLong() },
    AchievementDef("showing_up", "Showing Up", "Earn XP on different days.", Icons.Rounded.CalendarMonth, t(3, 10, 30, 100, 365)) { it.activeDays.toLong() },
    AchievementDef("on_a_roll", "On a Roll", "Earn XP on consecutive days.", Icons.Rounded.Timeline, t(2, 5, 10, 30, 100)) { it.bestActiveStreak.toLong() },
    AchievementDef("overachiever", "Overachiever", "Earn lots of XP in a single day.", Icons.AutoMirrored.Rounded.TrendingUp, t(50, 150, 400, 1000)) { it.maxDayXp.toLong() },
    AchievementDef("xp_hoarder", "XP Hoarder", "Collect total XP.", Icons.Rounded.WorkspacePremium, t(100, 1000, 5000, 20000, 100000)) { it.xpTotal },
    AchievementDef("level_up", "Level Up", "Reach a level.", Icons.Rounded.EmojiEvents, t(2, 5, 10, 20, 40)) { it.level.toLong() },
    AchievementDef("font_explorer", "Font Explorer", "Try the font presets.", Icons.Rounded.TextFields, t(2, 3, 4)) { Integer.bitCount(it.stats.fontsMask).toLong() },
    AchievementDef("dark_side", "Dark Side", "Turn on AMOLED black.", Icons.Rounded.DarkMode, t(1)) { it.stats.amoledUsed.toLong() },
    AchievementDef("dressed_up", "Dressed Up", "Equip an avatar border.", Icons.Rounded.Palette, t(1)) { it.stats.borderEquipped.toLong() },
    AchievementDef("profile_polisher", "Profile Polisher", "Fill in name, bio, avatar and banner.", Icons.Rounded.Person, t(1, 2, 4)) { v ->
        listOf(v.profile.name, v.profile.bio, v.profile.avatarPath, v.profile.bannerPath).count { it.isNotBlank() }.toLong()
    },
    AchievementDef("show_off", "Show Off", "Share your profile card.", Icons.Rounded.Share, t(1)) { it.stats.shared.toLong() },
)

fun buildAchievementStates(v: StatsView): List<AchievementState> = ACHIEVEMENTS.map { def ->
    val cur = def.value(v)
    val tier = def.thresholds.count { cur >= it }
    val next = def.thresholds.getOrNull(tier)
    val prev = if (tier == 0) 0L else def.thresholds[tier - 1]
    val fraction = when {
        next == null -> 1f
        next <= prev -> 1f
        else -> ((cur - prev).toFloat() / (next - prev)).coerceIn(0f, 1f)
    }
    AchievementState(def, cur, tier, next, fraction)
}

/** (current consecutive-day streak ending today/yesterday, best streak ever) from the dates that earned XP. */
fun activeStreaks(dates: List<String>): Pair<Int, Int> {
    val days = dates.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.distinct().sorted()
    if (days.isEmpty()) return 0 to 0
    var best = 1
    var run = 1
    for (i in 1 until days.size) {
        run = if (days[i - 1].plusDays(1) == days[i]) run + 1 else 1
        if (run > best) best = run
    }
    val today = LocalDate.now()
    val last = days.last()
    val current = if (last == today || last == today.minusDays(1)) run else 0
    return current to best
}
