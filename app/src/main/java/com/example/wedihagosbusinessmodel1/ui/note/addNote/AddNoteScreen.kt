package com.example.wedihagosbusinessmodel1.ui.note.addNote

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomSnackbarHost
import com.example.wedihagosbusinessmodel1.components.SnackbarController
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.data.entities.noteEntities.Note
import com.example.wedihagosbusinessmodel1.ui.homeApp.AppBar
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily


@Composable
fun AddNoteScreen(
    navController: NavController,
    addNoteViewModel: AddNoteViewModel
) {

    val mContext = LocalContext.current
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val snackBarController = remember { SnackbarController(scope, snackBarHostState) }


    Scaffold(
        containerColor = colorResource(id = R.color.Gabya_background1),
        snackbarHost = { CustomSnackbarHost(snackBarHostState) },
        topBar = {
            AppBar(
                title = stringResource(id = R.string.top_appbar_note_add),
                backgroundRes = colorResource(id = R.color.deal_screen_appbar_background).copy(0.5f),
                onBackNavClicked = {
                    navController.navigateUp()
                    addNoteViewModel.titleState = ""
                    addNoteViewModel.contentState = ""
                },
                actions = {
                    TopBarIcon(
                        icon = Icons.Rounded.Done,
                        onClick = {
                            if (addNoteViewModel.titleState.trim().isEmpty() || addNoteViewModel.contentState.trim().isEmpty()) {
                                snackBarController.showSnackbar(message = mContext.getString(R.string.empty_field_note_add))
                                return@TopBarIcon
                            }
                            addNoteViewModel.insertNote(
                                Note(
                                    title = addNoteViewModel.titleState.trim(),
                                    content = addNoteViewModel.contentState.trim()
                                )
                            )
                            navController.navigateUp()
                            addNoteViewModel.titleState = ""
                            addNoteViewModel.contentState = ""
                        }
                    )
                }
            )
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
                value = addNoteViewModel.titleState,
                onValueChange = { addNoteViewModel.titleState = it },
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
                value = addNoteViewModel.contentState,
                onValueChange = {
                    addNoteViewModel.contentState = it
                },
                modifier = Modifier.padding(horizontal = 10.dp),
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.enter_your_content_note_add),
                        fontFamily = tigrinyaFontFamily,
                        fontSize = 17.sp,
                        color = Color.White,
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