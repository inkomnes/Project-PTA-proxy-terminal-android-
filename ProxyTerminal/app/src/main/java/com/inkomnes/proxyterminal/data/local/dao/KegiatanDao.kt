package com.inkomnes.proxyterminal.data.local.dao

import androidx.room.*
import com.inkomnes.proxyterminal.data.local.entity.KegiatanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KegiatanDao {
    @Query("SELECT * FROM kegiatan WHERE status = 'AKTIF' ORDER BY waktuRencana ASC")
    fun getKegiatanAktif(): Flow<List<KegiatanEntity>>

    @Query("SELECT * FROM kegiatan WHERE status = 'KELAR' ORDER BY waktuSelesai DESC")
    fun getKegiatanRiwayat(): Flow<List<KegiatanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKegiatan(kegiatan: KegiatanEntity): Long

    @Query("UPDATE kegiatan SET status = 'KELAR', waktuSelesai = :waktuSelesai, alarmAktif = 0 WHERE idKegiatan = :id")
    suspend fun tandaiSelesai(id: Long, waktuSelesai: Long)

    @Delete
    suspend fun deleteKegiatan(kegiatan: KegiatanEntity)
}