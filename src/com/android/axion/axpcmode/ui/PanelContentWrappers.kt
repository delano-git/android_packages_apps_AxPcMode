/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axpcmode.ui

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.android.axion.axpcmode.R
import com.android.axion.axpcmode.services.CalendarWeatherRepository
import com.android.axion.axpcmode.services.MediaRepository
import com.android.axion.axpcmode.ui.components.*
import com.android.axion.axpcmode.ui.theme.AxPcModeTheme
import com.android.axion.axpcmode.utils.AppUtils
import com.android.axion.axpcmode.utils.OverviewTask
import com.android.axion.axpcmode.utils.OverviewTasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun OverlayStartMenu(
    viewModel: PcModeLauncherViewModel,
    contextMenuState: ContextMenuState,
    maxHeight: Dp,
) {
    val context = LocalContext.current
    val displayId = LocalTargetDisplayId.current
    val allApps by viewModel.allApps.collectAsState()
    val pinnedApps by viewModel.pinnedApps.collectAsState()
    val desktopApps by viewModel.desktopApps.collectAsState()

    var windowOffset by remember { mutableStateOf(Offset.Zero) }
    val imeHeight = with(LocalDensity.current) { WindowInsets.ime.getBottom(this).toDp() }

    AxPcModeTheme {
        CompositionLocalProvider(
            LocalContextMenuState provides contextMenuState,
            LocalWindowScreenOffset provides windowOffset,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                        )
                        .imePadding()
                        .onGloballyPositioned { coords ->
                            windowOffset = coords.positionOnScreen()
                        },
            ) {
                StartMenu(
                    allApps = allApps,
                    pinnedApps = pinnedApps,
                    desktopApps = desktopApps,
                    onAppClick = { app ->
                        AppUtils.launchApp(context, app.packageName, app.className, displayId)
                        viewModel.dismissAllPanels()
                    },
                    onAddToDesktop = { app ->
                        AppUtils.addAppToDesktop(context, app.packageName)
                        viewModel.onRefreshDesktopApps?.invoke()
                        viewModel.dismissAllPanels()
                    },
                    onRemoveFromDesktop = { app ->
                        AppUtils.removeAppFromDesktop(context, app.packageName)
                        viewModel.onRefreshDesktopApps?.invoke()
                        viewModel.dismissAllPanels()
                    },
                    onAddToTaskbar = { app ->
                        val isPinned = pinnedApps.any { p -> p.packageName == app.packageName }
                        if (isPinned) {
                            AppUtils.unpinApp(context, app.packageName)
                        } else {
                            AppUtils.pinApp(context, app.packageName)
                        }
                        viewModel.onRefreshPinnedApps?.invoke()
                        viewModel.dismissAllPanels()
                    },
                    onDismiss = { viewModel.dismissAllPanels() },
                    onExitPcMode = { viewModel.onExitPcMode?.invoke() },
                    height = minOf(600.dp, maxHeight - imeHeight).coerceAtLeast(200.dp),
                    modifier =
                        Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
        }
    }
}

@Composable
fun OverlayTasksOverview(viewModel: PcModeLauncherViewModel) {
    val context = LocalContext.current
    val displayId = LocalTargetDisplayId.current
    val runningApps by viewModel.runningApps.collectAsState()
    val wallpaper by viewModel.wallpaperBitmap.collectAsState()

    var closedTaskIds by remember { mutableStateOf(emptySet<Int>()) }
    val loadedTasks by
        produceState<List<OverviewTask>?>(initialValue = null, runningApps, displayId) {
            value = withContext(Dispatchers.IO) { OverviewTasks.load(context, displayId) }
        }
    val tasks =
        remember(loadedTasks, closedTaskIds) {
            loadedTasks?.filter { it.app.taskId !in closedTaskIds }
        }

    AxPcModeTheme {
        if (tasks != null) {
            TasksOverviewPanel(
                tasks = tasks,
                wallpaper = wallpaper,
                onTaskClick = { task ->
                    OverviewTasks.bringToFront(context, task, displayId)
                    viewModel.dismissAllPanels()
                },
                onTaskClose = { task ->
                    closedTaskIds = closedTaskIds + task.app.taskId
                    OverviewTasks.close(task)
                    if (tasks.size == 1) viewModel.dismissAllPanels()
                },
                onClearAll = {
                    tasks.forEach { OverviewTasks.close(it) }
                    viewModel.dismissAllPanels()
                },
                onDismiss = { viewModel.dismissAllPanels() },
            )
        }
    }
}

@Composable
fun OverlayQuickSettings(viewModel: PcModeLauncherViewModel, qsViewModel: QuickSettingsViewModel) {
    AxPcModeTheme {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.End)
            ),
        ) {
            QuickSettingsPanel(
                viewModel = qsViewModel,
                onExitPcMode = { viewModel.onExitPcMode?.invoke() },
                targetDisplayId = LocalTargetDisplayId.current,
            )
        }
    }
}

@Composable
fun OverlayQuickSettingsEditor(viewModel: QuickSettingsViewModel) {
    val qsTiles by viewModel.qsTiles.collectAsState()
    val availableTiles by viewModel.availableTiles.collectAsState()
    val configuration = LocalConfiguration.current
    val safeMaxHeight = (configuration.screenHeightDp - 116).dp

    AxPcModeTheme {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = safeMaxHeight).padding(12.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shadowElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(id = R.string.edit_tiles),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Button(onClick = { viewModel.toggleEditMode() }, shape = CircleShape) {
                        Icon(
                            Icons.Rounded.Done,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                QsTileEditor(
                    viewModel = viewModel,
                    qsTiles = qsTiles,
                    availableTiles = availableTiles,
                )
            }
        }
    }
}

@Composable
fun OverlayNotificationPanel() {
    AxPcModeTheme {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.End)
            ),
        ) {
            NotificationPanel()
        }
    }
}

@Composable
fun OverlayCalendarPanel(calendarWeatherRepository: CalendarWeatherRepository) {
    AxPcModeTheme {
        Box(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.Start)
            ),
        ) {
            CalendarWeatherPanel(
                repository = calendarWeatherRepository,
                modifier =
                    Modifier.padding(start = 12.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
            )
        }
    }
}

@Composable
fun OverlayMediaPlayer(viewModel: PcModeLauncherViewModel, mediaRepository: MediaRepository) {
    AxPcModeTheme {
        Box(
            contentAlignment = Alignment.TopEnd,
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.End)
            ),
        ) {
            MediaPlayerCard(
                mediaRepository = mediaRepository,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 16.dp, end = 12.dp),
            )
        }
    }
}

@Composable
fun OverlayContextMenu(contextMenuState: ContextMenuState) {
    AxPcModeTheme {
        CompositionLocalProvider(LocalContextMenuState provides contextMenuState) {
            ContextMenuOverlay()
        }
    }
}
