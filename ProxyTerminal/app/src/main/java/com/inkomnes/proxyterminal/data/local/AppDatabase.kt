package com.inkomnes.proxyterminal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.inkomnes.proxyterminal.data.local.dao.FinanceDao
import com.inkomnes.proxyterminal.data.local.dao.KegiatanDao
import com.inkomnes.proxyterminal.data.local.dao.UserDao
import com.inkomnes.proxyterminal.data.local.dao.VaultDao
import com.inkomnes.proxyterminal.data.local.entity.HutangEntity
import com.inkomnes.proxyterminal.data.local.entity.KegiatanEntity
import com.inkomnes.proxyterminal.data.local.entity.TransaksiEntity
import com.inkomnes.proxyterminal.data.local.entity.UserEntity
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import com.inkomnes.proxyterminal.security.DatabasePassphraseManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        UserEntity::class,
        TransaksiEntity::class,
        HutangEntity::class,
        KegiatanEntity::class,
        VaultItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun financeDao(): FinanceDao
    abstract fun kegiatanDao(): KegiatanDao
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = buildEncryptedDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }

        private fun buildEncryptedDatabase(context: Context): AppDatabase {
            // Memuat native library SQLCipher sebelum membuka database
            System.loadLibrary("sqlcipher")

            // Mengambil kunci AES-256 32-byte dari Android Keystore
            val passphrase = DatabasePassphraseManager.getDatabasePassphrase(context)
            val factory = SupportOpenHelperFactory(passphrase)

            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "proxy_terminal_vault.db"
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration(false)
                .build()
        }
    }
}