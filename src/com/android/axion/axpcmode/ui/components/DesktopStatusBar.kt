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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.axion.axpcmode.services.NotificationRepository
import com.android.axion.axpcmode.ui.components.taskbar.TaskbarBatteryIcon
import com.android.axion.axpcmode.ui.components.taskbar.TaskbarSystemState
import com.android.axion.axpcmode.ui.components.taskbar.VerticalBatteryBar
import com.android.axion.axpcmode.ui.components.taskbar.rememberTaskbarSystemState

val STATUS_BAR_HEIGHT = 36.dp

private val ActiveContentColor = Color(0xFF1B1B1F)

@Composable
fun DesktopStatusBar(
    isOnDesktop: Boolean,
    hasMedia: Boolean,
    isCalendarOpen: Boolean,
    isMediaOpen: Boolean,
    isNotificationsOpen: Boolean,
    isQuickSettingsOpen: Boolean,
    onClockClick: () -> Unit,
    onMediaClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTaskbarSystemState()
    val hasNotifications by remember {
        derivedStateOf { NotificationRepository.getGroupedNotifications().isNotEmpty() }
    }
    val scrim =
        if (isOnDesktop) {
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent))
        } else {
            Brush.verticalGradient(
                listOf(Color.Black.copy(alpha = 0.75f), Color.Black.copy(alpha = 0.75f))
            )
        }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(STATUS_BAR_HEIGHT)
                .background(scrim)
                .windowInsetsPadding(
                    WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal)
                )
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        StatusBarButton(isActive = isCalendarOpen, onClick = onClockClick) { color ->
            StatusBarText(text = state.currentTime, color = color)
            StatusBarText(text = state.currentDate, color = color)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (hasMedia) {
            StatusBarButton(isActive = isMediaOpen, onClick = onMediaClick) { color ->
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Media",
                    modifier = Modifier.size(16.dp),
                    tint = color,
                )
            }
        }

        StatusBarButton(isActive = isNotificationsOpen, onClick = onNotificationClick) { color ->
            Icon(
                imageVector =
                    if (hasNotifications) Icons.Rounded.Notifications
                    else Icons.Rounded.NotificationsNone,
                contentDescription = "Notifications",
                modifier = Modifier.size(16.dp),
                tint = color,
            )
        }

        StatusBarButton(isActive = isQuickSettingsOpen, onClick = onQuickSettingsClick) { color ->
            StatusBarIndicators(state = state, color = color)
        }
    }
}

@Composable
private fun StatusBarButton(
    isActive: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.(Color) -> Unit,
) {
    Row(
        modifier =
            Modifier.height(28.dp)
                .clip(CircleShape)
                .background(if (isActive) Color.White else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        content(if (isActive) ActiveContentColor else Color.White)
    }
}

@Composable
private fun StatusBarText(text: String, color: Color) {
    Text(
        text = text,
        style =
            MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        color = color,
        maxLines = 1,
    )
}

@Composable
private fun StatusBarIndicators(state: TaskbarSystemState, color: Color) {
    if (state.isBtEnabled) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Bluetooth,
                contentDescription = "Bluetooth",
                modifier = Modifier.size(16.dp),
                tint = color,
            )
            if (state.bluetoothBatteryLevel > -1) {
                VerticalBatteryBar(
                    level = state.bluetoothBatteryLevel,
                    modifier = Modifier.size(6.dp, 14.dp),
                    color = color,
                )
            }
        }
    }

    if (state.isWifiEnabled) {
        Icon(
            imageVector = if (state.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
            contentDescription = "WiFi",
            modifier = Modifier.size(16.dp),
            tint = if (state.isWifiConnected) color else color.copy(alpha = 0.5f),
        )
    }

    if (state.isSimPresent) {
        if (
            state.isMobileDataEnabled &&
                !state.isWifiEnabled &&
                state.mobileDataType.isNotEmpty()
        ) {
            val hasNoService =
                state.mobileDataType.equals("No Internet", ignoreCase = true) ||
                    state.mobileDataType.equals("No Service", ignoreCase = true)
            StatusBarText(text = if (hasNoService) "X" else state.mobileDataType, color = color)
        }
        SignalIcon(
            level = state.mobileDataLevel,
            modifier = Modifier.size(16.dp),
            color = color,
        )
    }

    TaskbarBatteryIcon(
        level = state.batteryLevel,
        isCharging = state.isCharging,
        modifier = Modifier.size(32.dp, 15.dp),
        contentColor = color,
    )
}
