package com.example.wedihagosbusinessmodel1.components.biometricPrompt

import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class BiometricPromptManager(
    private val activity: AppCompatActivity
) {
    private val resultChannel = Channel<BiometricResult>()
    val promptResult = resultChannel.receiveAsFlow()


    fun showBiometricPrompt(
        title: String,
        description: String,
        onSucceeded: (result: BiometricPrompt.AuthenticationResult) -> Unit ={},
        onFailed: () -> Unit = {},
        onError: (errorString: String) -> Unit = {}
    ) {
        val manager = BiometricManager.from(activity)

        // On devices with no biometric hardware, fall back to credential-only
        val authenticators = when {
            Build.VERSION.SDK_INT >= 30 -> BIOMETRIC_STRONG or DEVICE_CREDENTIAL
            else -> BIOMETRIC_STRONG
        }

        val credentialOnlyAuthenticators = DEVICE_CREDENTIAL  // PIN/pattern/password only

        val canAuthBiometric = manager.canAuthenticate(authenticators)
        val canAuthCredential = manager.canAuthenticate(credentialOnlyAuthenticators)

        when {
            // No hardware AND no credential set → redirect to settings
            canAuthBiometric == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE &&
                    canAuthCredential == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                resultChannel.trySend(BiometricResult.AuthenticationNotSet)
                return
            }

            // No biometric hardware but credential exists → use credential-only prompt
            canAuthBiometric == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE &&
                    canAuthCredential == BiometricManager.BIOMETRIC_SUCCESS -> {
                launchCredentialOnlyPrompt(title, description, onSucceeded, onError)
                return
            }

            canAuthBiometric == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                resultChannel.trySend(BiometricResult.HardwareNotAvailable)
                return
            }

            canAuthBiometric == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                resultChannel.trySend(BiometricResult.AuthenticationNotSet)
                return
            }
        }

        // Normal biometric prompt (devices with fingerprint/face)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setDescription(description)
            .setAllowedAuthenticators(authenticators)
            .apply {
                if (Build.VERSION.SDK_INT < 30) setNegativeButtonText("Cancel")
            }
            .build()

        BiometricPrompt(activity, makeCallback(onSucceeded, onFailed, onError))
            .authenticate(promptInfo)
    }

    // Credential-only prompt (PIN/pattern/password, no biometric)
    private fun launchCredentialOnlyPrompt(
        title: String,
        description: String,
        onSucceeded: (BiometricPrompt.AuthenticationResult) -> Unit,
        onError: (String) -> Unit
    ) {
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setDescription(description)
            .setAllowedAuthenticators(DEVICE_CREDENTIAL)  // no BIOMETRIC_STRONG
            // Do NOT set negative button text when using DEVICE_CREDENTIAL alone
            .build()

        BiometricPrompt(activity, makeCallback(onSucceeded, {}, onError))
            .authenticate(promptInfo)
    }

    private fun makeCallback(
        onSucceeded: (BiometricPrompt.AuthenticationResult) -> Unit,
        onFailed: () -> Unit,
        onError: (String) -> Unit
    ) = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            super.onAuthenticationSucceeded(result)
            onSucceeded(result)
        }
        override fun onAuthenticationFailed() {
            super.onAuthenticationFailed()
            onFailed()
        }
        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            super.onAuthenticationError(errorCode, errString)
            onError(errString.toString())
        }
    }

    sealed interface BiometricResult {
        data object FeatureNotAvailable: BiometricResult
        data object HardwareNotAvailable: BiometricResult
        data object AuthenticationSuccess: BiometricResult
        data class AuthenticationError(val error: String) : BiometricResult
        data object AuthenticationFailed: BiometricResult
        data object AuthenticationNotSet: BiometricResult
    }
}

enum class AuthenticationState { Locked, Unlocked }