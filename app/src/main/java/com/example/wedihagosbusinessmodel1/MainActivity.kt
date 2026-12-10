package com.example.wedihagosbusinessmodel1

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.navigation.SetupNavGraph
import com.example.wedihagosbusinessmodel1.ui.homeApp.DataStoreManager
import com.example.wedihagosbusinessmodel1.ui.homeApp.HomeViewModel
import com.example.wedihagosbusinessmodel1.ui.homeApp.LockOption
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {
    private val promptManager by lazy { BiometricPromptManager(this) }
    private var isAuthenticate by mutableStateOf(false)
    private var count by mutableIntStateOf(0)
    private val dataStoreManager by lazy { DataStoreManager(applicationContext)} // FIX: Safe now

    private val splashViewModel: HomeViewModel by viewModels()

    @SuppressLint("HardwareIds")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 Device-specific restriction using ANDROID_ID
        val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        val allowedIds = listOf(
            "5d28ee2506204e5e", // phone s22u
            "50811211f00621a3", // tablet s9fe
            "ac3726ad225b848b",  // tablet s9 emulator
            "13db28072ebb144a"
        )

        // Check for android id/emulator/rooted device
        val isBlocked = !allowedIds.contains(androidId)
//                || isProbablyEmulator()
                || isProbablyRooted()

        if (isBlocked) {
            AlertDialog.Builder(this)
                .setTitle("Security Block")
                .setMessage("This device is not authorized to run this app.\n ID: $androidId \n Emulator=${isProbablyEmulator()} \n Rooted=${isProbablyRooted()}")
                .setPositiveButton("Exit") { _, _ -> finish() }
                .setCancelable(false)
                .show()

            return
        }

        setContent {
            var showSplash by splashViewModel.showSplash

            WediHagosBusinessModel1Theme {
//                if (showSplash) {
//                    FullScreenGifSplash {
//                        showSplash = false
//                    }
//                } else {

                    val currentOption by dataStoreManager.lockOptionFlow.collectAsState(initial = LockOption.DISABLE)

                    when (currentOption) {
                        LockOption.DISABLE -> SetupNavGraph(promptManager = promptManager)
                        LockOption.ENABLE -> BiometricGate(promptManager = promptManager, onAuthenticated = { SetupNavGraph(promptManager = promptManager) })
                        LockOption.AUTO -> {
                            if (isAuthenticate) {
                                SetupNavGraph(promptManager = promptManager)
                            } else {
                                LockScreen(
                                    onScreenClicked = { requireBiometricAuth(promptManager = promptManager, onUnlock = { isAuthenticate = true }) }
                                )
                            }
                        }
                    }
//                }
            }
        }
    }


    override fun onResume() {
        super.onResume()

        isAuthenticate = false

        lifecycleScope.launch {
            val option = dataStoreManager.lockOptionFlow.first()
            if (option == LockOption.AUTO) {
                promptManager.showBiometricPrompt(
                    title = "Biometric Authentication",
                    description = "Please authenticate to continue",
                    onSucceeded = { isAuthenticate = true },
                    onFailed = {
                        count++
                        isAuthenticate = false
                        if (count > 4) {
                            Toast.makeText(this@MainActivity, "Too many failed attempts", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun BiometricGate(
    promptManager: BiometricPromptManager,
    onAuthenticated: @Composable () -> Unit,
) {
    var authenticated by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        requireBiometricAuth(
            promptManager = promptManager,
            onUnlock = { authenticated = true }
        )
    }

    if (authenticated) {
        onAuthenticated()
    } else {
        LockScreen {
            requireBiometricAuth(
                promptManager = promptManager,
                onUnlock = { authenticated = true }
            )
        }
    }
}

@Composable
fun LockScreen(
    onScreenClicked: () -> Unit
) {

    val transition = rememberInfiniteTransition(label = "")
    val bounce by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000 // Increased duration for slower speed
                0.0f at 0 using LinearEasing
                1.0f at 1500 using FastOutSlowInEasing // Midpoint at half the duration
                0.0f at 3000 using LinearEasing
            }
        ), label = ""
    )

    val animatedSize = 48.dp + (32.dp * (bounce/3f))


    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { onScreenClicked() }
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colorResource(id = R.color.Detail_Loan_Table_Total_cell_text).copy(0.8f),
                        colorResource(id = R.color.Deal_addFarmer_button_border_onFocused).copy(0.5f)
                    )
                )
            ),
        contentAlignment = Alignment.Center,

    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = "Lock Icon",
            modifier = Modifier
                .size(animatedSize)
                .graphicsLayer {
                    scaleX = 1.2f  // Optional squash/stretch effect
                    scaleY = 1f
                },
            tint = colorResource(id = R.color.white).copy(0.7f)
        )
    }
}

@Composable
fun FullScreenGifSplash(onFinish: () -> Unit) {
    val context = LocalContext.current

    // Delay to simulate splash duration
    LaunchedEffect(true) {
        delay(10500) // or your GIF duration
        onFinish()
    }

    val imageLoader = ImageLoader.Builder(context)
        .components {
            add(GifDecoder.Factory())
        }
        .build()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.splash_screen_anime_1) // your GIF drawable
                .build(),
            imageLoader = imageLoader,
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.size(400.dp)
        )

        Text(text = stringResource(id = R.string.developed_by_21_4L),
            color = colorResource(id = R.color.Deal_addFarmer_button_border),
            fontFamily = tigrinyaFontFamily,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}


private fun isProbablyEmulator(): Boolean {
    val buildProperties = listOf(
        Build.FINGERPRINT to listOf("generic", "unknown"),
        Build.MODEL to listOf("Emulator", "Android SDK built for"),
        Build.MANUFACTURER to listOf("Genymotion"),
        Build.BRAND to listOf("generic", "android"),
        Build.DEVICE to listOf("generic"),
        Build.PRODUCT to listOf("sdk", "google_sdk")
    )

    return buildProperties.any { (value, keywords) ->
        keywords.any { value.contains(it, ignoreCase = true) }
    }
}

private fun isProbablyRooted(): Boolean {
    val paths = listOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su"
    )

    return paths.any { File(it).exists() }
}
