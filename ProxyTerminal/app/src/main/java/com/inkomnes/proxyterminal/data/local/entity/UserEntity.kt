package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val idUser: Int = 1,
    val nama: String,
    val pinHash: String,
    val biometricEnabled: Boolean = true,
    val saldoCash: Long = 0L,
    val saldoEwallet: Long = 0L
)