package com.inkomnes.proxyterminal.ui.fragments

import android.graphics.Color
import android.os.Bundle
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
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import com.inkomnes.proxyterminal.databinding.FragmentFinanceBinding
import com.inkomnes.proxyterminal.ui.adapters.TransaksiAdapter
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import kotlinx.coroutines.launch

class FinanceFragment : Fragment() {

    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProxyViewModel by activityViewModels()
    private lateinit var transaksiAdapter: TransaksiAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupPieChartStyle()
        setupListeners()
        observeFinanceData()
    }

    private fun setupRecyclerView() {
        transaksiAdapter = TransaksiAdapter { transaksi ->
            viewModel.hapusTransaksi(transaksi)
            Toast.makeText(requireContext(), "Transaksi dihapus & saldo dikembalikan", Toast.LENGTH_SHORT).show()
        }
        binding.rvTransaksi.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transaksiAdapter
        }
    }

    private fun setupPieChartStyle() {
        binding.pieChartExpense.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(ContextCompat.getColor(requireContext(), R.color.surface_dark_crt))
            holeRadius = 52f
            transparentCircleRadius = 56f
            setCenterText("EXPENSES")
            setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            setCenterTextSize(12f)
            legend.textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(10f)
            setNoDataText("Belum ada data pengeluaran")
            setNoDataTextColor(ContextCompat.getColor(requireContext(), R.color.text_muted))
        }
    }

    private fun setupListeners() {
        binding.btnSimpanTransaksi.setOnClickListener {
            val nominalText = binding.etNominal.text.toString().trim()
            val nominal = nominalText.toLongOrNull() ?: 0L

            if (nominal <= 0L) {
                Toast.makeText(requireContext(), "Masukkan nominal yang valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jenis = if (binding.rbIn.isChecked) "IN" else "OUT"
            val sumberDana = if (binding.rbCash.isChecked) "CASH" else "EWALLET"
            val kategori = binding.etKategori.text.toString().trim().ifBlank { "Umum" }
            val catatan = binding.etCatatan.text.toString().trim()

            viewModel.catatTransaksi(
                jenis = jenis,
                sumberDana = sumberDana,
                nominal = nominal,
                kategori = kategori,
                catatan = catatan
            )

            binding.etNominal.text.clear()
            binding.etKategori.text.clear()
            binding.etCatatan.text.clear()
            Toast.makeText(requireContext(), "Transaksi tercatat!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeFinanceData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allTransaksi.collect { list ->
                    transaksiAdapter.submitList(list)
                    updatePieChart(list)
                }
            }
        }
    }

    private fun updatePieChart(list: List<TransaksiEntity>) {
        val expenses = list.filter { it.jenis == "OUT" }
        if (expenses.isEmpty()) {
            binding.pieChartExpense.clear()
            return
        }

        val groupedByCategory = expenses.groupBy { it.kategori }
            .mapValues { entry -> entry.value.sumOf { it.nominal }.toFloat() }

        val entries = groupedByCategory.map { (kategori, total) ->
            PieEntry(total, kategori)
        }

        val zzzColors = listOf(
            ContextCompat.getColor(requireContext(), R.color.accent_electric_orange),
            ContextCompat.getColor(requireContext(), R.color.accent_cyber_lime),
            ContextCompat.getColor(requireContext(), R.color.badge_ewallet_cyan),
            ContextCompat.getColor(requireContext(), R.color.status_signal_red),
            ContextCompat.getColor(requireContext(), R.color.badge_cash_gold)
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = zzzColors
            valueTextColor = Color.BLACK
            valueTextSize = 10f
            sliceSpace = 2f
        }

        binding.pieChartExpense.data = PieData(dataSet)
        binding.pieChartExpense.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}