package com.xeronith.notes.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val dao: NotesDao,
    private val appContext: Context,
) {

    fun observeNotes(): Flow<List<NoteWithTags>> = dao.observeNotes()
    fun observeTags(): Flow<List<TagEntity>> = dao.observeTags()
    fun observeNote(id: Long): Flow<NoteWithTags?> = dao.observeNote(id)

    suspend fun getNote(id: Long): NoteWithTags? = dao.getNote(id)

    suspend fun createNote(): Long =
        dao.insertNote(NoteEntity(createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()))

    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    suspend fun insertTag(tag: TagEntity): Long = dao.insertTag(tag)
    suspend fun deleteTag(id: Long) = dao.deleteTag(id)

    suspend fun linkTag(noteId: Long, tagId: Long) = dao.linkTag(NoteTagCrossRef(noteId, tagId))
    suspend fun unlinkTag(noteId: Long, tagId: Long) = dao.unlinkTag(noteId, tagId)

    /** Removes a note that was created but never given any content. */
    suspend fun deleteIfBlank(id: Long) {
        val note = dao.getNote(id)?.note ?: return
        if (note.title.isBlank() && note.content.isBlank()) {
            dao.deleteNote(id)
        }
    }

    suspend fun seedIfNeeded() {
        val prefs = appContext.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED, false)) return

        val existingTags = mutableMapOf<String, TagEntity>()

        suspend fun tag(name: String, color: Int, shape: Int): TagEntity {
            existingTags[name]?.let { return it }
            val entity = TagEntity(name = name, colorIndex = color, shapeIndex = shape)
            val id = dao.insertTag(entity)
            return entity.copy(id = id).also { existingTags[name] = it }
        }

        suspend fun note(
            title: String,
            content: String,
            color: Int,
            minutesAgo: Long,
            createdDaysAgo: Long,
            pinned: Boolean = false,
            favorite: Boolean = false,
            tags: List<Pair<String, Pair<Int, Int>>> = emptyList(),
        ) {
            val now = System.currentTimeMillis()
            val id = dao.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    colorIndex = color,
                    pinned = pinned,
                    favorite = favorite,
                    createdAt = now - createdDaysAgo * DAY_MS,
                    updatedAt = now - minutesAgo * MINUTE_MS,
                )
            )
            tags.forEach { (tagName, style) ->
                val t = tag(tagName, style.first, style.second)
                dao.linkTag(NoteTagCrossRef(id, t.id))
            }
        }

        note(
            title = "Welcome to Notes",
            content = "Everything you need to think clearly, kept in one quiet place.\n\nTap the colour swatch in the top bar to repaint a note. Shape your ideas with tags — each one gets its own colour and shape. Pin what matters, archive what doesn’t, and share anything with a single tap.\n\nYour words are saved automatically, as you type.",
            color = 0,
            minutesAgo = 4,
            createdDaysAgo = 0,
            pinned = true,
            favorite = true,
            tags = listOf("Ideas" to (6 to 5)),
        )

        note(
            title = "A quiet morning ritual",
            content = "Windows open before the kettle boils. The street is still blue with sleep and the first tram hums somewhere far away.\n\nI write three lines before I look at my phone. Not to be productive — just to remember what my mind sounds like when nothing is asking for it.",
            color = 2,
            minutesAgo = 42,
            createdDaysAgo = 1,
            favorite = true,
            tags = listOf("Journal" to (7 to 0), "Gratitude" to (1 to 3)),
        )

        note(
            title = "Ideas for a slow Sunday",
            content = "• Coffee at the little roastery on the corner\n• Walk through the botanical garden\n• Finish the book on the nightstand\n• Call nan, ask about the old recipes\n• Cook something that takes all afternoon",
            color = 6,
            minutesAgo = 190,
            createdDaysAgo = 2,
            tags = listOf("Ideas" to (6 to 5), "To-do" to (3 to 1)),
        )

        note(
            title = "Books to revisit",
            content = "The Architecture of Happiness — because it asks why a room can feel like a mood.\n\nThe Overstory — for the way it makes trees the main characters.\n\nA Field Guide to Getting Lost — small, restless, worth reading twice.",
            color = 1,
            minutesAgo = 60 * 21,
            createdDaysAgo = 4,
            tags = listOf("Ideas" to (6 to 5)),
        )

        note(
            title = "Three small things I’m grateful for",
            content = "1. Rain on the window while working.\n2. A friend who remembers the tiny details.\n3. The first sip of tea when it is exactly the right temperature.",
            color = 7,
            minutesAgo = 60 * 28,
            createdDaysAgo = 6,
            tags = listOf("Gratitude" to (1 to 3), "Journal" to (7 to 0)),
        )

        prefs.edit { putBoolean(KEY_SEEDED, true) }
    }

    private companion object {
        const val KEY_SEEDED = "seeded_v1"
        const val MINUTE_MS = 60_000L
        const val DAY_MS = 24 * 60 * MINUTE_MS
    }
}
