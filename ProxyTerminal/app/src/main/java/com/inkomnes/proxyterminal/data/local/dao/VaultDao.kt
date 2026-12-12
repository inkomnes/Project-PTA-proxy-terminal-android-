package com.inkomnes.proxyterminal.data.local.dao

import androidx.room.*
import com.inkomnes.proxyterminal.data.local.entity.VaultItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_items WHERE tipe = :tipe ORDER BY updatedAt DESC")
    fun getItemsByTipe(tipe: String): Flow<List<VaultItemEntity>>

    @Query("SELECT * FROM vault_items WHERE tipe = :tipe AND (judulLayanan LIKE '%' || :query || '%' OR usernameEmail LIKE '%' || :query || '%') ORDER BY updatedAt DESC")
    fun searchItems(tipe: String, query: String): Flow<List<VaultItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateItem(item: VaultItemEntity): Long

    @Delete
    suspend fun deleteItem(item: VaultItemEntity)
}