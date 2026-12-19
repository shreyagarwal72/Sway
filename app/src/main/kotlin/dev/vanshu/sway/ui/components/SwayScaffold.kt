package dev.vanshu.sway.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import dev.vanshu.sway.ui.m3e.ExpressiveHeader
import dev.vanshu.sway.ui.m3e.SwayNavBarInset

/**
 * Standard Sway page: Spectra [ExpressiveHeader] on top, content below it. The content padding already
 * reserves room for the floating nav bar, so lists can use it as their contentPadding and scroll under the bar.
 */
@Composable
fun SwayScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    headerBottomContent: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExpressiveHeader(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                actions = headerActions,
                bottomContent = headerBottomContent,
            )
        },
    ) { inner ->
        val dir = LocalLayoutDirection.current
        val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        content(
            PaddingValues(
                start = inner.calculateStartPadding(dir),
                top = inner.calculateTopPadding(),
                end = inner.calculateEndPadding(dir),
                bottom = inner.calculateBottomPadding() + SwayNavBarInset + navInset,
            ),
        )
    }
}
