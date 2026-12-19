package com.xeronith.notes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NotesDao {

    @Transaction
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteWithTags>>

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNote(id: Long): NoteWithTags?

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeNote(id: Long): Flow<NoteWithTags?>

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    fun observeTags(): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteRow(id: Long)

    @Query("DELETE FROM note_tags WHERE noteId = :noteId")
    suspend fun clearNoteLinks(noteId: Long)

    @Transaction
    suspend fun deleteNote(id: Long) {
        clearNoteLinks(id)
        deleteNoteRow(id)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkTag(ref: NoteTagCrossRef)

    @Query("DELETE FROM note_tags WHERE noteId = :noteId AND tagId = :tagId")
    suspend fun unlinkTag(noteId: Long, tagId: Long)

    @Query("DELETE FROM note_tags WHERE tagId = :tagId")
    suspend fun clearTagLinks(tagId: Long)

    @Query("DELETE FROM tags WHERE id = :id")
    suspend fun deleteTagRow(id: Long)

    @Transaction
    suspend fun deleteTag(id: Long) {
        clearTagLinks(id)
        deleteTagRow(id)
    }
}
