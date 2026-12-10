package com.example.wedihagosbusinessmodel1.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.ui.note.EditNoteScreen
import com.example.wedihagosbusinessmodel1.ui.note.addNote.AddNoteScreen
import com.example.wedihagosbusinessmodel1.ui.note.addNote.AddNoteViewModel
import com.example.wedihagosbusinessmodel1.ui.note.homeNote.NoteScreen


fun NavGraphBuilder.noteNavGraph(
    navController: NavHostController,
    addNoteViewModel: AddNoteViewModel,
    promptManager: BiometricPromptManager
) {
    navigation<Screen.NoteGraph>(startDestination = Screen.Note) {
        composable<Screen.Note> {
            NoteScreen(
                navController = navController,
                addNoteViewModel = addNoteViewModel,
                promptManager = promptManager
            )
        }

        composable<Screen.AddNote> {
            AddNoteScreen(
                navController = navController,
                addNoteViewModel = addNoteViewModel
            )
        }

        composable<Screen.EditNote> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.EditNote>()
            EditNoteScreen(
                noteId = args.noteId,
                navController = navController,
                addNoteViewModel = addNoteViewModel
            )
        }
    }
}