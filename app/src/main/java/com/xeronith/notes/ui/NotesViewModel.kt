package com.xeronith.notes.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xeronith.notes.data.NoteEntity
import com.xeronith.notes.data.NoteWithTags
import com.xeronith.notes.data.NotesDatabase
import com.xeronith.notes.data.NotesRepository
import com.xeronith.notes.data.TagEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HomeFilter(val label: String) {
    All("All"),
    Pinned("Pinned"),
    Favorites("Favorites"),
    Archived("Archived"),
    Trash("Trash"),
}

sealed interface Screen {
    data object Home : Screen
    data class Editor(val noteId: Long) : Screen
}

enum class SaveStatus { Saved, Saving }

data class EditorState(
    val noteId: Long,
    val loaded: Boolean = false,
    val title: String = "",
    val content: String = "",
    val colorIndex: Int = 0,
    val pinned: Boolean = false,
    val favorite: Boolean = false,
    val archived: Boolean = false,
    val trashed: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val tags: List<TagEntity> = emptyList(),
    val saveStatus: SaveStatus = SaveStatus.Saved,
)

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotesRepository(
        dao = NotesDatabase.get(application).notesDao(),
        appContext = application,
    )

    val notes: StateFlow<List<NoteWithTags>> = repository.observeNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tags: StateFlow<List<TagEntity>> = repository.observeTags()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _filter = MutableStateFlow(HomeFilter.All)
    val filter: StateFlow<HomeFilter> = _filter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedTagId = MutableStateFlow<Long?>(null)
    val selectedTagId: StateFlow<Long?> = _selectedTagId.asStateFlow()

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _editor = MutableStateFlow<EditorState?>(null)
    val editor: StateFlow<EditorState?> = _editor.asStateFlow()

    private val _toast = MutableStateFlow<String?>(null)
    val toast: StateFlow<String?> = _toast.asStateFlow()

    private var saveJob: Job? = null

    init {
        viewModelScope.launch { repository.seedIfNeeded() }
    }

    // ── Home state ──────────────────────────────────────────────────────────

    fun setFilter(value: HomeFilter) {
        _filter.value = value
        _selectedTagId.value = null
    }

    fun setQuery(value: String) {
        _query.value = value
    }

    fun toggleTagFilter(tagId: Long) {
        _selectedTagId.update { if (it == tagId) null else tagId }
    }

    fun notify(message: String) {
        _toast.value = message
    }

    fun consumeToast() {
        _toast.value = null
    }

    // ── Note actions (home) ─────────────────────────────────────────────────

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(pinned = !note.pinned))
        }
    }

    fun toggleFavorite(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(favorite = !note.favorite))
        }
    }

    fun toggleArchive(note: NoteEntity) {
        viewModelScope.launch {
            val nowArchived = !note.archived
            repository.updateNote(
                note.copy(archived = nowArchived, pinned = if (nowArchived) false else note.pinned)
            )
        }
    }

    fun moveToTrash(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(
                note.copy(trashed = true, pinned = false, archived = false)
            )
        }
    }

    fun restore(note: NoteEntity) {
        viewModelScope.launch {
            repository.updateNote(note.copy(trashed = false, archived = false, pinned = false))
        }
    }

    fun deleteForever(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note.id)
            if (_editor.value?.noteId == note.id) {
                saveJob?.cancel()
                _editor.value = null
            }
        }
    }

    // ── Editor ──────────────────────────────────────────────────────────────

    fun newNote() {
        viewModelScope.launch {
            val id = repository.createNote()
            openNote(id)
        }
    }

    fun openNote(id: Long) {
        _screen.value = Screen.Editor(id)
        viewModelScope.launch {
            val noteWithTags = repository.getNote(id) ?: return@launch
            if (_screen.value != Screen.Editor(id)) return@launch
            val n = noteWithTags.note
            _editor.value = EditorState(
                noteId = id,
                loaded = true,
                title = n.title,
                content = n.content,
                colorIndex = n.colorIndex,
                pinned = n.pinned,
                favorite = n.favorite,
                archived = n.archived,
                trashed = n.trashed,
                createdAt = n.createdAt,
                updatedAt = n.updatedAt,
                tags = noteWithTags.tags.sortedBy { it.name.lowercase() },
                saveStatus = SaveStatus.Saved,
            )
        }
    }

    fun onTitleChange(value: String) {
        _editor.update { it?.copy(title = value) }
        scheduleSave()
    }

    fun onContentChange(value: String) {
        _editor.update { it?.copy(content = value) }
        scheduleSave()
    }

    fun setColor(index: Int) {
        val current = _editor.value ?: return
        saveJob?.cancel()
        val next = current.copy(colorIndex = index)
        _editor.value = next
        viewModelScope.launch {
            persistState(next)
            markSavedIfUnchanged(next)
        }
    }

    fun toggleEditorPin() {
        val current = _editor.value ?: return
        val next = current.copy(pinned = !current.pinned)
        saveJob?.cancel()
        _editor.value = next
        viewModelScope.launch { persistState(next) }
    }

    fun toggleEditorFavorite() {
        val current = _editor.value ?: return
        val next = current.copy(favorite = !current.favorite)
        saveJob?.cancel()
        _editor.value = next
        viewModelScope.launch { persistState(next) }
    }

    fun toggleEditorArchive(thenHome: Boolean = true) {
        val current = _editor.value ?: return
        val archived = !current.archived
        val next = current.copy(
            archived = archived,
            pinned = if (archived) false else current.pinned,
        )
        notify(if (archived) "Note archived" else "Note moved back")
        commitAndMaybeLeave(next, thenHome)
    }

    fun trashEditorNote() {
        val current = _editor.value ?: return
        notify("Moved to trash")
        commitAndMaybeLeave(
            current.copy(trashed = true, pinned = false, archived = false),
            thenHome = true,
        )
    }

    private fun commitAndMaybeLeave(next: EditorState, thenHome: Boolean) {
        saveJob?.cancel()
        _editor.value = next
        if (thenHome) _screen.value = Screen.Home
        viewModelScope.launch {
            persistState(next)
            markSavedIfUnchanged(next)
            if (thenHome && _editor.value?.noteId == next.noteId) {
                _editor.value = null
            }
        }
    }

    private fun scheduleSave() {
        val currentId = _editor.value?.noteId ?: return
        saveJob?.cancel()
        _editor.update { it?.copy(saveStatus = SaveStatus.Saving) }
        saveJob = viewModelScope.launch {
            delay(450)
            val snapshot = _editor.value?.takeIf { it.noteId == currentId } ?: return@launch
            persistState(snapshot)
            markSavedIfUnchanged(snapshot)
        }
    }

    /** Persist pending edits, e.g. when the editor goes to the background. */
    fun flushEditor() {
        val snapshot = _editor.value?.takeIf { it.loaded } ?: return
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            persistState(snapshot)
            markSavedIfUnchanged(snapshot)
        }
    }

    private fun markSavedIfUnchanged(snapshot: EditorState) {
        _editor.update { s ->
            if (s != null && s.noteId == snapshot.noteId &&
                s.title == snapshot.title && s.content == snapshot.content &&
                s.colorIndex == snapshot.colorIndex
            ) {
                s.copy(saveStatus = SaveStatus.Saved)
            } else {
                s
            }
        }
    }

    private suspend fun persistState(state: EditorState) {
        val existing = repository.getNote(state.noteId)?.note ?: return
        repository.updateNote(
            existing.copy(
                title = state.title,
                content = state.content,
                colorIndex = state.colorIndex,
                pinned = state.pinned,
                favorite = state.favorite,
                archived = state.archived,
                trashed = state.trashed,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    fun closeEditor() {
        val current = _editor.value ?: run {
            _screen.value = Screen.Home
            return
        }
        saveJob?.cancel()
        _screen.value = Screen.Home
        viewModelScope.launch {
            if (current.loaded) {
                persistState(current)
            }
            repository.deleteIfBlank(current.noteId)
            if (_editor.value?.noteId == current.noteId) {
                _editor.value = null
            }
        }
    }

    // ── Tags ────────────────────────────────────────────────────────────────

    fun createTag(
        name: String,
        colorIndex: Int,
        shapeIndex: Int,
        assignToNoteId: Long? = null,
    ) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = tags.value.firstOrNull { it.name.equals(clean, ignoreCase = true) }
            val tag = if (existing != null) {
                existing
            } else {
                val entity = TagEntity(name = clean, colorIndex = colorIndex, shapeIndex = shapeIndex)
                val id = repository.insertTag(entity)
                entity.copy(id = id)
            }
            if (assignToNoteId != null) {
                repository.linkTag(assignToNoteId, tag.id)
                _editor.update { s ->
                    if (s != null && s.noteId == assignToNoteId && s.tags.none { it.id == tag.id }) {
                        s.copy(tags = (s.tags + tag).sortedBy { it.name.lowercase() })
                    } else s
                }
            }
        }
    }

    fun toggleTagOnNote(noteId: Long, tag: TagEntity) {
        val assignedInEditor = _editor.value?.takeIf { it.noteId == noteId }?.tags?.any { it.id == tag.id }
        val assigned = assignedInEditor
            ?: notes.value.firstOrNull { it.note.id == noteId }?.tags?.any { it.id == tag.id }
            ?: false
        viewModelScope.launch {
            if (assigned) {
                repository.unlinkTag(noteId, tag.id)
            } else {
                repository.linkTag(noteId, tag.id)
            }
            _editor.update { s ->
                if (s != null && s.noteId == noteId) {
                    s.copy(
                        tags = if (assigned) s.tags.filterNot { it.id == tag.id }
                        else (s.tags + tag).sortedBy { it.name.lowercase() }
                    )
                } else s
            }
        }
    }

    fun deleteTag(tag: TagEntity) {
        viewModelScope.launch {
            repository.deleteTag(tag.id)
            _editor.update { s -> s?.copy(tags = s.tags.filterNot { it.id == tag.id }) }
            if (_selectedTagId.value == tag.id) _selectedTagId.value = null
        }
    }
}

/** Applies the home tab, tag chip and search query to the note list. */
fun List<NoteWithTags>.applyHomeFilter(
    filter: HomeFilter,
    query: String,
    tagId: Long?,
): List<NoteWithTags> {
    val q = query.trim()
    return this
        .filter { item ->
            val n = item.note
            when (filter) {
                HomeFilter.All -> !n.trashed && !n.archived
                HomeFilter.Pinned -> !n.trashed && !n.archived && n.pinned
                HomeFilter.Favorites -> !n.trashed && !n.archived && n.favorite
                HomeFilter.Archived -> !n.trashed && n.archived
                HomeFilter.Trash -> n.trashed
            }
        }
        .filter { item -> tagId == null || item.tags.any { it.id == tagId } }
        .filter { item ->
            q.isEmpty() ||
                item.note.title.contains(q, ignoreCase = true) ||
                item.note.content.contains(q, ignoreCase = true) ||
                item.tags.any { it.name.contains(q, ignoreCase = true) }
        }
}
