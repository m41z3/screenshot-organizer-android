// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.m41z3.screenshotorganizer.MainViewModel
import io.github.m41z3.screenshotorganizer.OrganizerApp
import io.github.m41z3.screenshotorganizer.Message
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.Session
import io.github.m41z3.screenshotorganizer.data.Settings
import io.github.m41z3.screenshotorganizer.data.groupIntoSessions
import io.github.m41z3.screenshotorganizer.data.similarFolders
import io.github.m41z3.screenshotorganizer.data.similarTo
import java.time.Duration

private enum class Page { Main, Settings, Licenses }

/** Wurzel der Oberfläche: Einstellungen oder der eigentliche Ablauf. */
@Composable
fun OrganizerScreen(viewModel: MainViewModel, settings: Settings, onSettingsChange: (Settings) -> Unit) {
    var page by rememberSaveable { mutableStateOf(Page.Main) }
    // Bleibt hier oben, damit die Liste nach den Einstellungen an derselben Stelle steht.
    val listState = rememberLazyListState()
    when (page) {
        Page.Main -> MainPage(viewModel, settings, onSettingsChange, listState) { page = Page.Settings }
        Page.Settings -> {
            BackHandler { page = Page.Main }
            SettingsScreen(
                settings, onSettingsChange, { page = Page.Licenses }, { page = Page.Main },
                textRecognitionSupported = viewModel.textRecognition.supported,
            )
        }
        Page.Licenses -> {
            BackHandler { page = Page.Settings }
            LicensesScreen { page = Page.Settings }
        }
    }
}

/** Berechtigung, Sitzungsliste oder eine einzelne Sitzung. */
@Composable
private fun MainPage(
    viewModel: MainViewModel,
    settings: Settings,
    onSettingsChange: (Settings) -> Unit,
    listState: LazyListState,
    onSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val access = rememberImageAccess()

    if (access.level != AccessLevel.Full) {
        PermissionScreen(access)
        return
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }
    NotificationRequest(settings.textRecognition && viewModel.textRecognition.supported)

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { viewModel.onConsentResult(it.resultCode == Activity.RESULT_OK) }
    LaunchedEffect(state.consent) {
        state.consent?.let {
            viewModel.onConsentShown()
            consentLauncher.launch(IntentSenderRequest.Builder(it).build())
        }
    }

    var openSessionId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Die Bilder der offenen Sitzung. Daran wird sie wiedererkannt, wenn ihr erstes Bild verschoben
    // wurde oder nach dem Rückgängigmachen zurückkommt.
    var openIds by rememberSaveable { mutableStateOf(LongArray(0)) }
    var travel by rememberSaveable(stateSaver = Travel.Saver) { mutableStateOf(null) }
    val selection = rememberSaveable(saver = Selection.Saver) { Selection() }
    val byId = remember(state.all) { state.all.associateBy { it.id } }
    var toMove by remember { mutableStateOf<List<Screenshot>>(emptyList()) }
    // Null, solange die Suche geschlossen ist.
    var searchQuery by rememberSaveable { mutableStateOf<String?>(null) }
    val canSearch = settings.textRecognition && viewModel.textRecognition.supported
    val openSession = openSessionId?.let { id ->
        state.sessions.find { it.id == id }
            ?: state.sessions.maxByOrNull { session -> session.screenshots.count { it.id in openIds } }
                ?.takeIf { session -> session.screenshots.any { it.id in openIds } }
    }
    LaunchedEffect(openSession) {
        if (openSession != null) {
            openSessionId = openSession.id
            openIds = openSession.screenshots.map { it.id }.toLongArray()
        }
    }
    // Ist die ganze Sitzung verschoben, wartet sie nur, solange es noch rückgängig gemacht werden kann.
    val waiting = state.loading || state.moving || state.message != null
    LaunchedEffect(openSession == null, waiting) {
        if (openSession == null && !waiting) openSessionId = null
    }

    // Nach dem Verschieben soll nichts weiter zum Verschieben vorgemerkt sein.
    LaunchedEffect(state.message) { if (state.message is Message.Moved) selection.forgetSorted(byId) }

    Box(Modifier.fillMaxSize()) {
        val journey = travel
        val current = journey?.let { byId[it.currentId] }
        if (journey != null && current != null) {
            TravelTheme(settings) {
                TravelPage(
                    travel = journey,
                    current = current,
                    all = state.all,
                    byId = byId,
                    openSession = openSession,
                    gapMinutes = settings.sessionGapMinutes,
                    moving = state.moving,
                    selection = selection,
                    onMove = { toMove = it },
                    onBack = { travel = null },
                )
            }
        } else if (searchQuery != null && canSearch) {
            BackHandler { searchQuery = null }
            SearchScreen(
                query = searchQuery.orEmpty(),
                onQueryChange = { searchQuery = it },
                all = state.all,
                recognition = viewModel.textRecognition,
                previewSize = settings.previewSize,
                onOpen = { travel = Travel(it.id) },
                onBack = { searchQuery = null },
            )
        } else if (openSession == null) {
            SessionsScreen(
                state = state,
                listState = listState,
                settings = settings,
                onGapChange = { onSettingsChange(settings.copy(sessionGapMinutes = it)) },
                onSettings = onSettings,
                onOpen = {
                    selection.clear()
                    openSessionId = it.id
                    openIds = it.screenshots.map { shot -> shot.id }.toLongArray()
                },
                onMove = { toMove = it.screenshots },
                onRetry = viewModel::refresh,
                onDismissHint = viewModel::dismissManageMediaHint,
                onSearch = if (canSearch) ({ searchQuery = "" }) else null,
            )
        } else {
            BackHandler { openSessionId = null }
            SessionScreen(
                session = openSession,
                previewSize = settings.previewSize,
                moving = state.moving,
                selection = selection,
                onBack = { openSessionId = null },
                onOpen = { travel = Travel(it.id) },
                onMove = { toMove = it },
            )
        }
        MessageBar(state.message, viewModel, Modifier.align(Alignment.BottomCenter))
    }

    if (toMove.isNotEmpty()) {
        FolderSheet(
            imageCount = toMove.size,
            folders = state.folders,
            recent = state.recentFolders,
            similar = remember(toMove, state.all) { similarFolders(toMove, state.all, state.folders) },
            onDismiss = { toMove = emptyList() },
            onSelect = { path ->
                viewModel.move(toMove, path)
                toMove = emptyList()
            },
        )
    }
}

/** Große Ansicht oder Reiseverlauf. Beide teilen sich die Auswahl mit der Sitzung. */
@Composable
private fun TravelPage(
    travel: Travel,
    current: Screenshot,
    all: List<Screenshot>,
    byId: Map<Long, Screenshot>,
    openSession: Session?,
    gapMinutes: Int,
    moving: Boolean,
    selection: Selection,
    onMove: (List<Screenshot>) -> Unit,
    onBack: () -> Unit,
) {
    // Bilder ohne App haben keine ähnlichen, dann entscheidet das Bild selbst.
    val similar = remember(all, current.app ?: current.id) { similarTo(current, all) }
    // Aus dem Verlauf geöffnet, führt Zurück wieder in den Verlauf.
    val back = {
        if (travel.fromTrail) {
            travel.fromTrail = false
            travel.showTrail = true
        } else {
            onBack()
        }
    }
    if (travel.showTrail) {
        val close = {
            travel.fromTrail = false
            travel.showTrail = false
        }
        BackHandler(onBack = close)
        TrailScreen(
            shots = travel.trail.mapNotNull(byId::get),
            all = all,
            moving = moving,
            selection = selection,
            missing = similar.filter { it.id !in travel.trail },
            onAdd = { missing -> travel.add(missing.map { it.id }) },
            onVisit = {
                travel.visit(it.id)
                travel.fromTrail = true
                travel.showTrail = false
            },
            onMove = onMove,
            onBack = close,
        )
        return
    }
    BackHandler(onBack = back)
    // Wer in einer anderen Zeit landet, blättert dort durch die Sitzung, zu der das Bild gehört.
    val sessions = remember(all, gapMinutes) { groupIntoSessions(all, Duration.ofMinutes(gapMinutes.toLong())) }
    val session = openSession?.takeIf { current in it.screenshots } ?: sessions.first { current in it.screenshots }
    TravelScreen(
        travel = travel,
        start = byId[travel.startId],
        current = current,
        session = session.screenshots,
        similar = similar,
        selected = current in selection,
        onToggle = { selection.toggle(current) },
        onBack = back,
    )
}

@Composable
private fun MessageBar(message: Message?, viewModel: MainViewModel, modifier: Modifier) {
    val host = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        val text = when (message) {
            is Message.Moved ->
                if (message.failed == 0) {
                    resources.getQuantityString(R.plurals.moved, message.count, message.count, message.folder)
                } else {
                    resources.getString(R.string.moved_partly, message.count, message.failed)
                }
            Message.Undone -> resources.getString(R.string.undone)
            Message.Cancelled -> resources.getString(R.string.move_cancelled)
            Message.TooMany -> resources.getString(R.string.too_many, MainViewModel.MAX_IMAGES)
        }
        val canUndo = message is Message.Moved && message.canUndo
        val result = host.showSnackbar(
            message = text,
            actionLabel = if (canUndo) resources.getString(R.string.undo) else null,
            withDismissAction = true,
            duration = if (canUndo) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        viewModel.onMessageShown()
        if (result == SnackbarResult.ActionPerformed) viewModel.undo()
    }
    SnackbarHost(host, modifier.navigationBarsPadding()) { data ->
        // Close with the X button or by swiping sideways, so the next move need not wait.
        key(data) {
            val swipe = rememberSwipeToDismissBoxState()
            LaunchedEffect(swipe.currentValue) {
                if (swipe.currentValue != SwipeToDismissBoxValue.Settled) data.dismiss()
            }
            SwipeToDismissBox(state = swipe, backgroundContent = {}) { Snackbar(data) }
        }
    }
}

/** Fragt einmal, ob die Texterkennung ihren Fortschritt in der Benachrichtigung zeigen darf. */
@Composable
private fun NotificationRequest(enabled: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !enabled) return
    val context = LocalContext.current
    val settings = (context.applicationContext as OrganizerApp).settings
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted && !settings.notificationsAsked) {
            settings.notificationsAsked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
