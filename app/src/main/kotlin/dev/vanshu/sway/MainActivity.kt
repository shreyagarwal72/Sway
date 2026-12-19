package dev.vanshu.sway

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dev.vanshu.sway.data.SwayStore
import dev.vanshu.sway.ui.m3e.PetalHeaderState
import dev.vanshu.sway.ui.navigation.SwayApp
import dev.vanshu.sway.ui.screens.AddHabitDialog
import dev.vanshu.sway.ui.screens.AddNoteDialog
import dev.vanshu.sway.ui.screens.AddTaskDialog
import dev.vanshu.sway.ui.theme.SwayTheme

/** Keeps the in-memory store alive across rotation and other configuration changes. */
class SwayViewModel : ViewModel() {
    val store = SwayStore()
}

class MainActivity : ComponentActivity() {
    private val viewModel: SwayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SwayRoot(viewModel.store) }
    }
}

@Composable
private fun SwayRoot(store: SwayStore) {
    val s = store.settings
    var showAddTask by rememberSaveable { mutableStateOf(false) }
    var showAddHabit by rememberSaveable { mutableStateOf(false) }
    var showAddNote by rememberSaveable { mutableStateOf(false) }

    SwayTheme(
        dynamicColor = s.dynamicColor,
        solidIcons = s.solidIcons,
        expressiveHeader = s.expressiveHeader,
        bloomEnabled = s.bloomEnabled,
        amoled = s.amoled,
        fontPresetIndex = s.fontPresetIndex,
    ) {
        SideEffect { PetalHeaderState.enabled = s.expressiveHeader }

        SwayApp(
            store = store,
            onAddTask = { showAddTask = true },
            onAddHabit = { showAddHabit = true },
            onAddNote = { showAddNote = true },
        )

        if (showAddTask) {
            AddTaskDialog(
                onDismiss = { showAddTask = false },
                onAdd = { title, priority ->
                    store.addTask(title, priority)
                    showAddTask = false
                },
            )
        }
        if (showAddHabit) {
            AddHabitDialog(
                onDismiss = { showAddHabit = false },
                onAdd = { title, unit, target ->
                    store.addHabit(title, unit, target)
                    showAddHabit = false
                },
            )
        }
        if (showAddNote) {
            AddNoteDialog(
                onDismiss = { showAddNote = false },
                onAdd = { title, body ->
                    store.addNote(title, body)
                    showAddNote = false
                },
            )
        }
    }
}
