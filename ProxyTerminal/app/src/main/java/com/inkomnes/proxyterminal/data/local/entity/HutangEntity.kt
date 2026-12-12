package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hutang")
data class HutangEntity(
    @PrimaryKey(autoGenerate = true) val idHutang: Long = 0,
    val namaOrang: String,
    val nominal: Long,
    val tipe: String,           // "HUTANG" atau "PIUTANG"
    val jatuhTempo: Long,
    val statusLunas: Boolean = false
)