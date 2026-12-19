@file:OptIn(ExperimentalTextApi::class, ExperimentalMaterial3ExpressiveApi::class)

package dev.vanshu.sway.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.vanshu.sway.R

val LocalSolidIcons = compositionLocalOf { true }
val LocalExpressiveHeader = compositionLocalOf { true }
val LocalBloomEnabled = compositionLocalOf { false }
val LocalAmoledEnabled = compositionLocalOf { false }
val LocalLegacySliderUi = compositionLocalOf { false }

private val PresetLabels = listOf("Expressive", "Neo", "Impact", "Airy")

fun fontPresetLabel(index: Int): String = PresetLabels.getOrElse(index) { "Expressive" }

private fun gsFlexFamily(weight: Int, width: Float, opsz: Float, roundness: Float): FontFamily = try {
    FontFamily(
        (300..900 step 100).map { w ->
            Font(
                resId = R.font.google_sans_flex_variable,
                weight = FontWeight(w),
                style = FontStyle.Normal,
                variationSettings = FontVariation.Settings(
                    FontVariation.weight(w),
                    FontVariation.width(width),
                    FontVariation.Setting("opsz", opsz),
                    FontVariation.Setting("ROND", roundness),
                ),
            )
        }
    )
} catch (_: Throwable) {
    FontFamily.Default
}

private fun buildSwayTypography(presetIndex: Int): Typography {
    val (dWidth, dRound, hWidth, hRound, bWidth) = when (presetIndex) {
        1 -> listOf(125f, 0f, 100f, 0f, 95f)     // Neo
        2 -> listOf(75f, 30f, 85f, 20f, 90f)     // Impact
        3 -> listOf(125f, 100f, 118f, 100f, 108f)// Airy
        else -> listOf(85f, 100f, 115f, 60f, 100f) // Expressive
    }
    val display = gsFlexFamily(800, dWidth, 30f, dRound)
    val headline = gsFlexFamily(700, hWidth, 32f, hRound)
    val body = gsFlexFamily(450, bWidth, 16f, 0f)
    return Typography(
        displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp),
        headlineMedium = TextStyle(fontFamily = headline, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
        titleLarge = TextStyle(fontFamily = headline, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    )
}

@Composable
fun SwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    solidIcons: Boolean = true,
    expressiveHeader: Boolean = true,
    bloomEnabled: Boolean = false,
    amoled: Boolean = false,
    fontPresetIndex: Int = 0,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    val useAmoled = amoled && darkTheme
    val scheme = if (useAmoled) {
        baseScheme.copy(
            background = androidx.compose.ui.graphics.Color.Black,
            surface = androidx.compose.ui.graphics.Color.Black,
        )
    } else baseScheme
    val typography = remember(fontPresetIndex) { buildSwayTypography(fontPresetIndex) }

    CompositionLocalProvider(
        LocalSolidIcons provides solidIcons,
        LocalExpressiveHeader provides expressiveHeader,
        LocalBloomEnabled provides bloomEnabled,
        LocalAmoledEnabled provides useAmoled,
    ) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            typography = typography,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}
