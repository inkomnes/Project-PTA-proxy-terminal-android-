package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey(autoGenerate = true) val idItem: Long = 0,
    val tipe: String,           // "CREDENTIAL" atau "NOTE"
    val judulLayanan: String,
    val usernameEmail: String = "",
    val passwordValue: String = "",
    val isiCatatan: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)