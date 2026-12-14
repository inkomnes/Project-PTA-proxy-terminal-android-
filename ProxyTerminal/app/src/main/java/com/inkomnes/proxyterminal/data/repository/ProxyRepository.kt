package com.inkomnes.proxyterminal.data.repository

import androidx.room.withTransaction
import com.inkomnes.proxyterminal.data.local.AppDatabase
import com.inkomnes.proxyterminal.data.local.entity.HutangEntity
import com.inkomnes.proxyterminal.data.local.entity.KegiatanEntity
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import com.inkomnes.proxyterminal.data.local.entity.UserEntity
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import kotlinx.coroutines.flow.Flow

class ProxyRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val financeDao = db.financeDao()
    private val kegiatanDao = db.kegiatanDao()
    private val vaultDao = db.vaultDao()

    // ==========================================
    // 1. USER & AUTHENTICATION
    // ==========================================
    val userFlow: Flow<UserEntity?> = userDao.getUserFlow()

    suspend fun getUserOnce(): UserEntity? = userDao.getUserOnce()

    suspend fun setupOrUpdateUser(user: UserEntity) {
        userDao.insertOrUpdateUser(user)
    }

    // ==========================================
    // 2. KEUANGAN & AUTO-UPDATE SALDO (ATOMIC)
    // ==========================================
    val allTransaksi: Flow<List<TransaksiEntity>> = financeDao.getAllTransaksi()
    val allHutang: Flow<List<HutangEntity>> = financeDao.getAllHutang()

    /**
     * Menyimpan transaksi baru sekaligus memperbarui saldo CASH atau EWALLET secara otomatis.
     */
    /**
     * Menyimpan transaksi baru (IN, OUT, atau TRANSFER) sekaligus memperbarui saldo CASH / EWALLET secara atomic.
     */
    suspend fun tambahTransaksi(transaksi: TransaksiEntity) {
        db.withTransaction {
            financeDao.insertTransaksi(transaksi)
            when (transaksi.jenis) {
                "IN" -> {
                    if (transaksi.sumberDana == "CASH") {
                        userDao.updateSaldoCash(transaksi.nominal)
                    } else {
                        userDao.updateSaldoEwallet(transaksi.nominal)
                    }
                }
                "OUT" -> {
                    if (transaksi.sumberDana == "CASH") {
                        userDao.updateSaldoCash(-transaksi.nominal)
                    } else {
                        userDao.updateSaldoEwallet(-transaksi.nominal)
                    }
                }
                "TRANSFER" -> {
                    if (transaksi.sumberDana == "EWALLET_TO_CASH") {
                        // Tarik Tunai: E-Wallet berkurang, Cash bertambah
                        userDao.updateSaldoEwallet(-transaksi.nominal)
                        userDao.updateSaldoCash(transaksi.nominal)
                    } else {
                        // Setor Tunai / Top Up: Cash berkurang, E-Wallet bertambah
                        userDao.updateSaldoCash(-transaksi.nominal)
                        userDao.updateSaldoEwallet(transaksi.nominal)
                    }
                }
            }
        }
    }

    /**
     * Menghapus transaksi dan mengembalikan (revert) saldo yang sebelumnya terpotong/bertambah.
     */
    suspend fun hapusTransaksi(transaksi: TransaksiEntity) {
        db.withTransaction {
            financeDao.deleteTransaksi(transaksi)
            when (transaksi.jenis) {
                "IN" -> {
                    if (transaksi.sumberDana == "CASH") {
                        userDao.updateSaldoCash(-transaksi.nominal)
                    } else {
                        userDao.updateSaldoEwallet(-transaksi.nominal)
                    }
                }
                "OUT" -> {
                    if (transaksi.sumberDana == "CASH") {
                        userDao.updateSaldoCash(transaksi.nominal)
                    } else {
                        userDao.updateSaldoEwallet(transaksi.nominal)
                    }
                }
                "TRANSFER" -> {
                    if (transaksi.sumberDana == "EWALLET_TO_CASH") {
                        // Rollback Tarik Tunai: E-Wallet kembali, Cash berkurang
                        userDao.updateSaldoEwallet(transaksi.nominal)
                        userDao.updateSaldoCash(-transaksi.nominal)
                    } else {
                        // Rollback Setor Tunai: Cash kembali, E-Wallet berkurang
                        userDao.updateSaldoCash(transaksi.nominal)
                        userDao.updateSaldoEwallet(-transaksi.nominal)
                    }
                }
            }
        }
    }
    suspend fun updateDetailTransaksi(transaksi: TransaksiEntity) {
        financeDao.updateTransaksi(transaksi)
    }

    suspend fun getTransaksiByDateRange(startMillis: Long, endMillis: Long): List<TransaksiEntity> {
        return financeDao.getTransaksiByDateRange(startMillis, endMillis)
    }

    // --- HUTANG & PIUTANG ---
    suspend fun tambahHutang(hutang: HutangEntity): Long = financeDao.insertHutang(hutang)

    suspend fun tandaiHutangLunas(idHutang: Long, lunas: Boolean) {
        financeDao.updateStatusHutang(idHutang, lunas)
    }

    suspend fun hapusHutang(hutang: HutangEntity) {
        financeDao.deleteHutang(hutang)
    }

    // ==========================================
    // 3. ANTI-FORGET TASK & ACTIVITY MANAGER
    // ==========================================
    val kegiatanAktif: Flow<List<KegiatanEntity>> = kegiatanDao.getKegiatanAktif()
    val kegiatanRiwayat: Flow<List<KegiatanEntity>> = kegiatanDao.getKegiatanRiwayat()

    suspend fun tambahKegiatan(kegiatan: KegiatanEntity): Long = kegiatanDao.insertKegiatan(kegiatan)

    suspend fun selesaikanKegiatan(idKegiatan: Long) {
        kegiatanDao.tandaiSelesai(idKegiatan, System.currentTimeMillis())
    }

    suspend fun hapusKegiatan(kegiatan: KegiatanEntity) {
        kegiatanDao.deleteKegiatan(kegiatan)
    }

    // ==========================================
    // 4. ENCRYPTED CREDENTIAL VAULT & NOTES
    // ==========================================
    fun getVaultItems(tipe: String, query: String = ""): Flow<List<VaultItemEntity>> {
        return if (query.isBlank()) {
            vaultDao.getItemsByTipe(tipe)
        } else {
            vaultDao.searchItems(tipe, query)
        }
    }

    suspend fun simpanVaultItem(item: VaultItemEntity) {
        vaultDao.insertOrUpdateItem(item.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun hapusVaultItem(item: VaultItemEntity) {
        vaultDao.deleteItem(item)
    }
}