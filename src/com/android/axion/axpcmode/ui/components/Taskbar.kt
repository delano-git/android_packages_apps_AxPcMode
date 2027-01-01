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

package com.android.axion.axpcmode.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.axion.axpcmode.ui.components.taskbar.*
import com.android.axion.axpcmode.utils.AppInfo

private val NAVIGATION_WIDTH = 132.dp

@Composable
fun Taskbar(
    pinnedApps: List<AppInfo>,
    runningApps: List<AppInfo>,
    focusedPackage: String?,
    isStartMenuOpen: Boolean,
    onStartClick: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRecentsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pinnedPackageNames = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val unpinnedRunningApps =
        remember(runningApps, pinnedPackageNames) {
            runningApps.filter { !pinnedPackageNames.contains(it.packageName) }
        }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.97f),
        modifier = modifier.fillMaxWidth().height(56.dp),
    ) {
        BoxWithConstraints(
            modifier =
                Modifier.fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 8.dp)
        ) {
            val appsMaxWidth = (maxWidth - NAVIGATION_WIDTH * 2).coerceAtLeast(160.dp)

            TaskbarNavigation(
                onBackClick = onBackClick,
                onHomeClick = onHomeClick,
                onRecentsClick = onRecentsClick,
                modifier = Modifier.align(Alignment.CenterStart),
            )

            Row(
                modifier =
                    Modifier.align(Alignment.Center).fillMaxHeight().widthIn(max = appsMaxWidth),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StartButton(isOpen = isStartMenuOpen, onClick = onStartClick)

                if (pinnedApps.isNotEmpty() || unpinnedRunningApps.isNotEmpty()) {
                    TaskbarDivider()
                }

                Row(
                    modifier =
                        Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    pinnedApps.forEach { app ->
                        val runningTask = runningApps.find { it.packageName == app.packageName }
                        val appToUse = runningTask ?: app

                        TaskbarIcon(
                            app = appToUse,
                            isRunning = runningTask != null,
                            isInFront = appToUse.packageName == focusedPackage,
                            isPinned = true,
                            pinnedCount = pinnedApps.size,
                            onClick = { onAppClick(appToUse) },
                        )
                    }

                    if (pinnedApps.isNotEmpty() && unpinnedRunningApps.isNotEmpty()) {
                        TaskbarDivider()
                    }

                    unpinnedRunningApps.forEach { app ->
                        TaskbarIcon(
                            app = app,
                            isRunning = true,
                            isInFront = app.packageName == focusedPackage,
                            isPinned = false,
                            pinnedCount = pinnedApps.size,
                            onClick = { onAppClick(app) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StartButton(isOpen: Boolean, onClick: () -> Unit) {
    val containerColor by
        animateColorAsState(
            if (isOpen) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondaryContainer,
            label = "start_container",
        )
    val contentColor by
        animateColorAsState(
            if (isOpen) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondaryContainer,
            label = "start_content",
        )

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier.size(width = 60.dp, height = 38.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            AxionLogo(
                modifier = Modifier.size(20.dp),
                backgroundColor = contentColor,
                letterColor = containerColor,
            )
        }
    }
}
