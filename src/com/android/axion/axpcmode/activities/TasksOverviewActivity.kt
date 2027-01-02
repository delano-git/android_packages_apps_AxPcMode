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

package com.android.axion.axpcmode.activities

import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.activity.ComponentActivity
import com.android.axion.axpcmode.ui.PcModeLauncherViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint(ComponentActivity::class)
class TasksOverviewActivity : Hilt_TasksOverviewActivity() {

    @Inject lateinit var viewModel: PcModeLauncherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pcModeEnabled =
            Settings.Secure.getIntForUser(
                contentResolver,
                "ax_pc_mode",
                0,
                UserHandle.USER_CURRENT,
            ) == 1
        if (pcModeEnabled) {
            viewModel.toggleTasksOverview()
        }
        finish()
    }
}
