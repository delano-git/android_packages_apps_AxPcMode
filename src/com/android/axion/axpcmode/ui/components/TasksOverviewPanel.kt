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

import android.graphics.Bitmap
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.android.axion.axpcmode.R
import com.android.axion.axpcmode.ui.components.taskbar.fetchTaskThumbnail
import com.android.axion.axpcmode.utils.OverviewTask

private val CARD_HEADER_HEIGHT = 44.dp
private val CARD_GAP = 24.dp
private val MIN_PREVIEW_HEIGHT = 140.dp
private val MAX_PREVIEW_HEIGHT = 380.dp
private val PREVIEW_HEIGHT_STEP = 8.dp
private const val MIN_ASPECT_RATIO = 0.6f
private const val MAX_ASPECT_RATIO = 2.2f

@Composable
fun TasksOverviewPanel(
    tasks: List<OverviewTask>,
    wallpaper: Bitmap?,
    onTaskClick: (OverviewTask) -> Unit,
    onTaskClose: (OverviewTask) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val scale = remember { Animatable(0.96f) }
    val view = LocalView.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        scale.animateTo(1f, tween(durationMillis = 250))
    }

    DisposableEffect(view) {
        val dispatcher = view.findOnBackInvokedDispatcher()
        val callback = OnBackInvokedCallback { currentOnDismiss() }
        dispatcher?.registerOnBackInvokedCallback(
            OnBackInvokedDispatcher.PRIORITY_DEFAULT,
            callback,
        )
        onDispose { dispatcher?.unregisterOnBackInvokedCallback(callback) }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .onPreviewKeyEvent { event ->
                    if (event.key == Key.Escape || event.key == Key.Back) {
                        if (event.type == KeyEventType.KeyUp) onDismiss()
                        true
                    } else {
                        false
                    }
                }
                .focusRequester(focusRequester)
                .focusable()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
    ) {
        if (wallpaper != null) {
            Image(
                bitmap = remember(wallpaper) { wallpaper.asImageBitmap() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(32.dp),
            )
        }
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
        )

        if (tasks.isEmpty()) {
            EmptyOverview(modifier = Modifier.align(Alignment.Center))
        } else {
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .padding(start = 48.dp, top = 32.dp, end = 48.dp, bottom = 16.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TaskRows(
                    tasks = tasks,
                    onTaskClick = onTaskClick,
                    onTaskClose = onTaskClose,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
                FilledTonalButton(onClick = onClearAll, shape = CircleShape) {
                    Icon(
                        imageVector = Icons.Default.ClearAll,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.task_overview_clear_all),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyOverview(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(80.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.ClearAll,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
        Text(
            text = stringResource(R.string.task_overview_no_active_tasks),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun TaskRows(
    tasks: List<OverviewTask>,
    onTaskClick: (OverviewTask) -> Unit,
    onTaskClose: (OverviewTask) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val previewHeight =
            remember(tasks, availableWidth, availableHeight) {
                fitPreviewHeight(tasks, availableWidth, availableHeight)
            }
        val rows =
            remember(tasks, availableWidth, previewHeight) {
                splitIntoRows(tasks, availableWidth, previewHeight)
            }

        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = availableHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(CARD_GAP, Alignment.CenterVertically),
        ) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(CARD_GAP)) {
                    row.forEach { task ->
                        key(task.app.taskId) {
                            TaskCard(
                                task = task,
                                width = task.previewWidth(previewHeight, availableWidth),
                                previewHeight = previewHeight,
                                onClick = { onTaskClick(task) },
                                onClose = { onTaskClose(task) },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun OverviewTask.previewWidth(previewHeight: Dp, availableWidth: Dp): Dp =
    minOf(
        previewHeight * aspectRatio.coerceIn(MIN_ASPECT_RATIO, MAX_ASPECT_RATIO),
        availableWidth,
    )

private fun splitIntoRows(
    tasks: List<OverviewTask>,
    availableWidth: Dp,
    previewHeight: Dp,
): List<List<OverviewTask>> {
    val rows = mutableListOf<MutableList<OverviewTask>>()
    var rowWidth = 0.dp
    tasks.forEach { task ->
        val width = task.previewWidth(previewHeight, availableWidth)
        if (rows.isEmpty() || rowWidth + CARD_GAP + width > availableWidth) {
            rows.add(mutableListOf(task))
            rowWidth = width
        } else {
            rows.last().add(task)
            rowWidth += CARD_GAP + width
        }
    }
    return rows
}

private fun fitPreviewHeight(
    tasks: List<OverviewTask>,
    availableWidth: Dp,
    availableHeight: Dp,
): Dp {
    var height = MAX_PREVIEW_HEIGHT
    while (height > MIN_PREVIEW_HEIGHT) {
        val rowCount = splitIntoRows(tasks, availableWidth, height).size
        val neededHeight = (height + CARD_HEADER_HEIGHT) * rowCount + CARD_GAP * (rowCount - 1)
        if (neededHeight <= availableHeight) return height
        height -= PREVIEW_HEIGHT_STEP
    }
    return MIN_PREVIEW_HEIGHT
}

@Composable
private fun TaskCard(
    task: OverviewTask,
    width: Dp,
    previewHeight: Dp,
    onClick: () -> Unit,
    onClose: () -> Unit,
) {
    val app = task.app
    val icon = remember(app.taskId) { app.icon.toBitmap().asImageBitmap() }
    val snapshot by
        produceState<Bitmap?>(initialValue = null, app.taskId) {
            value = fetchTaskThumbnail(app.taskId, task.isVisible)
        }

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 6.dp,
        border =
            if (isHovered || isFocused) BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
            else null,
        modifier = Modifier.width(width),
    ) {
        Column {
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(CARD_HEADER_HEIGHT)
                        .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription =
                            stringResource(R.string.task_overview_close_task_format, app.label),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(previewHeight)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center,
            ) {
                val preview = snapshot
                if (preview != null) {
                    Image(
                        bitmap = remember(preview) { preview.asImageBitmap() },
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Image(
                        bitmap = icon,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
        }
    }
}
