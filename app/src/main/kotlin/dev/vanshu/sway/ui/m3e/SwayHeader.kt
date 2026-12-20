@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package dev.vanshu.sway.ui.m3e

import dev.vanshu.sway.ui.theme.*

import androidx.activity.BackEventCompat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

// Official M3E LargeFlexibleTopAppBar (title + subtitle slots) with the app's back button and an optional
// pinned row below the bar. Pair it with TopAppBarDefaults.exitUntilCollapsedScrollBehavior in the Scaffold.
@Composable
fun SwayTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    maxTitleLines: Int = 2,
    maxSubtitleLines: Int = Int.MAX_VALUE,
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val backStateHolder = LocalPredictiveBackState.current
    Column(modifier.fillMaxWidth().zIndex(1f).swayHeaderShared()) {
        LargeFlexibleTopAppBar(
            title = { Text(title, maxLines = maxTitleLines, overflow = TextOverflow.Ellipsis) },
            subtitle = subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                { Text(sub, maxLines = maxSubtitleLines, overflow = TextOverflow.Ellipsis) }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.graphicsLayer {
                            val bs = backStateHolder.value
                            if (bs.isActive) {
                                val progress = bs.progress.coerceIn(0f, 1f)
                                val swipeDir = if (bs.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                                alpha = (1f - progress * 2.0f).coerceIn(0f, 1f)
                                val sc = (1f - 0.20f * progress).coerceIn(0.8f, 1f)
                                scaleX = sc
                                scaleY = sc
                                translationX = -16f * progress * swipeDir
                            }
                        },
                    ) {
                        Icon(SwayIcons.AutoMirrored.ArrowBack, contentDescription = backContentDescription)
                    }
                }
            },
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
        if (bottomContent != null) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) { bottomContent() }
        }
    }
}

@Composable
fun HeaderActionIcon(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    emphasized: Boolean = false,
) {
    ExpressiveIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        size = 44.dp,
        containerColor = if (emphasized) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (emphasized) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
    )
}
