package com.inkomnes.proxyterminal.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.KegiatanEntity
import com.inkomnes.proxyterminal.databinding.ItemKegiatanBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class KegiatanAdapter(
    private val isHistoryMode: Boolean,
    private val onDoneClick: (KegiatanEntity) -> Unit,
    private val onDeleteClick: (KegiatanEntity) -> Unit
) : ListAdapter<KegiatanEntity, KegiatanAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemKegiatanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKegiatanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", localeId)

        holder.binding.tvTaskNama.text = item.namaKegiatan

        if (isHistoryMode) {
            holder.binding.btnTaskSelesai.visibility = View.GONE
            val selesaiMillis = item.waktuSelesai ?: item.waktuRencana
            holder.binding.tvTaskWaktu.text = "Selesai: ${sdf.format(Date(selesaiMillis))}"
            holder.binding.tvTaskWaktu.setTextColor(ContextCompat.getColor(context, R.color.status_neon_mint))
        } else {
            holder.binding.btnTaskSelesai.visibility = View.VISIBLE
            holder.binding.tvTaskWaktu.text = "Target: ${sdf.format(Date(item.waktuRencana))}"
            holder.binding.tvTaskWaktu.setTextColor(ContextCompat.getColor(context, R.color.accent_electric_orange))
        }

        holder.binding.btnTaskSelesai.setOnClickListener { onDoneClick(item) }
        holder.binding.tvTaskHapus.setOnClickListener { onDeleteClick(item) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<KegiatanEntity>() {
        override fun areItemsTheSame(oldItem: KegiatanEntity, newItem: KegiatanEntity) =
            oldItem.idKegiatan == newItem.idKegiatan

        override fun areContentsTheSame(oldItem: KegiatanEntity, newItem: KegiatanEntity) =
            oldItem == newItem
    }
}