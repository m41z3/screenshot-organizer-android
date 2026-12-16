// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.m41z3.screenshotorganizer.ui.OrganizerScreen
import io.github.m41z3.screenshotorganizer.ui.OrganizerTheme

/** AppCompat wendet Sprache und helles oder dunkles Design auf allen Android-Versionen gleich an. */
class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as OrganizerApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle()
            OrganizerTheme(settings) { OrganizerScreen(viewModel, settings, app::updateSettings) }
        }
    }
}
