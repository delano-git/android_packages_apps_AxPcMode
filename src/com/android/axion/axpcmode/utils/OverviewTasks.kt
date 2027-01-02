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

package com.android.axion.axpcmode.utils

import android.app.ActivityManager
import android.app.ActivityTaskManager
import android.app.WindowConfiguration
import android.content.Context
import android.hardware.display.DisplayManager
import android.util.Log
import android.view.Display

data class OverviewTask(
    val app: AppInfo,
    val aspectRatio: Float,
    val isFreeform: Boolean,
    val isInWindowDisplay: Boolean,
    val isVisible: Boolean,
)

object OverviewTasks {
    private const val TAG = "OverviewTasks"
    private const val WINDOW_DISPLAY_PREFIX = "axion-freeform:"
    private const val MAX_TASKS = 50
    private const val DEFAULT_ASPECT_RATIO = 1.5f

    private val EXCLUDED_PACKAGES =
        setOf(
            "com.android.systemui",
            "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
        )

    fun load(context: Context, displayId: Int): List<OverviewTask> {
        val pm = context.packageManager
        val windowDisplayIds =
            if (displayId == Display.DEFAULT_DISPLAY) getWindowDisplayIds(context) else emptySet()
        val tasks =
            try {
                ActivityTaskManager.getService()
                    .getTasks(MAX_TASKS, false, false, Display.INVALID_DISPLAY)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load tasks", e)
                return emptyList()
            }

        return tasks.mapNotNull { task ->
            val isInWindowDisplay = task.displayId in windowDisplayIds
            if (task.displayId != displayId && !isInWindowDisplay) return@mapNotNull null

            val component = task.baseActivity ?: task.topActivity ?: return@mapNotNull null
            val pkg = component.packageName
            val config = task.configuration.windowConfiguration
            if (
                pkg == context.packageName ||
                    pkg in EXCLUDED_PACKAGES ||
                    config.activityType == WindowConfiguration.ACTIVITY_TYPE_HOME ||
                    config.activityType == WindowConfiguration.ACTIVITY_TYPE_RECENTS
            ) {
                return@mapNotNull null
            }

            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                val bounds = config.bounds
                OverviewTask(
                    app =
                        AppInfo(
                            packageName = pkg,
                            className = component.className,
                            label = pm.getApplicationLabel(appInfo).toString(),
                            icon = pm.getApplicationIcon(appInfo),
                            taskId = task.taskId,
                        ),
                    aspectRatio =
                        if (bounds.isEmpty) DEFAULT_ASPECT_RATIO
                        else bounds.width().toFloat() / bounds.height(),
                    isFreeform =
                        config.windowingMode == WindowConfiguration.WINDOWING_MODE_FREEFORM,
                    isInWindowDisplay = isInWindowDisplay,
                    isVisible = task.isVisible,
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun getWindowDisplayIds(context: Context): Set<Int> =
        context
            .getSystemService(DisplayManager::class.java)
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED)
            .filter { it.uniqueId?.startsWith(WINDOW_DISPLAY_PREFIX) == true }
            .map { it.displayId }
            .toSet()

    fun bringToFront(context: Context, task: OverviewTask, displayId: Int) {
        if (task.isInWindowDisplay) {
            AppUtils.launchAppInFreeform(
                context,
                task.app.packageName,
                task.app.className,
                displayId,
            )
            return
        }
        val flags = if (task.isFreeform) 0 else ActivityManager.MOVE_TASK_WITH_HOME
        try {
            context
                .getSystemService(ActivityManager::class.java)
                .moveTaskToFront(task.app.taskId, flags)
        } catch (e: Exception) {
            AppUtils.launchApp(context, task.app.packageName, task.app.className, displayId)
        }
    }

    fun close(task: OverviewTask) {
        try {
            ActivityTaskManager.getService().removeTask(task.app.taskId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to close ${task.app.packageName}", e)
        }
    }
}
