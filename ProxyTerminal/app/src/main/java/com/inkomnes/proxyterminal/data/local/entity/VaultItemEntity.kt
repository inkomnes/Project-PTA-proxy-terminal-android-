package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey(autoGenerate = true)
    val idVault: Long = 0L,
    val tipe: String, // "CREDENTIAL" atau "NOTE"
    val judulLayanan: String,
    val usernameEmail: String = "",
    val passwordOrContent: String,
    val updatedAt: Long = System.currentTimeMillis()
)