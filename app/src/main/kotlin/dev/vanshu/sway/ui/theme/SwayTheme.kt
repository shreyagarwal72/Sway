@file:OptIn(ExperimentalTextApi::class, ExperimentalMaterial3ExpressiveApi::class)

package dev.vanshu.sway.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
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
val LocalBloomEnabled = compositionLocalOf { false }
val LocalAmoledEnabled = compositionLocalOf { false }

// Real Shapes object for the theme: official components (Card, Button, Snackbar, ...) read their corners from it.
private val SwayShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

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
    val d = Typography()
    fun TextStyle.sized(base: TextStyle, family: FontFamily) =
        copy(fontFamily = family, fontSize = base.fontSize, lineHeight = base.lineHeight)
    fun TextStyle.fam(family: FontFamily) = copy(fontFamily = family)

    // The app's compact sizes for the roles it tunes; every other role keeps the official M3 size.
    val displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp)
    val headlineMedium = TextStyle(fontFamily = headline, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp)
    val titleLarge = TextStyle(fontFamily = headline, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp)
    val titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp)
    val bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
    val bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp)
    val labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp)
    val labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp)

    return Typography(
        displayLarge = d.displayLarge.fam(display),
        displayMedium = d.displayMedium.fam(display),
        displaySmall = displaySmall,
        headlineLarge = d.headlineLarge.fam(headline),
        headlineMedium = headlineMedium,
        headlineSmall = d.headlineSmall.fam(headline),
        titleLarge = titleLarge,
        titleMedium = titleMedium,
        titleSmall = d.titleSmall.fam(body),
        bodyLarge = bodyLarge,
        bodyMedium = bodyMedium,
        bodySmall = d.bodySmall.fam(body),
        labelLarge = labelLarge,
        labelMedium = labelMedium,
        labelSmall = d.labelSmall.fam(body),
        displayLargeEmphasized = d.displayLargeEmphasized.fam(display),
        displayMediumEmphasized = d.displayMediumEmphasized.fam(display),
        displaySmallEmphasized = d.displaySmallEmphasized.sized(displaySmall, display),
        headlineLargeEmphasized = d.headlineLargeEmphasized.fam(headline),
        headlineMediumEmphasized = d.headlineMediumEmphasized.sized(headlineMedium, headline),
        headlineSmallEmphasized = d.headlineSmallEmphasized.fam(headline),
        titleLargeEmphasized = d.titleLargeEmphasized.sized(titleLarge, headline),
        titleMediumEmphasized = d.titleMediumEmphasized.sized(titleMedium, body),
        titleSmallEmphasized = d.titleSmallEmphasized.fam(body),
        bodyLargeEmphasized = d.bodyLargeEmphasized.sized(bodyLarge, body),
        bodyMediumEmphasized = d.bodyMediumEmphasized.sized(bodyMedium, body),
        bodySmallEmphasized = d.bodySmallEmphasized.fam(body),
        labelLargeEmphasized = d.labelLargeEmphasized.sized(labelLarge, body),
        labelMediumEmphasized = d.labelMediumEmphasized.sized(labelMedium, body),
        labelSmallEmphasized = d.labelSmallEmphasized.fam(body),
    )
}

@Composable
fun SwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    solidIcons: Boolean = true,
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
        LocalBloomEnabled provides bloomEnabled,
        LocalAmoledEnabled provides useAmoled,
    ) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            shapes = SwayShapes,
            typography = typography,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}
