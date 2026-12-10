package com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.AuthenticationState
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.theme.WediHagosBusinessModel1Theme
import java.time.LocalDate

@Composable
fun GeneralTransportedScreen(
    date: LocalDate,
    navController: NavController,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel,
    promptManager: BiometricPromptManager,
    authenticationState: AuthenticationState,
    onAuthenticationSuccess: () -> Unit = {}
) {

    LaunchedEffect(date) {
        addGeneralTransportedViewModel.setDate(date)
    }

    val generalTransportedList by addGeneralTransportedViewModel.getGeneralTransportedWithCodesByDate.collectAsStateWithLifecycle()

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(generalTransported: GeneralTransported) : Boolean {
        return longSelectedIds.contains(generalTransported.generalTransportedId)
    }

    fun toggleLongSelection(generalTransported: GeneralTransported) {
        if (longSelectedIds.contains(generalTransported.generalTransportedId)) {
            longSelectedIds.remove(generalTransported.generalTransportedId)
        } else {
            longSelectedIds.add(generalTransported.generalTransportedId)
        }
    }

    LaunchedEffect(authenticationState) {
        if (authenticationState == AuthenticationState.Locked) longSelectedIds.clear()
    }

    Scaffold(
        containerColor = colorResource(id = R.color.white),
        floatingActionButton = {
                // State to track if any card is selected
                if (longSelectedIds.isEmpty()) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddGeneralTransported("$date")) },
                    modifier = Modifier
                        .padding(all = 5.dp)
                        .border(
                            1.dp,
                            color = colorResource(id = R.color.Deal_FloatingButton_background),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    containerColor = colorResource(id = R.color.Deal_FloatingButton_text),
                    contentColor = colorResource(id = R.color.Deal_FloatingButton_background),
                    content = { Icon(imageVector = Icons.Default.Add, contentDescription = null) }
                )
            }
        }
    ) { innerPadding ->
        if (generalTransportedList.isEmpty()) {
            EmptyItems1(message = stringResource(id = R.string.empty_general_transported_list))
        } else {
            LazyColumn(modifier = Modifier.padding(innerPadding)) {
                items(generalTransportedList, key = { it.generalTransported.generalTransportedId }) { generalTransportedWithCode ->
                    GeneralTransportedCard(
                        generalTransported = generalTransportedWithCode.generalTransported,
                        onDeleteClicked = {
                            addGeneralTransportedViewModel.deleteGeneralTransported(generalTransportedWithCode.generalTransported)
                            longSelectedIds.remove(generalTransportedWithCode.generalTransported.generalTransportedId)
                        },
                        isLongSelected = isLongSelected(generalTransportedWithCode.generalTransported),
                        onClicked = {
                            if (longSelectedIds.isNotEmpty()) toggleLongSelection(generalTransportedWithCode.generalTransported)
                            else navController.navigate(Screen.Code(generalTransportedWithCode.generalTransported.generalTransportedId))
                        },
                        onLongClicked = {
                            if (authenticationState == AuthenticationState.Unlocked) toggleLongSelection(generalTransportedWithCode.generalTransported)
                            else requireBiometricAuth(
                                promptManager = promptManager,
                                onUnlock = {
                                    toggleLongSelection(generalTransportedWithCode.generalTransported)
                                    onAuthenticationSuccess()
                                })
                        },
                        onEditClicked = {
                            val generalTransportedId = generalTransportedWithCode.generalTransported.generalTransportedId
                            navController.navigate(Screen.EditGeneralTransported(generalTransportedId))
                        },
                        generalTransportedWithCodes = generalTransportedWithCode
                    )
                }
            }
        }
    }
}


@SuppressLint("ContextCastToActivity")
@Preview
@Composable
private fun GeneralTransportedScreenPreview() {
    WediHagosBusinessModel1Theme {
        GeneralTransportedScreen(
            date = LocalDate.now(),
            navController = rememberNavController(),
            addGeneralTransportedViewModel = AddGeneralTransportedViewModel(),
            promptManager = BiometricPromptManager(LocalContext.current as AppCompatActivity),
            authenticationState = AuthenticationState.Unlocked
        )
    }
}