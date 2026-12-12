package com.inkomnes.proxyterminal

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(HubFragment(), "// COMMAND HUB", isVault = false)
        }

        setupNavigation()
        setupLockButton()
    }

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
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

    private fun loadFragment(fragment: Fragment, headerTitle: String, isVault: Boolean) {
        binding.tvHeaderScreenTitle.text = headerTitle

        // Aktifkan blokir screenshot (FLAG_SECURE) khusus saat berada di layar VAULT
        if (isVault) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            viewModel.setVaultUnlocked(false) // Kunci ulang vault setiap pindah tab
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun setupLockButton() {
        binding.tvLockNow.setOnClickListener {
            viewModel.setAppUnlocked(false)
            val intent = Intent(this, AuthActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}