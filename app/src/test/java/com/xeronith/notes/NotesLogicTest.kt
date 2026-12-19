package com.xeronith.notes

import com.xeronith.notes.data.NoteEntity
import com.xeronith.notes.data.NoteWithTags
import com.xeronith.notes.data.TagEntity
import com.xeronith.notes.ui.HomeFilter
import com.xeronith.notes.ui.applyHomeFilter
import com.xeronith.notes.ui.util.readingMinutes
import com.xeronith.notes.ui.util.relativeTime
import com.xeronith.notes.ui.util.wordCount
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesLogicTest {

    private val ideas = TagEntity(id = 1, name = "Ideas")
    private val journal = TagEntity(id = 2, name = "Journal")

    private val notes = listOf(
        NoteWithTags(NoteEntity(id = 1, title = "Morning ritual", content = "Tea and quiet", pinned = true), listOf(journal)),
        NoteWithTags(NoteEntity(id = 2, title = "Weekend ideas", content = "Walk the garden", favorite = true), listOf(ideas)),
        NoteWithTags(NoteEntity(id = 3, title = "Old plans", content = "Tucked away", archived = true), emptyList()),
        NoteWithTags(NoteEntity(id = 4, title = "Deleted thought", content = "Gone", trashed = true, pinned = true), listOf(ideas)),
    )

    @Test
    fun all_excludesArchivedAndTrashed() {
        assertEquals(listOf(1L, 2L), notes.applyHomeFilter(HomeFilter.All, "", null).map { it.note.id })
    }

    @Test
    fun pinned_excludesTrashedPinnedNotes() {
        assertEquals(listOf(1L), notes.applyHomeFilter(HomeFilter.Pinned, "", null).map { it.note.id })
    }

    @Test
    fun favorites_archived_trash_tabs() {
        assertEquals(listOf(2L), notes.applyHomeFilter(HomeFilter.Favorites, "", null).map { it.note.id })
        assertEquals(listOf(3L), notes.applyHomeFilter(HomeFilter.Archived, "", null).map { it.note.id })
        assertEquals(listOf(4L), notes.applyHomeFilter(HomeFilter.Trash, "", null).map { it.note.id })
    }

    @Test
    fun tag_and_query_filters_applyTogether() {
        assertEquals(listOf(2L), notes.applyHomeFilter(HomeFilter.All, "garden", ideas.id).map { it.note.id })
        assertEquals(listOf(1L), notes.applyHomeFilter(HomeFilter.All, "quiet", null).map { it.note.id })
        assertEquals(listOf(1L), notes.applyHomeFilter(HomeFilter.All, "JOURNAL", null).map { it.note.id })
        assertEquals(emptyList<Long>(), notes.applyHomeFilter(HomeFilter.All, "garden", journal.id).map { it.note.id })
    }

    @Test
    fun formattingHelpers() {
        assertEquals(0, wordCount("   "))
        assertEquals(3, wordCount("one two three"))
        assertEquals(1, readingMinutes(0))
        assertEquals(1, readingMinutes(200))
        assertEquals(2, readingMinutes(201))

        val now = 1_700_000_000_000L
        assertEquals("Just now", relativeTime(now - 10_000, now))
        assertEquals("5m ago", relativeTime(now - 5 * 60_000, now))
        assertEquals("3h ago", relativeTime(now - 3 * 3_600_000, now))
        assertEquals("Yesterday", relativeTime(now - 25 * 3_600_000, now))
        assertEquals("3d ago", relativeTime(now - 3 * 24 * 3_600_000, now))
    }
}
