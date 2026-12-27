package com.desktopultra.app

import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.desktopultra.app.databinding.ActivityLockBinding
import com.google.android.material.snackbar.Snackbar
import java.util.concurrent.Executor

/**
 * Entry point of the app. If the app lock is disabled it immediately forwards to
 * MainActivity. Otherwise it asks for biometrics (with a PIN fallback).
 */
class LockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!Prefs.lockEnabled) {
            startMain()
            return
        }

        binding = ActivityLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnUnlock.setOnClickListener { showBiometric() }
        binding.btnPin.setOnClickListener { showPinDialog() }

        showBiometric()
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    /** While the app is locked, the back button must not reveal anything. */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!Prefs.lockEnabled) super.onBackPressed()
        // locked: swallow the event
    }

    private fun showBiometric() {
        val executor: Executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    startMain()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // Stay on the lock screen; user can tap "Use PIN".
                }
            })

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setSubtitle(getString(R.string.lock_subtitle))
            .setNegativeButtonText(getString(R.string.use_pin))
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info)
    }

    private fun showPinDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(12))
            hint = getString(R.string.enter_pin)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.enter_pin)
            .setView(input)
            .setPositiveButton(R.string.unlock) { _, _ ->
                if (Prefs.checkPin(input.text.toString())) {
                    startMain()
                } else {
                    Snackbar.make(binding.root, R.string.wrong_pin, Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }
}
