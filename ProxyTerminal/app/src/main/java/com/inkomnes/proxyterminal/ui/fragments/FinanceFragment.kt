package com.inkomnes.proxyterminal.ui.fragments

import android.app.DatePickerDialog
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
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
import com.inkomnes.proxyterminal.ui.adapters.HutangAdapter
import com.inkomnes.proxyterminal.ui.adapters.TransaksiAdapter
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FinanceFragment : Fragment() {

    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProxyViewModel by activityViewModels()

    private lateinit var transaksiAdapter: TransaksiAdapter
    private lateinit var hutangAdapter: HutangAdapter

    private val tempoCalendar: Calendar = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_MONTH, 7)
    }

    private var cachedTransaksi: List<TransaksiEntity> = emptyList()

    private val createCsvLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            writeCsvToUri(uri)
        }
    }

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
        setupRecyclerViews()
        setupPieChartStyle()
        setupListeners()
        observeFinanceData()
    }

    private fun setupRecyclerViews() {
        transaksiAdapter = TransaksiAdapter { transaksi ->
            viewModel.hapusTransaksi(transaksi)
            Toast.makeText(requireContext(), "Transaksi dihapus & saldo dikembalikan", Toast.LENGTH_SHORT).show()
        }
        binding.rvTransaksi.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transaksiAdapter
        }

        hutangAdapter = HutangAdapter(
            onToggleLunasClick = { hutang ->
                viewModel.toggleStatusHutang(hutang)
            },
            onDeleteClick = { hutang ->
                viewModel.hapusHutang(hutang)
                Toast.makeText(requireContext(), "Catatan hutang dihapus", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvHutang.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hutangAdapter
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
        // 1. Simpan Transaksi Cash / E-Wallet
// 0. Toggle Mode Form: OUT / IN vs TRANSFER
        binding.rgJenisTransaksi.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbTransfer) {
                binding.rbCash.text = "E-WALLET → CASH (TARIK)"
                binding.rbEwallet.text = "CASH → E-WALLET (SETOR)"
                binding.etKategori.setText("Transfer Saldo")
                binding.etKategori.isEnabled = false
                binding.btnSimpanTransaksi.text = "EXECUTE BALANCE TRANSFER"
            } else {
                binding.rbCash.text = "DOMPET CASH"
                binding.rbEwallet.text = "E-WALLET / BANK"
                if (binding.etKategori.text.toString() == "Transfer Saldo") {
                    binding.etKategori.text.clear()
                }
                binding.etKategori.isEnabled = true
                binding.btnSimpanTransaksi.text = "RECORD TRANSACTION"
            }
        }

        // 1. Simpan Transaksi Cash / E-Wallet / Transfer
        binding.btnSimpanTransaksi.setOnClickListener {
            val nominalText = binding.etNominal.text.toString().trim()
            val nominal = nominalText.toLongOrNull() ?: 0L

            if (nominal <= 0L) {
                Toast.makeText(requireContext(), "Masukkan nominal yang valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val catatan = binding.etCatatan.text.toString().trim()

            if (binding.rbTransfer.isChecked) {
                val tarikTunaiKeCash = binding.rbCash.isChecked
                viewModel.catatTransferSaldo(
                    nominal = nominal,
                    tarikTunaiKeCash = tarikTunaiKeCash,
                    catatan = catatan
                )
                Toast.makeText(requireContext(), "Transfer saldo berhasil dieksekusi!", Toast.LENGTH_SHORT).show()
            } else {
                val jenis = if (binding.rbIn.isChecked) "IN" else "OUT"
                val sumberDana = if (binding.rbCash.isChecked) "CASH" else "EWALLET"
                val kategori = binding.etKategori.text.toString().trim().ifBlank { "Umum" }

                viewModel.catatTransaksi(
                    jenis = jenis,
                    sumberDana = sumberDana,
                    nominal = nominal,
                    kategori = kategori,
                    catatan = catatan
                )
                Toast.makeText(requireContext(), "Transaksi tercatat!", Toast.LENGTH_SHORT).show()
            }

            binding.etNominal.text.clear()
            binding.etCatatan.text.clear()
            if (!binding.rbTransfer.isChecked) {
                binding.etKategori.text.clear()
            }
        }
        // 2. Pilih Tanggal Jatuh Tempo Hutang
        binding.btnPilihTempoHutang.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    tempoCalendar.set(Calendar.YEAR, year)
                    tempoCalendar.set(Calendar.MONTH, month)
                    tempoCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
                    val sdf = SimpleDateFormat("dd MMM yyyy", localeId)
                    binding.btnPilihTempoHutang.text = "TEMPO: ${sdf.format(tempoCalendar.time)}"
                },
                tempoCalendar.get(Calendar.YEAR),
                tempoCalendar.get(Calendar.MONTH),
                tempoCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // 3. Simpan Catatan Hutang / Piutang
        binding.btnSimpanHutang.setOnClickListener {
            val nama = binding.etHutangNama.text.toString().trim()
            val nominal = binding.etHutangNominal.text.toString().trim().toLongOrNull() ?: 0L
            val tipe = if (binding.rbHutang.isChecked) "HUTANG" else "PIUTANG"

            if (nama.isBlank() || nominal <= 0L) {
                Toast.makeText(requireContext(), "Isi nama orang & nominal!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.tambahHutang(
                namaOrang = nama,
                nominal = nominal,
                tipe = tipe,
                jatuhTempo = tempoCalendar.timeInMillis
            )

            binding.etHutangNama.text.clear()
            binding.etHutangNominal.text.clear()
            Toast.makeText(requireContext(), "Catatan $tipe tersimpan!", Toast.LENGTH_SHORT).show()
        }

        // 4. Export Laporan Mutasi ke CSV
        binding.btnExportCsv.setOnClickListener {
            if (cachedTransaksi.isEmpty()) {
                Toast.makeText(requireContext(), "Belum ada data transaksi untuk diekspor", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmm", localeId).format(System.currentTimeMillis())
            createCsvLauncher.launch("ProxyTerminal_Finance_$fileStamp.csv")
        }
    }

    private fun observeFinanceData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.allTransaksi.collect { list ->
                        cachedTransaksi = list
                        transaksiAdapter.submitList(list)
                        updatePieChart(list)
                    }
                }
                launch {
                    viewModel.allHutang.collect { hutangList ->
                        hutangAdapter.submitList(hutangList)
                    }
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

    private fun writeCsvToUri(uri: Uri) {
        try {
            val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", localeId)

            requireContext().contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write("ID;Tanggal;Jenis;Sumber Dana;Kategori;Nominal;Catatan\n")
                for (item in cachedTransaksi) {
                    val cleanCatatan = item.catatan.replace(";", ",").replace("\n", " ")
                    val cleanKategori = item.kategori.replace(";", ",")
                    writer.write(
                        "${item.idTransaksi};${sdf.format(item.tanggal)};${item.jenis};${item.sumberDana};$cleanKategori;${item.nominal};$cleanCatatan\n"
                    )
                }
            }
            Toast.makeText(requireContext(), "Export CSV berhasil disimpan!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal export CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}