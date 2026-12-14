package com.inkomnes.proxyterminal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkomnes.proxyterminal.data.local.AppDatabase
import com.inkomnes.proxyterminal.data.local.entity.HutangEntity
import com.inkomnes.proxyterminal.data.local.entity.KegiatanEntity
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import com.inkomnes.proxyterminal.data.local.entity.UserEntity
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import com.inkomnes.proxyterminal.data.repository.ProxyRepository
import com.inkomnes.proxyterminal.security.DatabasePassphraseManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProxyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProxyRepository

    init {
        val database = AppDatabase.getInstance(application)
        repository = ProxyRepository(database)
    }

    // ==========================================
    // 1. STATE AUTENTIKASI & VAULT GATEKEEPER
    // ==========================================
    val userProfile: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    suspend fun fetchUserOnce(): UserEntity? = repository.getUserOnce() // <-- TAMBAHKAN DI SINI

    private val _isAppUnlocked = MutableStateFlow(false)
    val isAppUnlocked: StateFlow<Boolean> = _isAppUnlocked.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    fun setAppUnlocked(unlocked: Boolean) {
        _isAppUnlocked.value = unlocked
        if (!unlocked) {
            _isVaultUnlocked.value = false // Kunci vault otomatis jika aplikasi terkunci
        }
    }

    fun setVaultUnlocked(unlocked: Boolean) {
        _isVaultUnlocked.value = unlocked
    }

    fun registerUser(nama: String, rawPin: String, biometricEnabled: Boolean, saldoCashAwal: Long, saldoEwalletAwal: Long) {
        viewModelScope.launch {
            val hashedPin = DatabasePassphraseManager.hashPin(getApplication(), rawPin)
            val newUser = UserEntity(
                idUser = 1,
                nama = nama.ifBlank { "Proxy" },
                pinHash = hashedPin,
                biometricEnabled = biometricEnabled,
                saldoCash = saldoCashAwal,
                saldoEwallet = saldoEwalletAwal
            )
            repository.setupOrUpdateUser(newUser)
            _isAppUnlocked.value = true
        }
    }

    fun verifyPin(rawPin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val currentUser = repository.getUserOnce()
            if (currentUser == null) {
                onResult(false)
                return@launch
            }
            val inputHash = DatabasePassphraseManager.hashPin(getApplication(), rawPin)
            onResult(inputHash == currentUser.pinHash)
        }
    }

    // ==========================================
    // 2. DATA KEUANGAN & HUTANG/PIUTANG
    // ==========================================
    val allTransaksi: StateFlow<List<TransaksiEntity>> = repository.allTransaksi
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHutang: StateFlow<List<HutangEntity>> = repository.allHutang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun catatTransaksi(
        jenis: String,
        sumberDana: String,
        nominal: Long,
        kategori: String,
        catatan: String,
        tanggal: Long = System.currentTimeMillis()
    ) {
        if (nominal <= 0L) return
        viewModelScope.launch {
            repository.tambahTransaksi(
                TransaksiEntity(
                    jenis = jenis,
                    sumberDana = sumberDana,
                    nominal = nominal,
                    kategori = kategori.ifBlank { "Umum" },
                    catatan = catatan,
                    tanggal = tanggal,
                    isAutoCaptured = false
                )
            )
        }
    }

    fun catatTransferSaldo(
        nominal: Long,
        tarikTunaiKeCash: Boolean,
        catatan: String,
        tanggal: Long = System.currentTimeMillis()
    ) {
        if (nominal <= 0L) return
        val arahTransfer = if (tarikTunaiKeCash) "EWALLET_TO_CASH" else "CASH_TO_EWALLET"
        val kategoriTransfer = if (tarikTunaiKeCash) "Tarik Tunai" else "Setor / Top Up"
        val catatanFinal = catatan.ifBlank {
            if (tarikTunaiKeCash) "E-Wallet → Cash" else "Cash → E-Wallet"
        }

        viewModelScope.launch {
            repository.tambahTransaksi(
                TransaksiEntity(
                    jenis = "TRANSFER",
                    sumberDana = arahTransfer,
                    nominal = nominal,
                    kategori = kategoriTransfer,
                    catatan = catatanFinal,
                    tanggal = tanggal,
                    isAutoCaptured = false
                )
            )
        }
    }

    fun editTransaksi(transaksi: TransaksiEntity) {
        viewModelScope.launch {
            repository.updateDetailTransaksi(transaksi)
        }
    }

    fun hapusTransaksi(transaksi: TransaksiEntity) {
        viewModelScope.launch {
            repository.hapusTransaksi(transaksi)
        }
    }

    fun tambahHutang(namaOrang: String, nominal: Long, tipe: String, jatuhTempo: Long) {
        if (nominal <= 0L || namaOrang.isBlank()) return
        viewModelScope.launch {
            repository.tambahHutang(
                HutangEntity(
                    namaOrang = namaOrang,
                    nominal = nominal,
                    tipe = tipe,
                    jatuhTempo = jatuhTempo,
                    statusLunas = false
                )
            )
        }
    }

    fun toggleStatusHutang(hutang: HutangEntity) {
        viewModelScope.launch {
            repository.tandaiHutangLunas(hutang.idHutang, !hutang.statusLunas)
        }
    }

    fun hapusHutang(hutang: HutangEntity) {
        viewModelScope.launch {
            repository.hapusHutang(hutang)
        }
    }

    // ==========================================
    // 3. ANTI-FORGET TASK & KEGIATAN
    // ==========================================
    val kegiatanAktif: StateFlow<List<KegiatanEntity>> = repository.kegiatanAktif
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val kegiatanRiwayat: StateFlow<List<KegiatanEntity>> = repository.kegiatanRiwayat
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun tambahKegiatan(namaKegiatan: String, waktuRencana: Long, alarmAktif: Boolean = true) {
        if (namaKegiatan.isBlank()) return
        viewModelScope.launch {
            repository.tambahKegiatan(
                KegiatanEntity(
                    namaKegiatan = namaKegiatan,
                    waktuRencana = waktuRencana,
                    status = "AKTIF",
                    alarmAktif = alarmAktif
                )
            )
        }
    }

    fun selesaikanKegiatan(idKegiatan: Long) {
        viewModelScope.launch {
            repository.selesaikanKegiatan(idKegiatan)
        }
    }

    fun hapusKegiatan(kegiatan: KegiatanEntity) {
        viewModelScope.launch {
            repository.hapusKegiatan(kegiatan)
        }
    }

    // ==========================================
    // 4. ENCRYPTED CREDENTIAL VAULT & NOTES
    // ==========================================
    private val _vaultFilterTipe = MutableStateFlow("CREDENTIAL") // "CREDENTIAL" atau "NOTE"
    val vaultFilterTipe: StateFlow<String> = _vaultFilterTipe.asStateFlow()

    private val _vaultSearchQuery = MutableStateFlow("")
    val vaultSearchQuery: StateFlow<String> = _vaultSearchQuery.asStateFlow()

    val vaultItems: StateFlow<List<VaultItemEntity>> = combine(
        _vaultFilterTipe,
        _vaultSearchQuery
    ) { tipe, query -> Pair(tipe, query) }
        .flatMapLatest { (tipe, query) ->
            repository.getVaultItems(tipe, query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setVaultTipe(tipe: String) {
        _vaultFilterTipe.value = tipe
    }

    fun setVaultQuery(query: String) {
        _vaultSearchQuery.value = query
    }

    fun simpanVaultItem(item: VaultItemEntity) {
        viewModelScope.launch {
            repository.simpanVaultItem(item)
        }
    }

    fun hapusVaultItem(item: VaultItemEntity) {
        viewModelScope.launch {
            repository.hapusVaultItem(item)
        }
    }
}