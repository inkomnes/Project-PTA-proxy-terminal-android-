package com.inkomnes.proxyterminal.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.HutangEntity
import com.inkomnes.proxyterminal.databinding.ItemHutangBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HutangAdapter(
    private val onToggleLunasClick: (HutangEntity) -> Unit,
    private val onDeleteClick: (HutangEntity) -> Unit
) : ListAdapter<HutangEntity, HutangAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemHutangBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHutangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val sdf = SimpleDateFormat("dd MMM yyyy", localeId)

        holder.binding.tvHutangNama.text = item.namaOrang

        // Badge HUTANG (Kita pinjam) vs PIUTANG (Orang pinjam ke kita)
        if (item.tipe == "HUTANG") {
            holder.binding.tvHutangTipeBadge.text = "HUTANG"
            holder.binding.tvHutangTipeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.status_signal_red))
            holder.binding.tvHutangTipeBadge.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        } else {
            holder.binding.tvHutangTipeBadge.text = "PIUTANG"
            holder.binding.tvHutangTipeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.accent_cyber_lime))
            holder.binding.tvHutangTipeBadge.setTextColor(ContextCompat.getColor(context, R.color.bg_matte_asphalt))
        }

        val formatter = NumberFormat.getCurrencyInstance(localeId)
        formatter.maximumFractionDigits = 0
        holder.binding.tvHutangNominal.text = formatter.format(item.nominal)

        val statusText = if (item.statusLunas) "LUNAS" else "BELUM LUNAS"
        holder.binding.tvHutangTempo.text = "Tempo: ${sdf.format(Date(item.jatuhTempo))} • $statusText"

        if (item.statusLunas) {
            holder.binding.tvHutangTempo.setTextColor(ContextCompat.getColor(context, R.color.status_neon_mint))
            holder.binding.btnHutangLunas.text = "BATAL"
            holder.binding.btnHutangLunas.setBackgroundResource(R.drawable.bg_zzz_card)
            holder.binding.btnHutangLunas.setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
        } else {
            holder.binding.tvHutangTempo.setTextColor(ContextCompat.getColor(context, R.color.accent_electric_orange))
            holder.binding.btnHutangLunas.text = "LUNAS"
            holder.binding.btnHutangLunas.setBackgroundResource(R.drawable.bg_zzz_button_primary)
            holder.binding.btnHutangLunas.setTextColor(ContextCompat.getColor(context, R.color.bg_matte_asphalt))
        }

        holder.binding.btnHutangLunas.setOnClickListener { onToggleLunasClick(item) }
        holder.binding.tvHutangHapus.setOnClickListener { onDeleteClick(item) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<HutangEntity>() {
        override fun areItemsTheSame(oldItem: HutangEntity, newItem: HutangEntity) =
            oldItem.idHutang == newItem.idHutang

        override fun areContentsTheSame(oldItem: HutangEntity, newItem: HutangEntity) =
            oldItem == newItem
    }
}