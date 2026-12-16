// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import android.content.IntentSender
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.m41z3.screenshotorganizer.data.Folder
import io.github.m41z3.screenshotorganizer.data.MediaRepository
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.Session
import io.github.m41z3.screenshotorganizer.data.SettingsRepository
import io.github.m41z3.screenshotorganizer.data.folderName
import io.github.m41z3.screenshotorganizer.data.groupIntoSessions
import io.github.m41z3.screenshotorganizer.ocr.TextRecognition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration

/** Kurze Meldung am unteren Rand. */
sealed interface Message {
    data class Moved(val count: Int, val failed: Int, val folder: String, val canUndo: Boolean = false) : Message
    data object Undone : Message
    data object Cancelled : Message
    data object TooMany : Message
}

data class UiState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val sessions: List<Session> = emptyList(),
    /** Alle Screenshots, auch schon einsortierte, zeitlich aufsteigend. */
    val all: List<Screenshot> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val recentFolders: List<Folder> = emptyList(),
    val moving: Boolean = false,
    val showManageMediaHint: Boolean = false,
    val message: Message? = null,
    /** Gesetzt, solange Androids Rückfrage angezeigt werden soll. */
    val consent: IntentSender? = null,
)

class MainViewModel(
    private val repository: MediaRepository,
    private val settings: SettingsRepository,
    private val saved: SavedStateHandle,
    val textRecognition: TextRecognition,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState(showManageMediaHint = !repository.manageMediaHintDismissed))
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var screenshots: List<Screenshot> = emptyList()
    private var loadJob: Job? = null
    private var lastMove: Map<Long, String> = emptyMap()

    init {
        // Gruppiert beim Verstellen des Reglers sofort neu, ohne die Bilder noch einmal zu laden.
        viewModelScope.launch {
            settings.settings.map { it.sessionGapMinutes }.distinctUntilChanged().collect {
                _state.update { it.copy(sessions = currentSessions()) }
            }
        }
    }

    private fun currentSessions(): List<Session> =
        groupIntoSessions(screenshots, Duration.ofMinutes(settings.settings.value.sessionGapMinutes.toLong()))

    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch { reload() }
    }

    private suspend fun reload() {
        try {
            val library = repository.load()
            textRecognition.schedule()
            screenshots = library.screenshots
            val byPath = library.folders.associateBy { it.path }
            _state.update {
                it.copy(
                    loading = false,
                    failed = false,
                    sessions = currentSessions(),
                    all = (library.screenshots + library.sorted).sortedWith(compareBy({ s -> s.takenAt }, { s -> s.id })),
                    folders = library.folders,
                    recentFolders = repository.recentFolders().mapNotNull(byPath::get),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _state.update { it.copy(loading = false, failed = true) }
        }
    }

    fun move(screenshots: List<Screenshot>, folder: String) {
        if (screenshots.isEmpty() || _state.value.moving) return
        if (screenshots.size > MAX_IMAGES) {
            _state.update { it.copy(message = Message.TooMany) }
            return
        }
        requestConsent(
            Pending(screenshots.map { it.id }, screenshots.map { folder }, screenshots.map { it.folder }, undo = false)
        )
    }

    fun undo() {
        val origin = lastMove
        if (origin.isEmpty() || _state.value.moving) return
        val pending = Pending(origin.keys.toList(), origin.values.toList(), origin.values.toList(), undo = true)
        // Die Freigabe von eben gilt meist noch, dann braucht es keine zweite Rückfrage.
        execute(pending, mayAsk = true)
    }

    private fun requestConsent(pending: Pending) {
        saved[KEY_IDS] = pending.ids.toLongArray()
        saved[KEY_TARGETS] = pending.targets.toTypedArray()
        saved[KEY_ORIGINS] = pending.origins.toTypedArray()
        saved[KEY_UNDO] = pending.undo
        _state.update { it.copy(moving = true) }
        viewModelScope.launch {
            try {
                val request = repository.consentRequest(pending.ids)
                _state.update { it.copy(consent = request) }
            } catch (_: RuntimeException) {
                finish(Message.Moved(0, pending.ids.size, folderName(pending.targets.first())))
            }
        }
    }

    fun onConsentShown() = _state.update { it.copy(consent = null) }

    fun onConsentResult(granted: Boolean) {
        val pending = takePending() ?: return finish(null)
        if (granted) execute(pending, mayAsk = false) else finish(Message.Cancelled)
    }

    private fun execute(pending: Pending, mayAsk: Boolean) {
        _state.update { it.copy(moving = true) }
        viewModelScope.launch {
            val result = repository.move(pending.ids.zip(pending.targets).toMap())
            if (mayAsk && result.needsConsent) {
                requestConsent(pending)
                return@launch
            }
            val failed = pending.ids.size - result.movedIds.size
            val target = pending.targets.first()
            val message = if (pending.undo) {
                lastMove = emptyMap()
                if (failed == 0) Message.Undone else Message.Moved(result.movedIds.size, failed, folderName(target))
            } else {
                lastMove = pending.ids.zip(pending.origins).toMap().filterKeys { it in result.movedIds }
                if (result.movedIds.isNotEmpty()) repository.rememberFolder(target)
                Message.Moved(result.movedIds.size, failed, folderName(target), canUndo = lastMove.isNotEmpty())
            }
            loadJob?.cancel()
            reload()
            finish(message)
        }
    }

    private fun finish(message: Message?) = _state.update { it.copy(moving = false, message = message) }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    fun dismissManageMediaHint() {
        repository.manageMediaHintDismissed = true
        _state.update { it.copy(showManageMediaHint = false) }
    }

    private fun takePending(): Pending? {
        val ids = saved.remove<LongArray>(KEY_IDS) ?: return null
        val targets = saved.remove<Array<String>>(KEY_TARGETS) ?: return null
        val origins = saved.remove<Array<String>>(KEY_ORIGINS) ?: return null
        return Pending(ids.toList(), targets.toList(), origins.toList(), saved.remove<Boolean>(KEY_UNDO) == true)
    }

    /** Ein Auftrag, der Androids Rückfrage und auch einen Neustart der App übersteht. */
    private class Pending(
        val ids: List<Long>,
        val targets: List<String>,
        val origins: List<String>,
        val undo: Boolean,
    )

    companion object {
        /** Grenze von MediaStore.createWriteRequest. */
        const val MAX_IMAGES = 2000
        private const val KEY_IDS = "pending_ids"
        private const val KEY_TARGETS = "pending_targets"
        private const val KEY_ORIGINS = "pending_origins"
        private const val KEY_UNDO = "pending_undo"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as OrganizerApp
                MainViewModel(app.repository, app.settings, createSavedStateHandle(), app.textRecognition)
            }
        }
    }
}
