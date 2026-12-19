package dev.vanshu.sway.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.vanshu.sway.ui.m3e.petalBounceClickable
import dev.vanshu.sway.ui.theme.LocalBloomEnabled
import dev.vanshu.sway.ui.theme.LocalSolidIcons
import dev.vanshu.sway.ui.theme.SmoothRoundedShape

@Composable
fun SwaySectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
    )
}

@Composable
fun SwayIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    useTertiary: Boolean = false,
) {
    val solid = LocalSolidIcons.current
    val scheme = MaterialTheme.colorScheme
    val bg = when {
        solid && useTertiary -> scheme.tertiary
        solid -> scheme.primary
        useTertiary -> scheme.tertiaryContainer
        else -> scheme.primaryContainer
    }
    val fg = when {
        solid && useTertiary -> scheme.onTertiary
        solid -> scheme.onPrimary
        useTertiary -> scheme.onTertiaryContainer
        else -> scheme.onPrimaryContainer
    }
    Surface(
        modifier = modifier.size(40.dp),
        shape = SmoothRoundedShape(14.dp),
        color = bg,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        }
    }
}

/**
 * Grouped "containment" card. Neighbouring cards share tight inner corners (isFirst / isLast pick the
 * outer ones). Pass [onClick] to make the whole card a tappable surface with the Spectra press bounce.
 */
@Composable
fun SwayContainmentCard(
    modifier: Modifier = Modifier,
    isFirst: Boolean = true,
    isLast: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bloom = LocalBloomEnabled.current
    val top = if (isFirst) 26.dp else 6.dp
    val bottom = if (isLast) 26.dp else 6.dp
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val color = if (bloom) base.copy(alpha = 0.86f) else base
    val shape = SmoothRoundedShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
    val clickModifier = if (onClick != null) {
        Modifier.petalBounceClickable(onClick = onClick).clip(shape)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.fillMaxWidth().then(clickModifier),
        shape = shape,
        color = color,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}
