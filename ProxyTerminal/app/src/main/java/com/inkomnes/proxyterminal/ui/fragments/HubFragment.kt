package com.inkomnes.proxyterminal.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.databinding.FragmentHubBinding
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HubFragment : Fragment() {

    private var _binding: FragmentHubBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProxyViewModel by activityViewModels()

    private var isTapePlaying = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHubBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Animasi masuk halus saat halaman Hub ditampilkan
        binding.root.alpha = 0f
        binding.root.animate()
            .alpha(1f)
            .setDuration(280L)
            .start()

        setupCassetteInteraction()
        observeDashboardData()
        setupQuickButtons()
    }

    private fun setupCassetteInteraction() {
        binding.cassetteTapeView.setOnClickListener {
            isTapePlaying = !isTapePlaying
            if (isTapePlaying) {
                binding.cassetteTapeView.startSpinning()
                Toast.makeText(requireContext(), "▶ TAPE DECK: PLAYING", Toast.LENGTH_SHORT).show()
            } else {
                binding.cassetteTapeView.stopSpinning()
                Toast.makeText(requireContext(), "❚❚ TAPE DECK: PAUSED", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeDashboardData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // 1. Pantau Profil & Saldo Cash + E-Wallet
                launch {
                    viewModel.userProfile.collect { user ->
                        if (user != null) {
                            binding.tvProxyOperator.text = "OP: ${user.nama.uppercase()}"
                            val total = user.saldoCash + user.saldoEwallet
                            binding.tvTotalSaldo.text = formatRupiah(total)
                            binding.tvSaldoCash.text = formatRupiah(user.saldoCash)
                            binding.tvSaldoEwallet.text = formatRupiah(user.saldoEwallet)
                        }
                    }
                }

                // 2. Pantau Total Pemasukan & Pengeluaran
                launch {
                    viewModel.allTransaksi.collect { list ->
                        val totalIn = list.filter { it.jenis == "IN" }.sumOf { it.nominal }
                        val totalOut = list.filter { it.jenis == "OUT" }.sumOf { it.nominal }
                        binding.tvSummaryIn.text = "+ ${formatRupiah(totalIn)}"
                        binding.tvSummaryOut.text = "- ${formatRupiah(totalOut)}"
                    }
                }

                // 3. Pantau Radar Tugas Aktif
                launch {
                    viewModel.kegiatanAktif.collect { tasks ->
                        binding.tvRadarTasks.text = if (tasks.isEmpty()) {
                            "• Tugas Aktif: 0 agenda menunggu"
                        } else {
                            "• Tugas Aktif: ${tasks.size} agenda (Terdekat: ${tasks.first().namaKegiatan})"
                        }
                    }
                }

                // 4. Pantau Radar Hutang & Piutang Belum Lunas
                launch {
                    viewModel.allHutang.collect { hutangList ->
                        val belumLunas = hutangList.filter { !it.statusLunas }
                        binding.tvRadarDebts.text = if (belumLunas.isEmpty()) {
                            "• Hutang / Piutang Aktif: Semua lunas"
                        } else {
                            val totalNominal = belumLunas.sumOf { it.nominal }
                            "• Hutang / Piutang Aktif: ${belumLunas.size} catatan (${formatRupiah(totalNominal)})"
                        }
                    }
                }
            }
        }
    }

    private fun setupQuickButtons() {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigation)

        binding.btnQuickTransaksi.setOnClickListener {
            bottomNav?.selectedItemId = R.id.nav_finance
        }

        binding.btnQuickTask.setOnClickListener {
            bottomNav?.selectedItemId = R.id.nav_tasks
        }
    }

    private fun formatRupiah(amount: Long): String {
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}