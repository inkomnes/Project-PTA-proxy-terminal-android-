package com.inkomnes.proxyterminal

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.inkomnes.proxyterminal.databinding.ActivityMainBinding
import com.inkomnes.proxyterminal.ui.auth.AuthActivity
import com.inkomnes.proxyterminal.ui.fragments.FinanceFragment
import com.inkomnes.proxyterminal.ui.fragments.HubFragment
import com.inkomnes.proxyterminal.ui.fragments.TasksFragment
import com.inkomnes.proxyterminal.ui.fragments.VaultFragment
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ProxyViewModel by viewModels()
    private val autoLockTimeoutMillis = 30_000L // 30 detik
    private var currentNavId: Int = R.id.nav_hub

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Cek apakah sesi sebelumnya sudah melewati batas 30 detik sebelum merender UI
        if (isSessionExpired()) {
            redirectToAuth()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            currentNavId = R.id.nav_hub
            loadFragment(HubFragment(), "// COMMAND HUB", isVault = false, animate = false)
        }

        setupNavigation()
        setupLockButton()
        setupAppLifecycleObserver()
    }

    private fun setupAppLifecycleObserver() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) {
                getSharedPreferences("proxy_session_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putLong("last_background_time", System.currentTimeMillis())
                    .apply()
            }

            override fun onStart(owner: LifecycleOwner) {
                if (isSessionExpired()) {
                    redirectToAuth()
                } else {
                    clearBackgroundTimer()
                }
            }
        })
    }

    private fun isSessionExpired(): Boolean {
        val prefs = getSharedPreferences("proxy_session_prefs", Context.MODE_PRIVATE)
        val lastBgTime = prefs.getLong("last_background_time", 0L)
        if (lastBgTime == 0L) return false
        return (System.currentTimeMillis() - lastBgTime) >= autoLockTimeoutMillis
    }

    private fun clearBackgroundTimer() {
        getSharedPreferences("proxy_session_prefs", Context.MODE_PRIVATE)
            .edit()
            .remove("last_background_time")
            .apply()
    }

    private fun redirectToAuth() {
        clearBackgroundTimer()
        viewModel.setAppUnlocked(false)
        val intent = Intent(this, AuthActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (item.itemId == currentNavId) return@setOnItemSelectedListener true
            currentNavId = item.itemId

            when (item.itemId) {
                R.id.nav_hub -> {
                    loadFragment(HubFragment(), "// COMMAND HUB", isVault = false)
                    true
                }
                R.id.nav_finance -> {
                    loadFragment(FinanceFragment(), "// FINANCE LEDGER", isVault = false)
                    true
                }
                R.id.nav_tasks -> {
                    loadFragment(TasksFragment(), "// TASK & REMINDER", isVault = false)
                    true
                }
                R.id.nav_vault -> {
                    loadFragment(VaultFragment(), "// ENCRYPTED VAULT", isVault = true)
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(
        fragment: Fragment,
        headerTitle: String,
        isVault: Boolean,
        animate: Boolean = true
    ) {
        // Animasi perubahan teks header
        binding.tvHeaderScreenTitle.alpha = 0.2f
        binding.tvHeaderScreenTitle.text = headerTitle
        binding.tvHeaderScreenTitle.animate()
            .alpha(1f)
            .setDuration(220L)
            .start()

        if (isVault) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            viewModel.setVaultUnlocked(false)
        }

        val transaction = supportFragmentManager.beginTransaction()
        if (animate) {
            transaction.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
        }
        transaction.replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun setupLockButton() {
        binding.tvLockNow.setOnClickListener {
            redirectToAuth()
        }
    }
}