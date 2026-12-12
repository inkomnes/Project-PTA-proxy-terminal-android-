package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaksi")
data class TransaksiEntity(
    @PrimaryKey(autoGenerate = true) val idTransaksi: Long = 0,
    val jenis: String,          // "IN" atau "OUT"
    val sumberDana: String,     // "CASH" atau "EWALLET"
    val nominal: Long,
    val kategori: String,
    val catatan: String,
    val tanggal: Long,
    val isAutoCaptured: Boolean = false
)