package com.example.wedihagosbusinessmodel1.ui.dailySells.seachAllSells

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.wedihagosbusinessmodel1.ImportantObjects.requireBiometricAuth
import com.example.wedihagosbusinessmodel1.ImportantObjects.toShortDateString
import com.example.wedihagosbusinessmodel1.R
import com.example.wedihagosbusinessmodel1.components.CustomStickyHeader
import com.example.wedihagosbusinessmodel1.components.EmptyItems1
import com.example.wedihagosbusinessmodel1.components.biometricPrompt.BiometricPromptManager
import com.example.wedihagosbusinessmodel1.data.entities.sellsEntities.GeneralTransported
import com.example.wedihagosbusinessmodel1.navigation.Screen
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.addCode.AddGeneralTransportedViewModel
import com.example.wedihagosbusinessmodel1.ui.dailySells.code.homeCode.GeneralTransportedCard
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllGeneralTransportedFilter(
    dateRange: ClosedRange<LocalDate>?,
    addGeneralTransportedViewModel: AddGeneralTransportedViewModel,
    navController: NavController,
    promptManager: BiometricPromptManager
) {

    val getGeneralTransportedWithCodesList by addGeneralTransportedViewModel.getAllGeneralTransportedWithCodes.collectAsStateWithLifecycle(initialValue = emptyList())

    val generalTransportedWithCodesInRange by remember(getGeneralTransportedWithCodesList,dateRange) {
        derivedStateOf {
            val ranged = dateRange?.let { range -> getGeneralTransportedWithCodesList.filter { it.generalTransported.date in range } } ?: getGeneralTransportedWithCodesList
            ranged.sortedBy { it.generalTransported.date }
        }
    }

    val longSelectedIds = remember { mutableStateListOf<Int>() }

    fun isLongSelected(generalTransported: GeneralTransported) : Boolean {
        return longSelectedIds.contains(generalTransported.generalTransportedId)
    }

    fun toggleLongSelection(generalTransported: GeneralTransported) {
        if (longSelectedIds.contains(generalTransported.generalTransportedId)) longSelectedIds.remove(generalTransported.generalTransportedId)
        else longSelectedIds.add(generalTransported.generalTransportedId)
    }

    if (generalTransportedWithCodesInRange.isEmpty()) {
        EmptyItems1(message = stringResource(id = R.string.empty_general_transported_list))
    } else {
        val groupedByDate = generalTransportedWithCodesInRange.groupBy { it.generalTransported.date }

        LazyColumn {
            groupedByDate.forEach { (date, generalTransportedForDate) ->
                stickyHeader {
                    CustomStickyHeader(date.toShortDateString())
                }

                items(generalTransportedForDate, key = { it.generalTransported.generalTransportedId }) { generalTransportedWithCode ->
                    GeneralTransportedCard(
                        generalTransported = generalTransportedWithCode.generalTransported,
                        onDeleteClicked = {},
                        isLongSelected = isLongSelected(generalTransportedWithCode.generalTransported),
                        onClicked = {
                            if (longSelectedIds.isNotEmpty()) {
                                toggleLongSelection(generalTransportedWithCode.generalTransported)
                            } else {
                                val generalTransportedId =
                                    generalTransportedWithCode.generalTransported.generalTransportedId
                                navController.navigate(Screen.Code(generalTransportedId))
                            }
                        },
                        onLongClicked = {
                            requireBiometricAuth(promptManager = promptManager, onUnlock = { toggleLongSelection(generalTransportedWithCode.generalTransported) })
                        },
                        onEditClicked = { navController.navigate(Screen.EditCode(generalTransportedWithCode.generalTransported.generalTransportedId )) },
                        generalTransportedWithCodes = generalTransportedWithCode
                    )
                }
            }
        }
    }
}
