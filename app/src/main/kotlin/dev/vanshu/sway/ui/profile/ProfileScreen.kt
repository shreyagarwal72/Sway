package dev.vanshu.sway.ui.profile

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import dev.vanshu.sway.data.LEVEL_TITLES
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.data.formatXp
import dev.vanshu.sway.data.levelProgress
import dev.vanshu.sway.data.resolveTitle
import dev.vanshu.sway.data.xpForLevel
import dev.vanshu.sway.ui.components.SwayContainmentCard
import dev.vanshu.sway.ui.components.SwaySectionLabel
import dev.vanshu.sway.ui.m3e.PetalButton
import dev.vanshu.sway.ui.m3e.PetalLinearProgress
import dev.vanshu.sway.ui.m3e.PetalTonalButton
import dev.vanshu.sway.ui.m3e.petalAppear
import dev.vanshu.sway.ui.m3e.petalBounceClickable
import dev.vanshu.sway.ui.m3e.swayContainer
import dev.vanshu.sway.ui.navigation.SwayRoutes
import dev.vanshu.sway.ui.screens.SwayTextField
import dev.vanshu.sway.ui.screens.listPadding
import dev.vanshu.sway.ui.theme.ExpressiveIconButton
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProfileScreen(store: SwayStore, nav: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme
    var editing by rememberSaveable { mutableStateOf(false) }
    var showTextDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val path = saveProfileImage(context, uri, "avatar", 768)
            if (path != null) {
                val old = store.profile.avatarPath
                store.updateProfile { it.copy(avatarPath = path) }
                deleteProfileImage(old)
            } else Toast.makeText(context, "Could not save photo", Toast.LENGTH_SHORT).show()
        }
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val path = saveProfileImage(context, uri, "banner", 1440)
            if (path != null) {
                val old = store.profile.bannerPath
                store.updateProfile { it.copy(bannerPath = path) }
                deleteProfileImage(old)
            } else Toast.makeText(context, "Could not save banner", Toast.LENGTH_SHORT).show()
        }
    }

    val level = store.level
    ProfilePage(
        containerKey = "profile",
        title = "Profile",
        subtitle = "Level $level · ${resolveTitle(store.profile.titleId, level).name}",
        onBack = { nav.popBackStack() },
    ) { inner ->
        LazyColumn(contentPadding = inner.listPadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                ProfileHero(
                    store, editing,
                    onToggleEdit = { editing = !editing },
                    onPickAvatar = { avatarPicker.launch("image/*") },
                    onPickBanner = { bannerPicker.launch("image/*") },
                    onEditText = { showTextDialog = true },
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Total XP", formatXp(store.xpTotal), Modifier.weight(1f))
                    StatTile("XP today", store.xpToday().toString(), Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Day streak", store.currentActiveStreak().toString(), Modifier.weight(1f))
                    StatTile("Best habit streak", "${store.stats.bestStreak}d", Modifier.weight(1f))
                }
            }
            item { LevelCard(store) { nav.navigate(SwayRoutes.LEVEL) } }
            if (editing) item { CustomizeSection(store) }
            item { AchievementPreview(store, onOpen = { nav.navigate(SwayRoutes.ACHIEVEMENTS) }) }
            item { XpHistoryCard(store) }
            item { HeatmapCard(store) }
            item { PodiumCard(store) }
            item {
                PetalButton(
                    onClick = {
                        scope.launch {
                            shareProfileCard(
                                context, store,
                                ShareColors(
                                    scheme.surface.toArgb(), scheme.onSurface.toArgb(), scheme.onSurfaceVariant.toArgb(),
                                    scheme.primary.toArgb(), scheme.onPrimary.toArgb(), scheme.primaryContainer.toArgb(),
                                    scheme.tertiaryContainer.toArgb(), scheme.surfaceContainerHigh.toArgb(),
                                ),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("  Share profile card")
                }
            }
        }
    }

    if (showTextDialog) {
        var name by remember { mutableStateOf(store.profile.name) }
        var bio by remember { mutableStateOf(store.profile.bio) }
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Edit profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SwayTextField(name, { name = it.take(24) }, "Display name")
                    SwayTextField(bio, { bio = it.take(140) }, "Bio", singleLine = false, minLines = 3)
                }
            },
            confirmButton = {
                PetalButton(onClick = {
                    store.updateProfile { it.copy(name = name.trim(), bio = bio.trim()) }
                    showTextDialog = false
                }) { Text("Save") }
            },
            dismissButton = { PetalTonalButton(onClick = { showTextDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ProfileHero(
    store: SwayStore,
    editing: Boolean,
    onToggleEdit: () -> Unit,
    onPickAvatar: () -> Unit,
    onPickBanner: () -> Unit,
    onEditText: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val p = store.profile
    val level = store.level
    val shapeDef = avatarShapeById(p.shapeId, level)
    val hero = heroShapeById(p.heroShapeId, level)
    val banner by rememberFileBitmap(p.bannerPath, 1280)

    Column(Modifier.petalAppear(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().height(206.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.linearGradient(listOf(scheme.primaryContainer, scheme.tertiaryContainer))),
            ) {
                banner?.let {
                    Image(it, contentDescription = "Banner", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                if (editing) {
                    ExpressiveIconButton(
                        icon = Icons.Rounded.Image,
                        contentDescription = "Change banner",
                        onClick = onPickBanner,
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                        size = 40.dp,
                    )
                }
            }
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 6.dp)
                    .size(124.dp)
                    .clip(hero.shape)
                    .background(scheme.primary.copy(alpha = 0.22f)),
            )
            ProfileAvatar(
                imagePath = p.avatarPath,
                initial = p.displayName,
                shape = shapeDef.shape,
                border = borderById(p.borderId)?.takeIf { it.level <= level },
                size = 104.dp,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 10.dp),
            )
            if (editing) {
                ExpressiveIconButton(
                    icon = Icons.Rounded.Image,
                    contentDescription = "Change photo",
                    onClick = onPickAvatar,
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 92.dp, bottom = 6.dp),
                    size = 36.dp,
                    iconSize = 18.dp,
                )
            }
            PetalTonalButton(
                onClick = onToggleEdit,
                modifier = Modifier.align(Alignment.BottomEnd),
            ) { Text(if (editing) "Done" else "Edit profile") }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(Modifier.weight(1f).then(if (editing) Modifier.petalBounceClickable(onClick = onEditText) else Modifier)) {
                Text(
                    p.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${resolveTitle(p.titleId, level).name} · Level $level",
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (editing) {
                ExpressiveIconButton(Icons.Rounded.Edit, "Edit name and bio", onEditText, size = 40.dp, iconSize = 20.dp)
            }
        }
        if (p.bio.isNotBlank() || editing) {
            Text(
                p.bio.ifBlank { "Add a bio…" },
                modifier = Modifier.padding(horizontal = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LevelCard(store: SwayStore, onClick: () -> Unit) {
    val level = store.level
    val next = nextReward(level)
    SwayContainmentCard(Modifier.petalAppear().swayContainer("level", isPage = false), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Level $level", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "${formatXp(store.xpTotal)} / ${formatXp(xpForLevel(level + 1))} XP",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PetalLinearProgress(progress = { levelProgress(store.xpTotal) }, modifier = Modifier.fillMaxWidth())
        Text(
            if (next != null) "Next: ${next.name} ${next.kind.label.lowercase()} at level ${next.level}" else "Every reward unlocked",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ---- customization -----------------------------------------------------------------------------

@Composable
private fun RewardTile(
    label: String,
    locked: Boolean,
    unlockLevel: Int,
    selected: Boolean,
    onClick: () -> Unit,
    preview: @Composable () -> Unit,
) {
    Column(
        Modifier.width(76.dp).alpha(if (locked) 0.45f else 1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Card(
            onClick = onClick,
            colors = CardDefaults.cardColors(
                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
            ),
        ) { Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) { preview() } }
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (locked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, Modifier.size(11.dp))
                Text(" Lv $unlockLevel", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun TileRow(title: String, content: LazyListScope.() -> Unit) {
    SwaySectionLabel(title)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}

@Composable
private fun CustomizeSection(store: SwayStore) {
    val context = LocalContext.current
    val level = store.level
    val p = store.profile
    val lockedToast = { lv: Int -> Toast.makeText(context, "Unlocks at level $lv", Toast.LENGTH_SHORT).show() }
    val circle = AVATAR_SHAPES.first().shape

    SwayContainmentCard(Modifier.petalAppear()) {
        Text("Customize", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        TileRow("Border") {
            item {
                RewardTile("None", false, 0, p.borderId.isEmpty(), { store.updateProfile { it.copy(borderId = "") } }) {
                    Text("–", style = MaterialTheme.typography.titleLarge)
                }
            }
            items(AVATAR_BORDERS, key = { it.id }) { b ->
                val locked = b.level > level
                RewardTile(b.name, locked, b.level, p.borderId == b.id, {
                    if (locked) lockedToast(b.level) else store.updateProfile { it.copy(borderId = b.id) }
                }) { ProfileAvatar("", p.displayName, circle, b, 48.dp, animate = !locked) }
            }
        }
        TileRow("Avatar shape") {
            items(AVATAR_SHAPES, key = { it.id }) { s ->
                val locked = s.level > level
                RewardTile(s.name, locked, s.level, p.shapeId == s.id, {
                    if (locked) lockedToast(s.level) else store.updateProfile { it.copy(shapeId = s.id) }
                }) {
                    Box(Modifier.size(40.dp).clip(s.shape).background(MaterialTheme.colorScheme.primary))
                }
            }
        }
        TileRow("Backdrop") {
            items(HERO_SHAPES, key = { it.id }) { s ->
                val locked = s.level > level
                RewardTile(s.name, locked, s.level, p.heroShapeId == s.id, {
                    if (locked) lockedToast(s.level) else store.updateProfile { it.copy(heroShapeId = s.id) }
                }) {
                    Box(Modifier.size(44.dp).clip(s.shape).background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)))
                }
            }
        }
        TileRow("Title") {
            item {
                RewardTile("Auto", false, 0, p.titleId.isEmpty(), { store.updateProfile { it.copy(titleId = "") } }) {
                    Text("A", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
            items(LEVEL_TITLES, key = { it.id }) { t ->
                val locked = t.level > level
                RewardTile(t.name, locked, t.level, p.titleId == t.id, {
                    if (locked) lockedToast(t.level) else store.updateProfile { it.copy(titleId = t.id) }
                }) {
                    Text(t.name.take(2), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---- achievements preview ----------------------------------------------------------------------

@Composable
private fun AchievementPreview(store: SwayStore, onOpen: () -> Unit) {
    val states = store.achievementStates()
    val earned = states.sumOf { it.tier }
    val total = states.sumOf { it.def.thresholds.size }
    val upNext = states.filter { it.next != null }.sortedByDescending { it.fraction }.take(6)

    SwayContainmentCard(Modifier.petalAppear().swayContainer("achievements", isPage = false), onClick = onOpen) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Achievements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("$earned / $total tiers", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        PetalLinearProgress(progress = { if (total == 0) 0f else earned / total.toFloat() }, modifier = Modifier.fillMaxWidth())
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(upNext, key = { it.def.id }) { s -> AchievementCard(s, Modifier.width(150.dp), onClick = onOpen) }
        }
    }
}

// ---- stats cards -------------------------------------------------------------------------------

@Composable
private fun XpHistoryCard(store: SwayStore) {
    val scheme = MaterialTheme.colorScheme
    val today = LocalDate.now()
    val byDate = store.xpLog.associateBy { it.date }
    val days = (13 downTo 0).map { today.minusDays(it.toLong()) }
    val xps = days.map { byDate[it.toString()]?.xp ?: 0 }
    var sel by rememberSaveable { mutableIntStateOf(13) }
    val maxXp = (xps.maxOrNull() ?: 0).coerceAtLeast(30)
    val selXp = xps[sel]
    val prev = if (sel > 0) xps[sel - 1] else null
    val change = if (prev != null && prev > 0) ((selXp - prev) * 100) / prev else null

    SwayContainmentCard(Modifier.petalAppear()) {
        Text("XP history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
            days.forEachIndexed { i, d ->
                Column(
                    Modifier.weight(1f).fillMaxHeight().petalBounceClickable { sel = i },
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val frac = xps[i] / maxXp.toFloat()
                    Box(
                        Modifier
                            .fillMaxWidth(0.7f)
                            .height(maxOf(4.dp, 80.dp * frac))
                            .clip(RoundedCornerShape(50))
                            .background(if (i == sel) scheme.primary else scheme.primary.copy(alpha = 0.35f)),
                    )
                    Text(
                        d.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(days[sel].format(DateTimeFormatter.ofPattern("EEE, MMM d")), style = MaterialTheme.typography.titleSmall)
            Text(
                "+$selXp XP" + (change?.let { " (${if (it >= 0) "+" else ""}$it%)" } ?: ""),
                style = MaterialTheme.typography.titleSmall,
                color = scheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
        val sources = byDate[days[sel].toString()]?.sources.orEmpty().entries.sortedByDescending { it.value }
        if (sources.isEmpty()) {
            Text("No XP earned this day.", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        } else {
            sources.forEach { (k, v) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(k, style = MaterialTheme.typography.bodyMedium)
                    Text("+$v", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun HeatmapCard(store: SwayStore) {
    val scheme = MaterialTheme.colorScheme
    val weeks = 18
    val today = LocalDate.now()
    val start = today.minusDays((weeks - 1) * 7L + (today.dayOfWeek.value % 7))
    val byDate = store.xpLog.associate { it.date to it.xp }
    val empty = scheme.surfaceContainerHighest
    val on = scheme.primary

    SwayContainmentCard(Modifier.petalAppear()) {
        Text("Activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Canvas(Modifier.fillMaxWidth().aspectRatio(weeks / 7f)) {
            val gap = 4.dp.toPx()
            val cell = (size.width - gap * (weeks - 1)) / weeks
            for (w in 0 until weeks) for (d in 0..6) {
                val date = start.plusDays(w * 7L + d)
                if (date.isAfter(today)) continue
                val xp = byDate[date.toString()] ?: 0
                val color = when {
                    xp == 0 -> empty
                    xp < 20 -> on.copy(alpha = 0.3f)
                    xp < 60 -> on.copy(alpha = 0.55f)
                    xp < 120 -> on.copy(alpha = 0.8f)
                    else -> on
                }
                drawRoundRect(color, Offset(w * (cell + gap), d * (cell + gap)), Size(cell, cell), CornerRadius(cell * 0.3f))
            }
        }
        Text("Last ${weeks} weeks · darker means more XP", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun PodiumCard(store: SwayStore) {
    val scheme = MaterialTheme.colorScheme
    val top = store.habits.sortedByDescending { it.streakDays }.take(3).filter { it.streakDays > 0 }
    val heights = listOf(120.dp, 92.dp, 70.dp)
    val fills = listOf(scheme.primary to scheme.onPrimary, scheme.secondary to scheme.onSecondary, scheme.tertiary to scheme.onTertiary)

    SwayContainmentCard(Modifier.petalAppear()) {
        Text("Top streaks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (top.isEmpty()) {
            Text("Finish a habit today to start a streak.", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        } else {
            Row(Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                listOf(1, 0, 2).filter { it < top.size }.forEach { idx ->
                    val h = top[idx]
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(h.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Surface(
                            Modifier.fillMaxWidth().height(heights[idx]),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                            color = fills[idx].first,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${h.streakDays}d", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = fills[idx].second)
                            }
                        }
                    }
                }
            }
        }
    }
}
