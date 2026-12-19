package dev.vanshu.sway.ui.m3e

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/** Solid (rounded) icon set used by the ported Spectra components. */
object SwayIcons {
    val Check: ImageVector get() = Icons.Rounded.Check
    val Close: ImageVector get() = Icons.Rounded.Close
    val KeyboardArrowDown: ImageVector get() = Icons.Rounded.KeyboardArrowDown
    val Home: ImageVector get() = Icons.Rounded.Home
    val Search: ImageVector get() = Icons.Rounded.Search
    val Settings: ImageVector get() = Icons.Rounded.Settings
    val Apps: ImageVector get() = Icons.Rounded.Apps
    val AutoAwesome: ImageVector get() = Icons.Rounded.AutoAwesome
    val Notifications: ImageVector get() = Icons.Rounded.Notifications

    object AutoMirrored {
        val ArrowBack: ImageVector get() = Icons.AutoMirrored.Rounded.ArrowBack
    }
}
