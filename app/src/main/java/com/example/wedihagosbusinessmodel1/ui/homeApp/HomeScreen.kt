package com.example.wedihagosbusinessmodel1.ui.homeApp

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.TopBarIcon
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.components.exportAndImportDatabase.RoomDBExportImport
import com.example.wedihagosbusinessmodel1.components.language.Language
import com.example.wedihagosbusinessmodel1.components.language.LanguageChangeHelper
import com.example.wedihagosbusinessmodel1.components.language.LanguageDropdown
import com.example.wedihagosbusinessmodel1.components.menuNavigation.DrawerBody
import com.example.wedihagosbusinessmodel1.components.menuNavigation.DrawerHeader
import com.example.wedihagosbusinessmodel1.components.menuNavigation.menuItems
import com.example.wedihagosbusinessmodel1.components.pdfDocumentGenerator.PdfBitmapConverter
import com.example.wedihagosbusinessmodel1.components.rotation.RotationLockToggle
import com.example.wedihagosbusinessmodel1.components.rotation.WindowInfo
import com.example.wedihagosbusinessmodel1.components.rotation.rememberWindowInfo
import com.example.wedihagosbusinessmodel1.data.FarmerDatabase
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import com.example.wedihagosbusinessmodel1.ui.theme.tigrinyaFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavController,
    promptManager: BiometricPromptManager,
) {

    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val windowInfo = rememberWindowInfo()

    val biometricResult by promptManager.promptResult.collectAsStateWithLifecycle(initialValue = null)

    val enrollLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {
            println("Activity Result: $it")
        }
    )

    LaunchedEffect(biometricResult) {
        if (biometricResult is BiometricPromptManager.BiometricResult.AuthenticationNotSet) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                    putExtra(
                        Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                        BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                    )
                }
                enrollLauncher.launch(enrollIntent)
            } else {
                ctx.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
            }
        }
    }

    val dbHelper = RoomDBExportImport(FarmerDatabase.getInstance(ctx).openHelper)

    val isImporting = remember { mutableStateOf(false) }
    val isExporting = remember { mutableStateOf(false) }

    val exportDbLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    isExporting.value = true
                    delay(2000) // optional: show loader for a bit
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        dbHelper.export(ctx, uri)
                        Toast.makeText(ctx, R.string.database_exported, Toast.LENGTH_SHORT).show()
                    }
                    isExporting.value = false
                }
            }
        }


    val importDbLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                scope.launch {
                    isImporting.value = true
                    delay(2000) // optional
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        dbHelper.import(ctx, uri, true)
                        Toast.makeText(ctx, R.string.database_imported, Toast.LENGTH_SHORT).show()
                    }
                    isImporting.value = false
                }
            }
        }


    val pdfBitmapConverter = remember { PdfBitmapConverter(ctx) }
    var pdfUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var renderedPages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }

    LaunchedEffect(pdfUri) {
        pdfUri?.let { uri ->
            val pages = pdfBitmapConverter.pdfToBitmap(uri)
            renderedPages = pages
        }
    }

    val choosePdfLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()){
        pdfUri = it
    }

    var showDialog by rememberSaveable { mutableStateOf(false) }

    val dataStoreManager = remember(ctx) {  DataStoreManager(ctx) }
    val currentOption by dataStoreManager.lockOptionFlow.collectAsStateWithLifecycle(initialValue = LockOption.DISABLE)

    if (showDialog) {
        LockOptionDialog(
            onDismiss = { showDialog = false },
            onOptionSelected = { option ->
                scope.launch { dataStoreManager.setLockOption(option) }
            },
            currentOption = currentOption,
            modifier = Modifier
                .then(
                    if (windowInfo.screenWidthInfo is WindowInfo.WindowType.Expanded) {
                        Modifier
                            .fillMaxWidth(0.5f)
                            .fillMaxHeight(0.4f)
                    } else {
                        Modifier
                            .fillMaxWidth(0.7f)
                            .fillMaxHeight(0.6f)
                    }
                )
        )
    }

    if (pdfUri != null) {
        Dialog(
            onDismissRequest = { pdfUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            content = {
                BackHandler { pdfUri = null }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.95f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                ) {
                    ZoomablePdfViewer(pages = renderedPages)
                }
            }
        )
    }


    val languageChangeHelper = LanguageChangeHelper()
    val allLanguages = listOf(
        Language("en", stringResource(id = R.string.english), R.drawable.flag_usa),
        Language("ti", stringResource(id = R.string.tigrigna), R.drawable.flag_eritrea)
    )

    val currentLanguageCode: String = languageChangeHelper.getLanguageCode(ctx).let { code ->
        if (allLanguages.any { it.code == code }) code else "en"
    }

    var currentLanguage by remember { mutableStateOf(currentLanguageCode) }

    val onCurrentLanguageChange: (String) -> Unit = { newLanguage ->
        currentLanguage = newLanguage
        languageChangeHelper.changeLanguage(ctx, newLanguage)
    }

    var showDialogLanguage by rememberSaveable { mutableStateOf(false) }

    if (showDialogLanguage) {
        Dialog(
            onDismissRequest = { showDialogLanguage = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false
            ),
            content = {
                LanguageDropdown(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp),
                    languageList = allLanguages,
                    currentLanguage = currentLanguage,
                    onCurrentLanguageChange = {
                        onCurrentLanguageChange(it)
                        showDialogLanguage = false
                        scope.launch { drawerState.close() }
                    }
                )
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Transparent.copy(0.6f),
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.Black.copy(0.9f),
                drawerContentColor = Color.White,
                modifier = Modifier.widthIn(max = 400.dp)
            ) {
                DrawerHeader()
                HorizontalDivider(color = Color.White.copy(0.3f), thickness = 1.dp)
                DrawerBody(
                    items = menuItems,
                    onItemClick = {
                        when (it.title) {
                            R.string.file -> { scope.launch { choosePdfLauncher.launch("application/pdf"); drawerState.close() } }
                            R.string.profile -> { Toast.makeText(ctx, "Profile Not Available ", Toast.LENGTH_SHORT).show() }
                            R.string.backup -> { scope.launch { drawerState.close(); exportDbLauncher.launch("database_backup_${System.currentTimeMillis()}.zip") } }
                            R.string.restore -> { scope.launch { drawerState.close(); importDbLauncher.launch(arrayOf("application/zip"))} }
                            R.string.language -> { showDialogLanguage = true }
                            R.string.applock_options -> { showDialog = true }
                            R.string.settings -> { Toast.makeText(ctx, "Settings Not Available", Toast.LENGTH_SHORT).show() }
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                AppBar(
                    title = stringResource(id = R.string.top_appbar_home_screen),
                    icon = Icons.Default.Home,
                    backgroundRes = colorResource(id = R.color.Detail_Loan_Table_Total_cell_text1),
                    onBackNavClicked = {
                        scope.launch { drawerState.open() }
                    },
                    actions = {
                        RotationLockToggle()
                        TopBarIcon(
                            icon = Icons.Filled.Backup,
                            onClick = {
                                scope.launch {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        if (!Environment.isExternalStorageManager()) {
                                            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                            intent.data = Uri.fromParts("package", ctx.packageName, null)
                                            ctx.startActivity(intent)
                                            return@launch
                                        }
                                    }

                                    // save to custom directory (requires WRITE_EXTERNAL_STORAGE permission)
                                    val customDir = File(Environment.getExternalStorageDirectory(), "WediHagos214L")

                                    isExporting.value = true
                                    delay(3000)

                                    dbHelper.exportDatabaseToCustomDir(
                                        ctx,
                                        customDir.toString(),
                                        isExporting = isExporting
                                    )
                                }
                            }
                        )
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.home_screen_background1),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp, end = 12.dp)
                        ) {
                            items(homeCategoriesList, key = { category -> category.title }) { category ->
                                HomeCard(
                                    icon = category.icon,
                                    title = category.title
                                ) {
                                    when (category.title) {
                                        R.string.daily_sells -> navController.navigate(Screen.FirstHomeDailySells)
                                        R.string.gabya_management -> navController.navigate(Screen.Gabya)
                                        R.string.transactions -> navController.navigate(Screen.Transaction)
                                        R.string.deal -> requireBiometricAuth(promptManager = promptManager, onUnlock = { navController.navigate(Screen.FarmerDeal) } )
                                        R.string.loans -> requireBiometricAuth(promptManager = promptManager, onUnlock = { navController.navigate(Screen.FarmerLoan) } )
                                        R.string.note -> navController.navigate(Screen.Note)
                                        R.string.work_flow -> requireBiometricAuth(promptManager = promptManager, onUnlock = { navController.navigate(Screen.WorkFlow) } )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isImporting.value || isExporting.value) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent.copy(alpha = 0.6f))
                            .align(Alignment.Center)
                    ) {
                        CircularProgressIndicator(color = Color.Green, strokeWidth = 4.dp)

                        Spacer(modifier = Modifier.padding(8.dp))

                        Text(
                            text = if (isImporting.value) stringResource(id = R.string.please_wait_while_fetching_and_importing_database)
                            else stringResource(id = R.string.please_wait_while_exporting_database),
                            fontFamily = tigrinyaFontFamily,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
}

@Composable
fun LockOptionDialog(
    onDismiss: () -> Unit,
    currentOption: LockOption,
    onOptionSelected: (LockOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconList = listOf(
        Icons.Filled.Lock,
        Icons.Filled.LockOpen,
        Icons.Filled.PhonelinkLock
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        ),
        content = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
            ) {
                Text(
                    text = stringResource(id = R.string.app_lock_options),
                    fontFamily = tigrinyaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp,
                    color = Color.Gray,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.padding(vertical = 20.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LockOption.entries.forEachIndexed { index,option ->
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .selectable(
                                    selected = currentOption == option,
                                    onClick = {
                                        onOptionSelected(option)
                                        onDismiss()
                                    }
                                )
                                .padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = iconList[index],
                                contentDescription = null,
                                modifier = Modifier.weight(1f),
                            )

                            Text(
                                text = option.label,
                                fontFamily = tigrinyaFontFamily,
                                fontSize = 21.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.weight(1.5f),
                            )

                            RadioButton(
                                selected = currentOption == option,
                                onClick = {
                                    onOptionSelected(option)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                colors = RadioButtonDefaults.colors(colorResource(id = R.color.Deal_addFarmer_radio_button))
                            )
                        }
                    }
                }
            }
        }
    )
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ZoomablePdfViewer(pages: List<Bitmap>) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val doubleTapZoom = 2f
    val minZoom = 1f
    val maxZoom = 4f

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.White)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = if (scale < doubleTapZoom) doubleTapZoom else minZoom
                        offset = Offset.Zero
                    }
                )
            }
    ) {
        // These are now available from BoxWithConstraintsScope
        val maxWidthPx = constraints.maxWidth.toFloat()
        val maxHeightPx = constraints.maxHeight.toFloat()

        val state = rememberTransformableState { zoomChange, panChange, _ ->
            val newScale = (scale * zoomChange).coerceIn(minZoom, maxZoom)

            val contentWidth = maxWidthPx * newScale
            val contentHeight = maxHeightPx * newScale

            val maxOffsetX = ((contentWidth - maxWidthPx) / 2).coerceAtLeast(0f)
            val maxOffsetY = ((contentHeight - maxHeightPx) / 2).coerceAtLeast(0f)

            scale = newScale

            val newOffset = offset + panChange
            offset = Offset(
                x = newOffset.x.coerceIn(-maxOffsetX, maxOffsetX),
                y = newOffset.y.coerceIn(-maxOffsetY, maxOffsetY)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .transformable(state = state)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y,
                    clip = true
                )
        ) {
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(vertical = 16.dp, horizontal = 30.dp)
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                itemsIndexed(pages) { index, bitmap ->
                    Column(
                        modifier = Modifier
                            .padding(8.dp)
                            .aspectRatio(1f / 1.41f) // A4 aspect
                            .background(Color.LightGray.copy(alpha = 0.2f))
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                            .shadow(2.dp, RoundedCornerShape(8.dp))
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.weight(1f)
                        )
                        Text(text = "${stringResource(id = R.string.page)} ${index + 1}",
                            fontFamily = tigrinyaFontFamily,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("ContextCastToActivity")
@Preview
@Composable
private fun HomeScreenPreview() {
    WediHagosBusinessModel1Theme {
        HomeScreen(
            navController = rememberNavController(),
            promptManager = BiometricPromptManager(LocalContext.current as AppCompatActivity)
        )
    }
}
