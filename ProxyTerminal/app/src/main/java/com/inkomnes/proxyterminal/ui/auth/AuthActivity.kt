package com.inkomnes.proxyterminal.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.inkomnes.proxyterminal.MainActivity
import com.inkomnes.proxyterminal.databinding.ActivityAuthBinding
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val viewModel: ProxyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        checkUserStatus()
        setupListeners()
    }

    private fun checkUserStatus() {
        lifecycleScope.launch {
            val existingUser = viewModel.fetchUserOnce()
            if (existingUser == null) {
                // Mode Setup Pertama Kali
                binding.layoutSetupContainer.visibility = View.VISIBLE
                binding.layoutLoginContainer.visibility = View.GONE
            } else {
                // Mode Login / Unlock
                binding.layoutSetupContainer.visibility = View.GONE
                binding.layoutLoginContainer.visibility = View.VISIBLE
                binding.tvWelcomeUser.text = "// WELCOME BACK, ${existingUser.nama.uppercase()}"
                triggerBiometricPrompt()
            }
        }
    }

    private fun setupListeners() {
        // Tombol Simpan Profil Awal
        binding.btnSimpanSetup.setOnClickListener {
            val nama = binding.etSetupNama.text.toString().trim()
            val pin = binding.etSetupPin.text.toString().trim()
            val cash = binding.etSetupCash.text.toString().toLongOrNull() ?: 0L
            val ewallet = binding.etSetupEwallet.text.toString().toLongOrNull() ?: 0L

            if (pin.length != 6) {
                Toast.makeText(this, "PIN harus tepat 6 digit angka!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.registerUser(
                nama = nama,
                rawPin = pin,
                biometricEnabled = true,
                saldoCashAwal = cash,
                saldoEwalletAwal = ewallet
            )
            navigateToDashboard()
        }

        // Tombol Buka Kunci dengan PIN
        binding.btnUnlockPin.setOnClickListener {
            val inputPin = binding.etLoginPin.text.toString().trim()
            if (inputPin.length != 6) {
                Toast.makeText(this, "Masukkan 6 digit PIN", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.verifyPin(inputPin) { isValid ->
                if (isValid) {
                    viewModel.setAppUnlocked(true)
                    navigateToDashboard()
                } else {
                    Toast.makeText(this, "ACCESS DENIED: PIN SALAH!", Toast.LENGTH_SHORT).show()
                    binding.etLoginPin.text.clear()
                }
            }
        }

        // Tombol Panggil Ulang Biometric
        binding.btnBiometricAuth.setOnClickListener {
            triggerBiometricPrompt()
        }
    }

    private fun triggerBiometricPrompt() {
        val biometricManager = BiometricManager.from(this)
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        )

        if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    viewModel.setAppUnlocked(true)
                    navigateToDashboard()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // Jika dibatalkan, user tetap bisa memakai PIN 6-digit
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("PROXY TERMINAL // VERIFIKASI")
            .setSubtitle("Pindai sidik jari untuk membuka database terenkripsi")
            .setNegativeButtonText("Gunakan PIN")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}