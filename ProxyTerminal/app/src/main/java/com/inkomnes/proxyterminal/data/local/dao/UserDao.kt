package com.inkomnes.proxyterminal.data.local.dao

import androidx.room.*
import com.inkomnes.proxyterminal.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE idUser = 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE idUser = 1")
    suspend fun getUserOnce(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("UPDATE users SET saldoCash = saldoCash + :delta WHERE idUser = 1")
    suspend fun updateSaldoCash(delta: Long)

    @Query("UPDATE users SET saldoEwallet = saldoEwallet + :delta WHERE idUser = 1")
    suspend fun updateSaldoEwallet(delta: Long)
}