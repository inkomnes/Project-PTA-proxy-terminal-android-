package com.inkomnes.proxyterminal.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import com.inkomnes.proxyterminal.databinding.ItemTransaksiBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransaksiAdapter(
    private val onDeleteClick: (TransaksiEntity) -> Unit
) : ListAdapter<TransaksiEntity, TransaksiAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemTransaksiBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransaksiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context

        holder.binding.tvItemKategori.text = item.kategori
        holder.binding.tvItemCatatan.text = item.catatan.ifBlank { "-" }

        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", localeId)
        holder.binding.tvItemTanggal.text = sdf.format(Date(item.tanggal))

        val formatter = NumberFormat.getCurrencyInstance(localeId)
        formatter.maximumFractionDigits = 0
        val formattedNominal = formatter.format(item.nominal)

        when (item.jenis) {
            "IN" -> {
                holder.binding.tvItemNominal.text = "+ $formattedNominal"
                holder.binding.tvItemNominal.setTextColor(ContextCompat.getColor(context, R.color.status_neon_mint))
                if (item.sumberDana == "CASH") {
                    holder.binding.tvItemWalletBadge.text = "CASH"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_cash_gold))
                } else {
                    holder.binding.tvItemWalletBadge.text = "E-WALLET"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_ewallet_cyan))
                }
            }
            "OUT" -> {
                holder.binding.tvItemNominal.text = "- $formattedNominal"
                holder.binding.tvItemNominal.setTextColor(ContextCompat.getColor(context, R.color.status_signal_red))
                if (item.sumberDana == "CASH") {
                    holder.binding.tvItemWalletBadge.text = "CASH"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_cash_gold))
                } else {
                    holder.binding.tvItemWalletBadge.text = "E-WALLET"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_ewallet_cyan))
                }
            }
            "TRANSFER" -> {
                holder.binding.tvItemNominal.text = "⇄ $formattedNominal"
                holder.binding.tvItemNominal.setTextColor(ContextCompat.getColor(context, R.color.badge_ewallet_cyan))
                if (item.sumberDana == "EWALLET_TO_CASH") {
                    holder.binding.tvItemWalletBadge.text = "E-WALLET → CASH"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_cash_gold))
                } else {
                    holder.binding.tvItemWalletBadge.text = "CASH → E-WALLET"
                    holder.binding.tvItemWalletBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_ewallet_cyan))
                }
            }
        }

        holder.binding.tvItemHapus.setOnClickListener {
            onDeleteClick(item)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TransaksiEntity>() {
        override fun areItemsTheSame(oldItem: TransaksiEntity, newItem: TransaksiEntity) =
            oldItem.idTransaksi == newItem.idTransaksi

        override fun areContentsTheSame(oldItem: TransaksiEntity, newItem: TransaksiEntity) =
            oldItem == newItem
    }
}