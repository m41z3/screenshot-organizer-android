// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.Manifest.permission.ACCESS_MEDIA_LOCATION
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.m41z3.screenshotorganizer.R

enum class AccessLevel { None, Partial, Full }

class ImageAccess(val level: AccessLevel, val request: () -> Unit)

/** Aktueller Stand der Bildberechtigung, auch nach einer Änderung in den Einstellungen. */
@Composable
fun rememberImageAccess(): ImageAccess {
    val context = LocalContext.current
    var level by remember { mutableStateOf(accessLevel(context)) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { level = accessLevel(context) }
    LifecycleResumeEffect(context) {
        level = accessLevel(context)
        onPauseOrDispose { }
    }
    return ImageAccess(level) { launcher.launch(permissions()) }
}

private fun permissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE ->
        arrayOf(READ_MEDIA_IMAGES, READ_MEDIA_VISUAL_USER_SELECTED, ACCESS_MEDIA_LOCATION)
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(READ_MEDIA_IMAGES, ACCESS_MEDIA_LOCATION)
    else -> arrayOf(READ_EXTERNAL_STORAGE, ACCESS_MEDIA_LOCATION)
}

private fun accessLevel(context: Context): AccessLevel {
    fun granted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PERMISSION_GRANTED
    val full = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) READ_MEDIA_IMAGES else READ_EXTERNAL_STORAGE
    return when {
        granted(full) -> AccessLevel.Full
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            granted(READ_MEDIA_VISUAL_USER_SELECTED) -> AccessLevel.Partial
        else -> AccessLevel.None
    }
}

@Composable
fun PermissionScreen(access: ImageAccess) {
    val context = LocalContext.current
    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.permission_title), Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(stringResource(R.string.permission_text), style = MaterialTheme.typography.bodyLarge)
            if (access.level == AccessLevel.Partial) {
                Text(
                    stringResource(R.string.permission_partial),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Button(onClick = access.request) { Text(stringResource(R.string.permission_grant)) }
            // Nach zweimaligem Ablehnen zeigt Android keinen Dialog mehr, dann helfen nur die Einstellungen.
            TextButton(onClick = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(context)))
            }) { Text(stringResource(R.string.permission_settings)) }
        }
    }
}

internal fun packageUri(context: Context): Uri = "package:${context.packageName}".toUri()
