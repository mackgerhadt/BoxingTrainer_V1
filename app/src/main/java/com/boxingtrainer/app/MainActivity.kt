package com.boxingtrainer.app

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.boxingtrainer.app.data.Techniques
import com.boxingtrainer.app.timer.Sound
import com.boxingtrainer.app.timer.TimerViewModel
import com.boxingtrainer.app.ui.BoxingTheme
import com.boxingtrainer.app.ui.LibraryScreen
import com.boxingtrainer.app.ui.TechniqueScreen
import com.boxingtrainer.app.ui.TimerScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BoxingTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot()
                }
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("library", "Techniques", Icons.Default.List),
    Tab("timer", "Timer", Icons.Default.Notifications)
)

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    // Activity-scoped so the timer keeps running while you browse techniques.
    val timerVm: TimerViewModel = viewModel()
    val timerState by timerVm.state.collectAsState()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    // Keep the screen awake while a workout is running.
    val view = LocalView.current
    LaunchedEffect(timerState.running) { view.keepScreenOn = timerState.running }

    // Bell and beep sounds for the timer.
    val tone = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }
    DisposableEffect(Unit) { onDispose { tone.release() } }
    LaunchedEffect(Unit) {
        timerVm.sounds.collect { sound ->
            when (sound) {
                Sound.BELL_START -> tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 900)
                Sound.BELL_END -> tone.startTone(ToneGenerator.TONE_PROP_ACK, 700)
                Sound.WARNING -> tone.startTone(ToneGenerator.TONE_PROP_BEEP, 250)
                Sound.TICK -> tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (route == "library" || route == "timer") {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("library") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .statusBarsPadding()
        ) {
            NavHost(navController = nav, startDestination = "library") {
                composable("library") {
                    LibraryScreen(onOpen = { id -> nav.navigate("technique/$id") })
                }
                composable("timer") { TimerScreen(timerVm) }
                composable(
                    "technique/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType })
                ) { entry ->
                    val t = Techniques.byId(entry.arguments?.getString("id"))
                    if (t != null) TechniqueScreen(t, onBack = { nav.popBackStack() })
                }
            }
        }
    }
}
