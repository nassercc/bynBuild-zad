package com.zad.dhakireen.data.user

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CounterDao {
    @Query("SELECT * FROM counter_state WHERE itemId = :itemId")
    fun observe(itemId: String): Flow<CounterState?>

    @Query("SELECT * FROM counter_state WHERE itemId = :itemId")
    suspend fun get(itemId: String): CounterState?

    @Query("SELECT * FROM counter_state")
    fun observeAll(): Flow<List<CounterState>>

    @Upsert
    suspend fun upsert(state: CounterState)

    @Query("DELETE FROM counter_state WHERE itemId = :itemId")
    suspend fun reset(itemId: String)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<Favorite>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    fun observeIsFavorite(itemId: String): Flow<Boolean>

    @Upsert
    suspend fun add(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun remove(itemId: String)
}

@Dao
interface LastReadDao {
    @Query("SELECT * FROM last_read WHERE id = 0")
    fun observe(): Flow<LastRead?>

    @Upsert
    suspend fun upsert(value: LastRead)
}

@Dao
interface TasbeehDao {
    @Query("SELECT * FROM tasbeeh_sessions ORDER BY updatedAt DESC LIMIT 1")
    suspend fun latest(): TasbeehSession?

    @Upsert
    suspend fun upsert(session: TasbeehSession): Long
}
