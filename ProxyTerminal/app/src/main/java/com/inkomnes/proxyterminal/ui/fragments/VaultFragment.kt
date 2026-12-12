package com.inkomnes.proxyterminal.ui.fragments

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import com.inkomnes.proxyterminal.databinding.FragmentVaultBinding
import com.inkomnes.proxyterminal.ui.adapters.VaultAdapter
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import kotlinx.coroutines.launch

class VaultFragment : Fragment() {

    private var _binding: FragmentVaultBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProxyViewModel by activityViewModels()
    private lateinit var vaultAdapter: VaultAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVaultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupGatekeeper()
        setupVaultActions()
        observeVaultData()
    }

    private fun setupRecyclerView() {
        vaultAdapter = VaultAdapter(
            onCopyClick = { secretText ->
                copyWithAutoClear(secretText)
            },
            onDeleteClick = { item ->
                viewModel.hapusVaultItem(item)
                Toast.makeText(requireContext(), "Item dihapus dari Vault", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvVaultItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = vaultAdapter
        }
    }

    private fun setupGatekeeper() {
        binding.btnUnlockVault.setOnClickListener {
            val pin = binding.etVaultPin.text.toString().trim()
            if (pin.length != 6) {
                Toast.makeText(requireContext(), "Masukkan 6 digit PIN", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.verifyPin(pin) { isValid ->
                if (isValid) {
                    binding.etVaultPin.text.clear()
                    viewModel.setVaultUnlocked(true)
                } else {
                    Toast.makeText(requireContext(), "ACCESS DENIED: PIN SALAH!", Toast.LENGTH_SHORT).show()
                    binding.etVaultPin.text.clear()
                }
            }
        }
    }

    private fun setupVaultActions() {
        binding.btnTabCredential.setOnClickListener {
            viewModel.setVaultTipe("CREDENTIAL")
            updateModeUI("CREDENTIAL")
        }

        binding.btnTabNote.setOnClickListener {
            viewModel.setVaultTipe("NOTE")
            updateModeUI("NOTE")
        }

        binding.btnSimpanVault.setOnClickListener {
            val tipe = viewModel.vaultFilterTipe.value
            val judul = binding.etVaultJudul.text.toString().trim()
            val username = binding.etVaultUsername.text.toString().trim()
            val secret = binding.etVaultSecret.text.toString().trim()

            if (judul.isBlank() || secret.isBlank()) {
                Toast.makeText(requireContext(), "Judul & isi rahasia wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.simpanVaultItem(
                VaultItemEntity(
                    tipe = tipe,
                    judulLayanan = judul,
                    usernameEmail = if (tipe == "CREDENTIAL") username else "",
                    passwordOrContent = secret
                )
            )

            binding.etVaultJudul.text.clear()
            binding.etVaultUsername.text.clear()
            binding.etVaultSecret.text.clear()
            Toast.makeText(requireContext(), "Tersimpan & terenkripsi AES-256!", Toast.LENGTH_SHORT).show()
        }

        binding.etSearchVault.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setVaultQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun updateModeUI(tipe: String) {
        if (tipe == "CREDENTIAL") {
            binding.btnTabCredential.setBackgroundResource(R.drawable.bg_zzz_button_primary)
            binding.btnTabCredential.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_matte_asphalt))
            binding.btnTabNote.setBackgroundResource(R.drawable.bg_zzz_card)
            binding.btnTabNote.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))

            binding.tvVaultFormHeader.text = "// STORE NEW CREDENTIAL"
            binding.etVaultUsername.visibility = View.VISIBLE
            binding.etVaultSecret.hint = "Password rahasia"
        } else {
            binding.btnTabNote.setBackgroundResource(R.drawable.bg_zzz_button_primary)
            binding.btnTabNote.setTextColor(ContextCompat.getColor(requireContext(), R.color.bg_matte_asphalt))
            binding.btnTabCredential.setBackgroundResource(R.drawable.bg_zzz_card)
            binding.btnTabCredential.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))

            binding.tvVaultFormHeader.text = "// STORE SECURE NOTE"
            binding.etVaultUsername.visibility = View.GONE
            binding.etVaultSecret.hint = "Isi catatan / recovery code rahasia..."
        }
    }

    private fun copyWithAutoClear(secret: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ProxyVaultSecret", secret))
        Toast.makeText(requireContext(), "Disalin! Clipboard akan dihapus otomatis dalam 30 detik", Toast.LENGTH_SHORT).show()

        Handler(Looper.getMainLooper()).postDelayed({
            try {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            } catch (_: Exception) {
            }
        }, 30_000L)
    }

    private fun observeVaultData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isVaultUnlocked.collect { unlocked ->
                        if (unlocked) {
                            binding.layoutVaultLocked.visibility = View.GONE
                            binding.layoutVaultUnlocked.visibility = View.VISIBLE
                        } else {
                            binding.layoutVaultLocked.visibility = View.VISIBLE
                            binding.layoutVaultUnlocked.visibility = View.GONE
                        }
                    }
                }
                launch {
                    viewModel.vaultItems.collect { items ->
                        vaultAdapter.submitList(items)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}