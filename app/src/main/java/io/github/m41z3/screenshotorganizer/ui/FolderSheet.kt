// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.Folder
import io.github.m41z3.screenshotorganizer.data.newFolderPath

/** Ordnerauswahl. Dasselbe Feld sucht in vorhandenen Ordnern und legt neue an. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderSheet(
    imageCount: Int,
    folders: List<Folder>,
    recent: List<Folder>,
    similar: List<Folder>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(onDismiss, sheetState = sheetState) {
        FolderList(imageCount, folders, recent, similar, onSelect)
    }
}

@Composable
internal fun FolderList(
    imageCount: Int,
    folders: List<Folder>,
    recent: List<Folder>,
    similar: List<Folder>,
    onSelect: (String) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val query = input.trim()
    val matches = folders.filter { it.name.contains(query, ignoreCase = true) }
    val exists = folders.any { it.name.equals(query, ignoreCase = true) }
    val newPath = newFolderPath(query)
    val invalid = query.isNotEmpty() && !exists && newPath == null

    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.folder_title),
            Modifier.padding(horizontal = 24.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(imageCount(imageCount), Modifier.padding(horizontal = 24.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            label = { Text(stringResource(R.string.folder_hint)) },
            singleLine = true,
            isError = invalid,
            supportingText = if (invalid) ({ Text(stringResource(R.string.folder_invalid)) }) else null,
            trailingIcon = if (input.isEmpty()) null else ({
                IconButton(onClick = { input = "" }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear))
                }
            }),
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            if (query.isNotEmpty() && !exists && newPath != null) {
                item(key = "new") { NewFolderRow(query) { onSelect(newPath) } }
            }
            if (query.isEmpty()) {
                val others = recent - similar.toSet()
                if (similar.isNotEmpty()) {
                    header("similar", R.string.folder_similar)
                    items(similar, key = { "similar:${it.path}" }) { FolderRow(it, onSelect) }
                }
                if (others.isNotEmpty()) {
                    header("recent", R.string.folder_recent)
                    items(others, key = { "recent:${it.path}" }) { FolderRow(it, onSelect) }
                }
                if (similar.isNotEmpty() || others.isNotEmpty()) header("all", R.string.folder_all)
            }
            items(matches, key = { it.path }) { FolderRow(it, onSelect) }
        }
    }
}

private fun LazyListScope.header(key: String, text: Int) = item(key = "header:$key") {
    Text(
        stringResource(text),
        Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp).semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun FolderRow(folder: Folder, onSelect: (String) -> Unit) {
    ListItem(
        onClick = { onSelect(folder.path) },
        supportingContent = { Text(stringResource(R.string.folder_info, isolated(folder.parent), imageCount(folder.imageCount))) },
        leadingContent = { Thumbnail(folder.coverId, null, Modifier.size(48.dp).clip(MaterialTheme.shapes.small)) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.padding(horizontal = 8.dp),
    ) { Text(folder.name) }
}

@Composable
private fun NewFolderRow(name: String, onClick: () -> Unit) {
    ListItem(
        onClick = onClick,
        supportingContent = { Text(stringResource(R.string.folder_new_where)) },
        leadingContent = { Icon(painterResource(R.drawable.ic_add), null, Modifier.size(48.dp).padding(8.dp)) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.padding(horizontal = 8.dp),
    ) { Text(stringResource(R.string.folder_new, name)) }
}
