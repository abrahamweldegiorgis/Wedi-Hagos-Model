package com.example.wedihagosbusinessmodel1.ui.note

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomAlertDialog
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.note.addNote.AddNoteViewModel
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun  EditNoteScreen(
    noteId: Int,
    navController: NavController,
    addNoteViewModel: AddNoteViewModel,
) {

    val getNoteById by addNoteViewModel.getNoteById(noteId).collectAsStateWithLifecycle(initialValue = null)
    val note = getNoteById ?: run {                                                                   // If `note` is not null, assign it to `current` and keep composing the rest of the screen.
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()){                 // If `note` is null, compose a `CircularProgressIndicator()` and then `return` to stop composing further content that depends on the note.
            CircularProgressIndicator()
        }
        return
    }

    var titleToUpdate by remember { mutableStateOf(note.title) }
    var contentToUpdate by remember { mutableStateOf(note.content) }

    var showDialog by remember { mutableStateOf(false) }

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }

    if (showDialog) {
        CustomAlertDialog(
            content = stringResource(id = R.string.delete_content_note_edit),
            onDismiss = {showDialog = false},
            onConfirm = {
                addNoteViewModel.deleteNote(note)
                navController.navigateUp()
                showDialog = false
            }
        )
    }

    Scaffold(
        containerColor = colorResource(id = R.color.Gabya_background1),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_note_edit),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(0.5f),
                onBackNavClicked = { navController.navigateUp() },
                actions = {
                    TopBarIcon(
                        icon = Icons.Rounded.DeleteForever,
                        onClick = { showDialog = true }
                    )
                }
            )
        },
        floatingActionButton = {
            if(titleToUpdate != note.title || contentToUpdate != note.content) {
                FloatingActionButton(
                    onClick = {
                        if (titleToUpdate.trim().isEmpty() || contentToUpdate.trim().isEmpty()) {
                            snackBarController.showSnackbar(message = mContext.getString(R.string.empty_field_note_add))
                            return@FloatingActionButton
                        }
                        addNoteViewModel.updateNote(
                            Note(
                                noteId = noteId,
                                title = titleToUpdate.trim(),
                                content = contentToUpdate.trim()
                            )
                        )
                        navController.navigateUp()
                    },
                    modifier = Modifier
                        .padding(all = 10.dp)
                        .clip(shape = RoundedCornerShape(Int.MAX_VALUE.dp))
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(Int.MAX_VALUE.dp)
                        ),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                ) {
                    Text(
                        text = stringResource(id = R.string.save),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 15.sp,
                        color = colorResource(id = R.color.Deal_FloatingButton_background)
                    )
                }
            }
        }
    ){ innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .clip(shape = RoundedCornerShape(4.dp))
                .fillMaxSize()
                .background(Color.DarkGray)
        ) {
            TextField(
                value = titleToUpdate,
                onValueChange = { titleToUpdate = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(text = stringResource(id = R.string.enter_your_title_note_add),
                        fontSize = 22.sp,
                        fontFamily = tigrinyaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Cyan.copy(0.7f)
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.DarkGray,
                    unfocusedContainerColor = Color.DarkGray,
                    cursorColor = Color.Cyan,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = TextStyle(
                    fontSize = 22.sp,
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Cyan.copy(0.7f)
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            TextField(
                value = contentToUpdate,
                onValueChange = {
                    contentToUpdate = it
                },
                modifier = Modifier.padding(horizontal = 10.dp),
                placeholder = {
                    Text(text = stringResource(id = R.string.enter_your_content_note_add),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.DarkGray,
                    unfocusedContainerColor = Color.DarkGray,
                    cursorColor = Color.LightGray,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                textStyle = TextStyle(
                    fontFamily = tigrinyaFontFamily,
                    fontSize = 17.sp,
                    color = Color.White
                )
            )
        }
    }
}