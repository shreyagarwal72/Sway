package dev.vanshu.sway.data

/**
 * Open-core feature gate for Sway.
 *
 * The GPL-3.0 core app keeps essential offline functionality free forever.
 * Any Sway Pro build must follow NOTICE.md: it may not contain the files listed in zenith-derived.txt.
 */
interface ProFeatureGate {
    val isProUnlocked: Boolean
    val maxFreeHabits: Int get() = 5

    fun canAddHabit(currentHabitCount: Int): Boolean =
        isProUnlocked || currentHabitCount < maxFreeHabits
}

object FreeTierGate : ProFeatureGate {
    override val isProUnlocked: Boolean = false
}
