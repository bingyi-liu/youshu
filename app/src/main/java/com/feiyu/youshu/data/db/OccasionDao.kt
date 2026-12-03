package com.feiyu.youshu.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.feiyu.youshu.domain.Occasion
import kotlinx.coroutines.flow.Flow

@Dao
interface OccasionDao {

    @Query("SELECT * FROM occasions ORDER BY built_in DESC, sort_order ASC, id ASC")
    fun observeAll(): Flow<List<Occasion>>

    @Query("SELECT name FROM occasions ORDER BY built_in DESC, sort_order ASC, id ASC")
    fun observeNames(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM occasions")
    suspend fun count(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM occasions WHERE name = :name)")
    suspend fun exists(name: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(occasion: Occasion): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<Occasion>)

    @Update
    suspend fun update(occasion: Occasion)

    @Query("DELETE FROM occasions WHERE id = :id AND built_in = 0")
    suspend fun deleteCustom(id: Long)

    @Query("SELECT COALESCE(MAX(sort_order), 0) FROM occasions")
    suspend fun maxSortOrder(): Int
}
