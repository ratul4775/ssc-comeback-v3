package com.ssccomeback.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.storage.OfflineStore
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.SSCComebackTheme
import com.ssccomeback.app.ui.screens.FitnessScreen
import com.ssccomeback.app.ui.screens.HomeScreen
import com.ssccomeback.app.ui.screens.MethodsScreen
import com.ssccomeback.app.ui.screens.RevisionScreen
import com.ssccomeback.app.ui.screens.RoutineScreen
import com.ssccomeback.app.ui.screens.SettingsScreen
import com.ssccomeback.app.ui.screens.StudyScreen
import com.ssccomeback.app.ui.screens.TimerAndStatsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Fast cold start: render first frame immediately, defer heavy alarm setup to IO thread
        val store = OfflineStore(this)
        val todayKey = store.todayKey()

        setContent {
            SSCComebackTheme {
                var tab by remember { mutableIntStateOf(0) }
                var overlayScreen by remember { mutableStateOf("none") } // "none", "settings", "routine", "hub"
                var routineInitialSection by remember { mutableIntStateOf(0) }
                var hubInitialSection by remember { mutableIntStateOf(0) }

                var settings by remember { mutableStateOf(store.loadSettings()) }
                var progress by remember { mutableStateOf(store.loadProgress()) }
                var revisions by remember { mutableStateOf(store.loadRevisions()) }
                var routineBlocks by remember { mutableStateOf(store.loadRoutineBlocks()) }
                var studyAlarms by remember { mutableStateOf(store.loadStudyAlarms()) }
                var studySessions by remember { mutableStateOf(store.loadStudySessions()) }
                var mistakes by remember { mutableStateOf(store.loadMistakes()) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    Toast.makeText(this, "Permissions updated", Toast.LENGTH_SHORT).show()
                }

                // Background initialization for instant launch speed
                LaunchedEffect(Unit) {
                    withContext(Dispatchers.IO) {
                        NotificationHelper.createChannels(this@MainActivity)
                        NotificationHelper.scheduleDailyAlarms(this@MainActivity, settings)
                        NotificationHelper.scheduleAllRoutineAlarms(this@MainActivity, routineBlocks)
                        NotificationHelper.scheduleAllStudyAlarms(this@MainActivity, studyAlarms)
                    }
                    val perms = buildList {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        add(Manifest.permission.CAMERA)
                    }
                    permissionLauncher.launch(perms.toTypedArray())
                }

                val tabs = listOf(
                    Triple("Home", Icons.Default.Home, 0),
                    Triple("Study", Icons.Default.Book, 1),
                    Triple("Revise", Icons.Default.Alarm, 2),
                    Triple("Methods", Icons.Default.AutoAwesome, 3),
                    Triple("Fitness", Icons.Default.FitnessCenter, 4)
                )

                val screenKey = if (overlayScreen != "none") overlayScreen else "tab_$tab"

                Scaffold(
                    containerColor = AppColors.Bg,
                    bottomBar = {
                        if (overlayScreen == "none") {
                            Box {
                                HorizontalDivider(thickness = 1.dp, color = AppColors.Hairline)
                                NavigationBar(containerColor = AppColors.NavBar) {
                                    tabs.forEach { (label, icon, idx) ->
                                        val selected = tab == idx
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { tab = idx },
                                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(21.dp)) },
                                            label = {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = AppColors.Red,
                                                selectedTextColor = AppColors.White,
                                                unselectedIconColor = AppColors.TextMuted,
                                                unselectedTextColor = AppColors.TextMuted,
                                                indicatorColor = AppColors.RedSoft
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.background(AppColors.Bg).padding(innerPadding)) {
                        AnimatedContent(
                            targetState = screenKey,
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 16 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -it / 20 })
                            },
                            label = "mainNav"
                        ) { target ->
                            when (target) {
                                "settings" -> SettingsScreen(
                                    settings = settings,
                                    onBack = { overlayScreen = "none" },
                                    onUpdateSettings = {
                                        settings = it
                                        store.saveSettings(it)
                                    },
                                    onRequestPermissions = {
                                        val perms = buildList {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                add(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            add(Manifest.permission.CAMERA)
                                        }
                                        permissionLauncher.launch(perms.toTypedArray())
                                    },
                                    onResetAll = {
                                        store.resetAll()
                                        settings = store.loadSettings()
                                        progress = store.loadProgress()
                                        revisions = store.loadRevisions()
                                        routineBlocks = store.loadRoutineBlocks()
                                        studyAlarms = store.loadStudyAlarms()
                                        studySessions = store.loadStudySessions()
                                        mistakes = store.loadMistakes()
                                        Toast.makeText(this@MainActivity, "All data reset", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                "routine" -> RoutineScreen(
                                    routineBlocks = routineBlocks,
                                    studyAlarms = studyAlarms,
                                    initialSection = routineInitialSection,
                                    onBack = { overlayScreen = "none" },
                                    onUpdateRoutine = {
                                        routineBlocks = it
                                        store.saveRoutineBlocks(it)
                                    },
                                    onUpdateAlarms = {
                                        studyAlarms = it
                                        store.saveStudyAlarms(it)
                                    }
                                )
                                "hub" -> TimerAndStatsScreen(
                                    settings = settings,
                                    sessions = studySessions,
                                    mistakes = mistakes,
                                    todayKey = todayKey,
                                    initialSection = hubInitialSection,
                                    onBack = { overlayScreen = "none" },
                                    onSaveSession = { s ->
                                        val updated = listOf(s) + studySessions
                                        studySessions = updated
                                        store.saveStudySessions(updated)
                                    },
                                    onUpdateMistakes = { m ->
                                        mistakes = m
                                        store.saveMistakes(m)
                                    }
                                )
                                "tab_1" -> StudyScreen(
                                    settings = settings,
                                    progress = progress,
                                    store = store,
                                    onProgressChange = {
                                        progress = it
                                        store.saveProgress(it)
                                    },
                                    onNoteSaved = {
                                        revisions = store.loadRevisions()
                                    }
                                )
                                "tab_2" -> RevisionScreen(
                                    revisions = revisions,
                                    onUpdateRevisions = {
                                        revisions = it
                                        store.saveRevisions(it)
                                    }
                                )
                                "tab_3" -> MethodsScreen(
                                    focusDoneToday = settings.dailyFocusDone,
                                    focusGoalToday = settings.dailyFocusGoal,
                                    onFocusSessionCompleted = {
                                        val u = settings.copy(dailyFocusDone = settings.dailyFocusDone + 1)
                                        settings = u
                                        store.saveSettings(u)
                                    }
                                )
                                "tab_4" -> FitnessScreen(
                                    settings = settings,
                                    onWorkoutDone = { id ->
                                        val u = settings.copy(completedWorkoutsToday = settings.completedWorkoutsToday + id)
                                        settings = u
                                        store.saveSettings(u)
                                        Toast.makeText(this@MainActivity, "Completed!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                else -> HomeScreen(
                                    settings = settings,
                                    progress = progress,
                                    revisions = revisions,
                                    routineBlocks = routineBlocks,
                                    studyAlarms = studyAlarms,
                                    studySessions = studySessions,
                                    mistakes = mistakes,
                                    todayKey = todayKey,
                                    onNavigate = { tab = it },
                                    onOpenRoutine = { section ->
                                        routineInitialSection = section
                                        overlayScreen = "routine"
                                    },
                                    onOpenHub = { section ->
                                        hubInitialSection = section
                                        overlayScreen = "hub"
                                    },
                                    onOpenSettings = { overlayScreen = "settings" },
                                    onAddWater = {
                                        val next = (settings.dailyWaterGlasses + 1).coerceAtMost(8)
                                        val u = settings.copy(dailyWaterGlasses = next)
                                        settings = u
                                        store.saveSettings(u)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
