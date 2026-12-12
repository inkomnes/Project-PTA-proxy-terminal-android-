package com.inkomnes.proxyterminal.data.local.dao

import androidx.room.*
import com.inkomnes.proxyterminal.data.local.entity.HutangEntity
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    // --- TRANSAKSI ---
    @Query("SELECT * FROM transaksi ORDER BY tanggal DESC")
    fun getAllTransaksi(): Flow<List<TransaksiEntity>>

    @Query("SELECT * FROM transaksi WHERE tanggal BETWEEN :startMillis AND :endMillis ORDER BY tanggal DESC")
    suspend fun getTransaksiByDateRange(startMillis: Long, endMillis: Long): List<TransaksiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaksi(transaksi: TransaksiEntity): Long

    @Update
    suspend fun updateTransaksi(transaksi: TransaksiEntity)

    @Delete
    suspend fun deleteTransaksi(transaksi: TransaksiEntity)

    // --- HUTANG & PIUTANG ---
    @Query("SELECT * FROM hutang ORDER BY statusLunas ASC, jatuhTempo ASC")
    fun getAllHutang(): Flow<List<HutangEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHutang(hutang: HutangEntity): Long

    @Query("UPDATE hutang SET statusLunas = :lunas WHERE idHutang = :id")
    suspend fun updateStatusHutang(id: Long, lunas: Boolean)

    @Delete
    suspend fun deleteHutang(hutang: HutangEntity)
}