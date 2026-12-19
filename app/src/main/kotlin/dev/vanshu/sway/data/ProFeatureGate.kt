package dev.vanshu.sway.data

/**
 * Open-core feature gate for Sway.
 *
 * The MIT-licensed core app keeps essential offline functionality free forever.
 * Future proprietary Sway Pro modules can supply a custom implementation.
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
