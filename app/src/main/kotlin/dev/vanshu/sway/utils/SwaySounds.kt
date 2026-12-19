package dev.vanshu.sway.utils

import android.util.Log

/** UI sound effect ids. Playback is a no-op until sound assets are added; callers already hook every event. */
enum class Sfx { SELECT, NAV, BACK, TOGGLE_ON, TOGGLE_OFF, SLIDER_TICK }

object SwaySounds {
    @Volatile
    var enabled: Boolean = false

    fun play(@Suppress("UNUSED_PARAMETER") sfx: Sfx) {
        // Intentionally silent: wire a SoundPool here when sound assets are added.
    }
}

object SwayLog {
    fun w(tag: String, message: String, t: Throwable? = null) {
        Log.w(tag, message, t)
    }
}
