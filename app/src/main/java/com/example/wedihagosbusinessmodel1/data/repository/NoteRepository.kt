package com.example.wedihagosbusinessmodel1.data.repository

import com.example.wedihagosbusinessmodel1.data.dao.NoteDao
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    suspend fun insertNote(note: Note){
        noteDao.insertNote(note)
    }

    suspend fun updateNote(note: Note){
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(note: Note){
        noteDao.deleteNote(note)
    }

    fun getNoteById(noteId: Int): Flow<Note> = noteDao.getNoteById(noteId)

    val getAllNotes: Flow<List<Note>> = noteDao.getAllNotes()


}