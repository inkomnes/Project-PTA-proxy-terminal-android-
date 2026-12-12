package com.inkomnes.proxyterminal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kegiatan")
data class KegiatanEntity(
    @PrimaryKey(autoGenerate = true) val idKegiatan: Long = 0,
    val namaKegiatan: String,
    val waktuRencana: Long,
    val waktuSelesai: Long? = null,
    val status: String = "AKTIF",   // "AKTIF" atau "KELAR"
    val alarmAktif: Boolean = true
)