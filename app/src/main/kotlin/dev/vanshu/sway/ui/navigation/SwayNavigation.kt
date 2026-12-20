package dev.vanshu.sway.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.ui.theme.LocalAmoledEnabled
import dev.vanshu.sway.ui.m3e.LocalSwayAnimatedScope
import dev.vanshu.sway.ui.m3e.LocalSwaySharedScope
import dev.vanshu.sway.ui.m3e.NavIconEffect
import dev.vanshu.sway.ui.m3e.PetalMotion
import dev.vanshu.sway.ui.m3e.PetalSpring
import dev.vanshu.sway.ui.m3e.PredictiveSnapshotStore
import dev.vanshu.sway.ui.m3e.SwayFloatingNavBar
import dev.vanshu.sway.ui.m3e.SwayNavBarInset
import dev.vanshu.sway.ui.m3e.SwayNavTab
import dev.vanshu.sway.ui.profile.AchievementsScreen
import dev.vanshu.sway.ui.profile.LevelScreen
import dev.vanshu.sway.ui.profile.ProfileScreen
import dev.vanshu.sway.ui.m3e.SwayPredictiveBackContainer
import dev.vanshu.sway.ui.m3e.SwayPredictiveJunction
import dev.vanshu.sway.ui.m3e.swayBottomBlur
import dev.vanshu.sway.ui.screens.AppearanceScreen
import dev.vanshu.sway.ui.screens.CalendarScreen
import dev.vanshu.sway.ui.screens.HabitDetailScreen
import dev.vanshu.sway.ui.screens.HabitsScreen
import dev.vanshu.sway.ui.screens.NoteDetailScreen
import dev.vanshu.sway.ui.screens.NotesScreen
import dev.vanshu.sway.ui.screens.SettingsScreen
import dev.vanshu.sway.ui.screens.TaskDetailScreen
import dev.vanshu.sway.ui.screens.TasksScreen
import kotlinx.coroutines.delay

object SwayRoutes {
    const val TASKS = "tasks"
    const val HABITS = "habits"
    const val NOTES = "notes"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val APPEARANCE = "appearance"
    const val PROFILE = "profile"
    const val LEVEL = "level"
    const val ACHIEVEMENTS = "achievements"
    const val TASK = "task/{id}"
    const val NOTE = "note/{id}"
    const val HABIT = "habit/{id}"

    fun task(id: Long) = "task/$id"
    fun note(id: Long) = "note/$id"
    fun habit(id: Long) = "habit/$id"

    /** Root tab pages, in bottom bar order. */
    val tabs = listOf(TASKS, HABITS, NOTES, CALENDAR, SETTINGS)

    /** Position of a root tab page in the bottom bar, or -1 for any other page. */
    fun tabIndex(route: String?): Int = tabs.indexOf(route)
}

/** Switch to a root tab. Tabs sit directly above Tasks in the back stack, so back from a tab goes to Tasks. */
fun NavHostController.navigateTab(route: String) {
    if (route == SwayRoutes.TASKS) {
        if (!popBackStack(SwayRoutes.TASKS, inclusive = false)) navigate(SwayRoutes.TASKS)
    } else {
        navigate(route) {
            popUpTo(SwayRoutes.TASKS) { inclusive = false }
            launchSingleTop = true
        }
    }
}

private val NavTabs = listOf(
    SwayNavTab("Tasks", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle, NavIconEffect.POP),
    SwayNavTab("Habits", Icons.Rounded.LocalFireDepartment, Icons.Outlined.LocalFireDepartment, NavIconEffect.SHINE),
    SwayNavTab("Notes", Icons.Rounded.EditNote, Icons.Outlined.EditNote, NavIconEffect.SHAKE),
    SwayNavTab("Cal", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, NavIconEffect.REVEAL),
    SwayNavTab("Prefs", Icons.Rounded.Settings, Icons.Outlined.Settings, NavIconEffect.SPIN),
)

private val FabIcons: List<ImageVector> = listOf(
    Icons.Rounded.Add, Icons.Rounded.Add, Icons.Rounded.Add, Icons.Rounded.Add, Icons.Rounded.Palette,
)
private val FabDescriptions = listOf("New task", "New habit", "New note", "New task", "Appearance")

/** What the floating bar shows as the page title on detail pages. */
private fun detailTitleFor(route: String?, store: SwayStore, entry: NavBackStackEntry?): String? {
    val id = entry?.arguments?.getLong("id")
    return when (route) {
        SwayRoutes.TASK -> store.tasks.firstOrNull { it.id == id }?.title ?: "Task"
        SwayRoutes.NOTE -> store.notes.firstOrNull { it.id == id }?.title ?: "Note"
        SwayRoutes.HABIT -> store.habits.firstOrNull { it.id == id }?.title ?: "Habit"
        SwayRoutes.APPEARANCE -> "Appearance"
        SwayRoutes.PROFILE -> "Profile"
        SwayRoutes.LEVEL -> "Level"
        SwayRoutes.ACHIEVEMENTS -> "Achievements"
        else -> null
    }
}

@Composable
private fun AnimatedVisibilityScope.PredictiveScreen(
    navController: NavHostController,
    entry: NavBackStackEntry,
    isStart: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Resolved ONCE per entry, when it is first composed (it is the top entry then). Reading
    // previousBackStackEntry on every recomposition returned the screen's own route while it was exiting,
    // which broke the underlay snapshot lookup.
    val previousRoute = remember(entry.id) {
        navController.previousBackStackEntry?.destination?.route
    }
    // An exiting card (pop already started, e.g. committed gesture still sliding out) must never take a
    // second back gesture; only pages that are staying or entering may.
    val notExiting = transition.targetState == EnterExitState.Visible
    SwayPredictiveBackContainer(
        enabled = !isStart && previousRoute != null && notExiting,
        onBack = { navController.popBackStack() },
        behindRoute = previousRoute,
        animatedVisibilityScope = this,
        content = {
            CompositionLocalProvider(LocalSwayAnimatedScope provides this@PredictiveScreen) { content() }
        },
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SwayApp(
    store: SwayStore,
    onAddTask: () -> Unit,
    onAddHabit: () -> Unit,
    onAddNote: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    val rootView = LocalView.current.rootView
    DisposableEffect(navController, rootView) {
        var lastRoute: String? = navController.currentDestination?.route
        val listener = NavController.OnDestinationChangedListener { controller, dest, _ ->
            val prev = lastRoute
            // Only snapshot on FORWARD navigation. On a pop (esp. a gesture pop) the window currently shows
            // the underlay with the card hidden, so capturing then stores a picture of the wrong screen.
            val isForward = controller.previousBackStackEntry?.destination?.route == prev
            if (prev != null && prev != dest.route && isForward && !SwayPredictiveJunction.gestureDismissed) {
                PredictiveSnapshotStore.capture(prev, rootView)
            }
            lastRoute = dest.route
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    // Clear the "gesture already animated this pop" flag only AFTER NavHost has read it for this transition.
    val currentEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(currentEntry) {
        if (SwayPredictiveJunction.gestureDismissed) {
            delay(SwayPredictiveJunction.holdMillis + 200L)
            SwayPredictiveJunction.clearGestureDismissed()
        }
    }

    val settings = store.settings
    SideEffect { PetalSpring.durationScale = settings.animationSpeed }

    // Opaque base so no cross-fade / scale gap ever shows the transparent window (black flash).
    val baseColor = if (LocalAmoledEnabled.current) Color.Black else MaterialTheme.colorScheme.background
    val route = currentEntry?.destination?.route
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(Modifier.fillMaxSize().background(baseColor)) {
        // Real gaussian blur on the strip of page content that sits behind the floating bar.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .swayBottomBlur(
                    enabled = true,
                    height = SwayNavBarInset + navBottomInset + 40.dp,
                    scrim = Color.Transparent,
                ),
        ) {
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSwaySharedScope provides this) {
                    NavHost(
                        navController = navController,
                        startDestination = SwayRoutes.TASKS,
                        enterTransition = {
                            val from = SwayRoutes.tabIndex(initialState.destination.route)
                            val to = SwayRoutes.tabIndex(targetState.destination.route)
                            if (from >= 0 && to >= 0) PetalMotion.tabEnter(to > from) else PetalMotion.forwardEnter()
                        },
                        exitTransition = {
                            val from = SwayRoutes.tabIndex(initialState.destination.route)
                            val to = SwayRoutes.tabIndex(targetState.destination.route)
                            if (from >= 0 && to >= 0) PetalMotion.tabExit(to > from) else PetalMotion.forwardExit()
                        },
                        // Every pop (system back, bar back button, Tasks tab) uses the same motion as the gesture.
                        popEnterTransition = {
                            if (SwayPredictiveJunction.gestureDismissed) EnterTransition.None else PetalMotion.backEnter()
                        },
                        popExitTransition = {
                            if (SwayPredictiveJunction.gestureDismissed) {
                                // The gesture already animated the card; this is only a hold (1px, invisible)
                                // that keeps it composed while its release tail plays.
                                slideOutHorizontally(tween(SwayPredictiveJunction.holdMillis, easing = LinearEasing)) { 1 }
                            } else {
                                PetalMotion.backExit()
                            }
                        },
                    ) {
                        composable(SwayRoutes.TASKS) { entry ->
                            PredictiveScreen(navController, entry, isStart = true) { TasksScreen(store, navController) }
                        }
                        composable(SwayRoutes.HABITS) { entry ->
                            PredictiveScreen(navController, entry) { HabitsScreen(store, navController) }
                        }
                        composable(SwayRoutes.NOTES) { entry ->
                            PredictiveScreen(navController, entry) { NotesScreen(store, navController) }
                        }
                        composable(SwayRoutes.CALENDAR) { entry ->
                            PredictiveScreen(navController, entry) { CalendarScreen(store, navController) }
                        }
                        composable(SwayRoutes.SETTINGS) { entry ->
                            PredictiveScreen(navController, entry) { SettingsScreen(store, navController) }
                        }
                        composable(SwayRoutes.APPEARANCE) { entry ->
                            PredictiveScreen(navController, entry) {
                                AppearanceScreen(store, onBack = { navController.popBackStack() })
                            }
                        }
                        composable(SwayRoutes.PROFILE) { entry ->
                            PredictiveScreen(navController, entry) { ProfileScreen(store, navController) }
                        }
                        composable(SwayRoutes.LEVEL) { entry ->
                            PredictiveScreen(navController, entry) { LevelScreen(store, navController) }
                        }
                        composable(SwayRoutes.ACHIEVEMENTS) { entry ->
                            PredictiveScreen(navController, entry) { AchievementsScreen(store, navController) }
                        }
                        composable(
                            SwayRoutes.TASK,
                            arguments = listOf(navArgument("id") { type = NavType.LongType }),
                        ) { entry ->
                            PredictiveScreen(navController, entry) {
                                TaskDetailScreen(store, entry.arguments?.getLong("id") ?: -1L) { navController.popBackStack() }
                            }
                        }
                        composable(
                            SwayRoutes.NOTE,
                            arguments = listOf(navArgument("id") { type = NavType.LongType }),
                        ) { entry ->
                            PredictiveScreen(navController, entry) {
                                NoteDetailScreen(store, entry.arguments?.getLong("id") ?: -1L) { navController.popBackStack() }
                            }
                        }
                        composable(
                            SwayRoutes.HABIT,
                            arguments = listOf(navArgument("id") { type = NavType.LongType }),
                        ) { entry ->
                            PredictiveScreen(navController, entry) {
                                HabitDetailScreen(store, entry.arguments?.getLong("id") ?: -1L) { navController.popBackStack() }
                            }
                        }
                    }
                }
            }
        }

        SwayFloatingNavBar(
            tabs = NavTabs,
            selectedTab = SwayRoutes.tabIndex(route).coerceAtLeast(0),
            detailTitle = detailTitleFor(route, store, currentEntry),
            showLabels = settings.navbarLabels,
            fabIcons = FabIcons,
            fabDescriptions = FabDescriptions,
            onSelectTab = { navController.navigateTab(SwayRoutes.tabs[it]) },
            onBack = { navController.popBackStack() },
            onFab = { index ->
                when (index) {
                    0, 3 -> onAddTask()
                    1 -> onAddHabit()
                    2 -> onAddNote()
                    else -> navController.navigate(SwayRoutes.APPEARANCE)
                }
            },
            onHome = { navController.navigateTab(SwayRoutes.TASKS) },
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
        )
    }
}
