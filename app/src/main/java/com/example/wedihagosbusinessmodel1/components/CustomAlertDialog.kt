package com.example.wedihagosbusinessmodel1.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily

@Composable
fun CustomAlertDialog(
    title: String = stringResource(id = R.string.confirm_delete),
    content: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    containerColor: Color = Color.White,
    titleColor: Color = Color.DarkGray,
    contentColor: Color = Color.DarkGray.copy(0.7f)
) {

    AlertDialog(
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
        shape = shapes.medium,
        containerColor = containerColor,
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontFamily = tigrinyaFontFamily,
                fontSize = 22.sp,
                color = titleColor
            )
        },
        text = {
            Text(
                text = content,
                fontFamily = tigrinyaFontFamily,
                fontSize = 16.sp,
                color = contentColor
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(text = stringResource(id = R.string.confirm), fontFamily = tigrinyaFontFamily)
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.cancel), fontFamily = tigrinyaFontFamily)
            }
        }
    )
}