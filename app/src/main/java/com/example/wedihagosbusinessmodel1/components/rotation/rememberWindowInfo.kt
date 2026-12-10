package com.example.wedihagosbusinessmodel1.components.rotation

import android.app.Activity
import android.content.pm.ActivityInfo
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ScreenLockRotation
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun rememberWindowInfo(): WindowInfo {

    val configuration = LocalConfiguration.current
    return WindowInfo(
        screenWidthInfo = when {
            configuration.screenWidthDp < 600 -> WindowInfo.WindowType.Compact
                configuration.screenWidthDp < 840 -> WindowInfo.WindowType.Medium
                else -> WindowInfo.WindowType.Expanded
        },
        screenHeightInfo = when {
            configuration.screenHeightDp < 480 -> WindowInfo.WindowType.Compact
            configuration.screenHeightDp < 900 -> WindowInfo.WindowType.Medium
            else -> WindowInfo.WindowType.Expanded
        },
        screenWidth = configuration.screenWidthDp.dp,
        screenHeight = configuration.screenHeightDp.dp,
    )

}

data class WindowInfo(
    val screenWidthInfo: WindowType,
    val screenHeightInfo: WindowType,
    val screenWidth: Dp,
    val screenHeight: Dp
){
    sealed class WindowType {
        object Compact : WindowType()
        object Medium : WindowType()
        object Expanded : WindowType()
    }
}


@Composable
fun RotationLockToggle() {
    val context = LocalContext.current
    val activity = context as? Activity

    // Track whether landscape mode is currently locked
    var isLandscapeLocked by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isLandscapeLocked) {
        activity?.requestedOrientation = if (isLandscapeLocked) {
            ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    IconButton(
        onClick = {
            isLandscapeLocked = !isLandscapeLocked

            activity?.requestedOrientation = if (isLandscapeLocked) {
                // Locks to landscape but respects sensor for orientation (up/down)
                ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
            } else {
                // Returns to system/user default behavior
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
            Toast.makeText(
                context,
                if (isLandscapeLocked) "Rotation Landscape Locked" else "Rotation Unlocked",
                Toast.LENGTH_SHORT
            ).show()
        }
    ) {
        Icon(
            imageVector = if (isLandscapeLocked) Icons.Default.ScreenLockRotation else Icons.Default.ScreenRotation,
            contentDescription = "Toggle Landscape Lock",
            tint = if (isLandscapeLocked) Color.White else Color.Green
        )
    }
}