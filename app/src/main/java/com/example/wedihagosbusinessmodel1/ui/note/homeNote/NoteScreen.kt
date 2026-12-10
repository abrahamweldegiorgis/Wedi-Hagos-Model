package com.example.wedihagosbusinessmodel1.ui.note.homeNote

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.note.addNote.AddNoteViewModel

@SuppressLint("ContextCastToActivity")
@Composable
fun  NoteScreen(
    navController: NavController,
    addNoteViewModel: AddNoteViewModel,
    promptManager: BiometricPromptManager
) {

    val noteList by addNoteViewModel.allNotes.collectAsStateWithLifecycle()

    val windowInfo = rememberWindowInfo()

    BackHandler(enabled = true) {
        if (addNoteViewModel.isRevealed) {
            addNoteViewModel.isRevealed = false
        } else {
            navController.navigateUp()
        }
    }

    Scaffold(containerColor = colorResource(id = R.color.Gabya_background1),
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_note_home),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(0.5f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addNoteViewModel.isRevealed = false
                },
                actions = {
                    TopBarIcon(
                        icon = if (!addNoteViewModel.isRevealed) Icons.Rounded.Lock else Icons.Outlined.LockOpen,
                        onClick = {
                            if (!addNoteViewModel.isRevealed) {
                                promptManager.showBiometricPrompt(
                                    title = "Biometric Authentication",
                                    description = "Please authenticate to continue",
                                    onSucceeded = { addNoteViewModel.isRevealed = true })
                            } else {
                                addNoteViewModel.isRevealed = false
                            }
                        }
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddNote) },
                modifier = Modifier.padding(all = 8.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape,
                contentColor = MaterialTheme.colorScheme.primary,
                content = { Icon(imageVector = Icons.Filled.NoteAlt, contentDescription = null) }
            )
        }
    ) { innerPadding ->
        if (noteList.isEmpty()) {
            EmptyItems(
                message = stringResource(id = R.string.empty_note_list),
                backgroundColor = Color.Transparent,
                textColor = colorResource(id = R.color.Detail_Loan_Table_cell_background_odd)
            )
        } else {

            val numberOfColumns = when(windowInfo.screenWidthInfo) {
                is WindowInfo.WindowType.Compact -> 1
                is WindowInfo.WindowType.Medium -> 2
                else -> 3
            }

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(numberOfColumns),
                contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp),
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .animateContentSize()
            ) {
                itemsIndexed(noteList, key = { _, note -> note.noteId}) { index, note ->
                    NoteCard(
                        note = note,
                        index = index,
                        isRevealed = addNoteViewModel.isRevealed,
                        onNoteClicked = {
                            val noteId = note.noteId
                            navController.navigate(Screen.EditNote(noteId))
                        }
                    )
                }
            }
        }
    }
}
