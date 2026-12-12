package com.inkomnes.proxyterminal.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.inkomnes.proxyterminal.R
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import com.inkomnes.proxyterminal.databinding.ItemVaultBinding

class VaultAdapter(
    private val onCopyClick: (String) -> Unit,
    private val onDeleteClick: (VaultItemEntity) -> Unit
) : ListAdapter<VaultItemEntity, VaultAdapter.ViewHolder>(DiffCallback) {

    private val revealedIds = mutableSetOf<Long>()

    class ViewHolder(val binding: ItemVaultBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVaultBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        val context = holder.itemView.context
        val isRevealed = revealedIds.contains(item.idVault)

        holder.binding.tvVaultBadge.text = item.tipe
        holder.binding.tvVaultJudul.text = item.judulLayanan

        if (item.tipe == "NOTE") {
            holder.binding.tvVaultBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.badge_ewallet_cyan))
            holder.binding.tvVaultUsername.visibility = View.GONE
        } else {
            holder.binding.tvVaultBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.accent_electric_orange))
            holder.binding.tvVaultUsername.visibility = View.VISIBLE
            holder.binding.tvVaultUsername.text = "ID: ${item.usernameEmail.ifBlank { "-" }}"
        }

        if (isRevealed) {
            holder.binding.tvVaultSecret.text = item.passwordOrContent
            holder.binding.tvVaultToggleShow.text = "HIDE"
        } else {
            holder.binding.tvVaultSecret.text = "••••••••••••"
            holder.binding.tvVaultToggleShow.text = "SHOW"
        }

        holder.binding.tvVaultToggleShow.setOnClickListener {
            if (revealedIds.contains(item.idVault)) {
                revealedIds.remove(item.idVault)
            } else {
                revealedIds.add(item.idVault)
            }
            notifyItemChanged(position)
        }

        holder.binding.tvVaultCopy.setOnClickListener {
            onCopyClick(item.passwordOrContent)
        }

        holder.binding.tvVaultHapus.setOnClickListener {
            onDeleteClick(item)
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<VaultItemEntity>() {
        override fun areItemsTheSame(oldItem: VaultItemEntity, newItem: VaultItemEntity) =
            oldItem.idVault == newItem.idVault

        override fun areContentsTheSame(oldItem: VaultItemEntity, newItem: VaultItemEntity) =
            oldItem == newItem
    }
}