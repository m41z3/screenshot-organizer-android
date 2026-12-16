// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.m41z3.screenshotorganizer.R

/** Seitenverhältnis der Vorschaubilder, etwa wie ein Handybildschirm. */
internal const val SCREEN_RATIO = 0.56f

@Composable
internal fun BackButton(onClick: () -> Unit) {
    IconButton(onClick) { Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back)) }
}

@Composable
internal fun LoadingIndicator() {
    val label = stringResource(R.string.loading)
    CircularProgressIndicator(Modifier.semantics { contentDescription = label })
}
