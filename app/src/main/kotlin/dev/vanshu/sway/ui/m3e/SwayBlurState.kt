package dev.vanshu.sway.ui.m3e

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

enum class PetalBlurSurface { PREDICTIVE_BACK }

/** Depth blur used behind the predictive-back card. Needs RenderEffect (API 31+, Sway's minSdk). */
class PetalBlurState(val enabled: Boolean, val dim: Float, val strengthDp: Float)

@Composable
fun rememberPetalBlurState(@Suppress("UNUSED_PARAMETER") surface: PetalBlurSurface): PetalBlurState =
    remember { PetalBlurState(enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S, dim = 0.32f, strengthDp = 14f) }
