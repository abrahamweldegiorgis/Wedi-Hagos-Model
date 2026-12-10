package com.example.wedihagosbusinessmodel1.ui.homeApp

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


enum class LockOption(val label: String) {
    ENABLE("Enable App Lock"),
    DISABLE("Disable App Lock"),
    AUTO("Auto-Lock on Background");

    companion object {
        fun fromString(value: String?): LockOption {
            return entries.find { it.name == value } ?: DISABLE
        }
    }
}

private val Context.dataStore by preferencesDataStore(name = "app_settings")

class DataStoreManager(private val context: Context) {

    companion object {
        private val LOCK_OPTION_KEY = stringPreferencesKey("lock_option")
//        private val ROTATION_IS_LOCKED = booleanPreferencesKey("rotation_is_locked")
    }

    val lockOptionFlow: Flow<LockOption> = context.dataStore.data.map { preferences ->
        LockOption.fromString(preferences[LOCK_OPTION_KEY])
    }

    suspend fun setLockOption(option: LockOption) {
        context.dataStore.edit { preferences ->
            preferences[LOCK_OPTION_KEY] = option.name
        }
    }
}



class HomeViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    companion object {
        private const val KEY_SHOW_SPLASH = "show_splash"
    }

    // MutableState that survives config changes
    var showSplash = mutableStateOf(savedStateHandle.get<Boolean>(KEY_SHOW_SPLASH) ?: true)
        private set

    init {
        // Simulate splash delay
        viewModelScope.launch {
            delay(10500)
            savedStateHandle[KEY_SHOW_SPLASH] = false
            showSplash.value = false
        }
    }

}