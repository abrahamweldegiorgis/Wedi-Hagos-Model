package com.example.wedihagosbusinessmodel1.ui.note.addNote

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wedihagosbusinessmodel1.data.Graph
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import com.example.wedihagosbusinessmodel1.data.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddNoteViewModel(
    private val noteRepository: NoteRepository = Graph.noteRepository
): ViewModel() {

    var titleState by mutableStateOf("")
    var contentState by mutableStateOf("")

    var isRevealed by  mutableStateOf(false)

    val allNotes: StateFlow<List<Note>> = noteRepository
        .getAllNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),emptyList())

    fun getNoteById(noteId: Int): Flow<Note> = noteRepository.getNoteById(noteId)

    fun insertNote(note: Note){
        viewModelScope.launch(Dispatchers.IO) {
            noteRepository.insertNote(note)
        }
    }

    fun deleteNote(note: Note){
        viewModelScope.launch(Dispatchers.IO) {
            noteRepository.deleteNote(note)
        }
    }

    fun updateNote(note: Note){
        viewModelScope.launch(Dispatchers.IO) {
            noteRepository.updateNote(note)
        }
    }

}