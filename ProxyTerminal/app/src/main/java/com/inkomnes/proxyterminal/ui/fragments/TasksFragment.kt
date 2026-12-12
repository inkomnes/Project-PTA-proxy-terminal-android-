package com.inkomnes.proxyterminal.ui.fragments

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import com.inkomnes.proxyterminal.databinding.FragmentTasksBinding
import com.inkomnes.proxyterminal.ui.adapters.KegiatanAdapter
import com.inkomnes.proxyterminal.ui.viewmodel.ProxyViewModel
import com.inkomnes.proxyterminal.utils.AlarmReceiver
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TasksFragment : Fragment() {

    private var _binding: FragmentTasksBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProxyViewModel by activityViewModels()

    private lateinit var activeAdapter: KegiatanAdapter
    private lateinit var historyAdapter: KegiatanAdapter
    private val selectedCalendar: Calendar = Calendar.getInstance().apply {
        add(Calendar.HOUR_OF_DAY, 1)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requestNotificationPermissionIfNeeded()
        updateWaktuPreview()
        setupRecyclerViews()
        setupListeners()
        observeTasksData()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }
    }

    private fun setupRecyclerViews() {
        activeAdapter = KegiatanAdapter(
            isHistoryMode = false,
            onDoneClick = { task ->
                viewModel.selesaikanKegiatan(task.idKegiatan)
                Toast.makeText(requireContext(), "Mission Complete!", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { task ->
                viewModel.hapusKegiatan(task)
            }
        )

        historyAdapter = KegiatanAdapter(
            isHistoryMode = true,
            onDoneClick = {},
            onDeleteClick = { task ->
                viewModel.hapusKegiatan(task)
            }
        )

        binding.rvTugasAktif.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = activeAdapter
        }

        binding.rvTugasSelesai.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupListeners() {
        binding.btnPilihWaktu.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    selectedCalendar.set(Calendar.YEAR, year)
                    selectedCalendar.set(Calendar.MONTH, month)
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                    TimePickerDialog(
                        requireContext(),
                        { _, hourOfDay, minute ->
                            selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            selectedCalendar.set(Calendar.MINUTE, minute)
                            selectedCalendar.set(Calendar.SECOND, 0)
                            updateWaktuPreview()
                        },
                        selectedCalendar.get(Calendar.HOUR_OF_DAY),
                        selectedCalendar.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnTambahTugas.setOnClickListener {
            val nama = binding.etNamaTugas.text.toString().trim()
            if (nama.isBlank()) {
                Toast.makeText(requireContext(), "Isi judul tugas dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val triggerMillis = selectedCalendar.timeInMillis
            val isAlarm = binding.cbAlarmAktif.isChecked

            viewModel.tambahKegiatan(nama, triggerMillis, isAlarm)

            if (isAlarm && triggerMillis > System.currentTimeMillis()) {
                scheduleAlarmNotification(nama, triggerMillis)
            }

            binding.etNamaTugas.text.clear()
            Toast.makeText(requireContext(), "Agenda dijadwalkan!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleAlarmNotification(title: String, triggerMillis: Long) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("TASK_TITLE", title)
            putExtra("TASK_ID", (triggerMillis % Int.MAX_VALUE).toInt())
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            (triggerMillis % Int.MAX_VALUE).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    private fun updateWaktuPreview() {
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", localeId)
        binding.tvPreviewWaktu.text = "Target: ${sdf.format(selectedCalendar.time)}"
    }

    private fun observeTasksData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.kegiatanAktif.collect { activeList ->
                        activeAdapter.submitList(activeList)
                    }
                }
                launch {
                    viewModel.kegiatanRiwayat.collect { historyList ->
                        historyAdapter.submitList(historyList)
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