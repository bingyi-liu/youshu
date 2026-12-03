package com.feiyu.youshu.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.feiyu.youshu.domain.Entry
import com.feiyu.youshu.domain.Kind
import kotlinx.coroutines.flow.Flow

/**
 * 只负责「筛选」——统计在领域层对内存列表做纯函数计算。
 * 索引：(kind,person)、(kind,occasion)、occurredAt，筛选走索引。
 */
@Dao
interface EntryDao {

    @Query("SELECT * FROM entries ORDER BY occurred_at DESC, id DESC")
    fun observeAll(): Flow<List<Entry>>

    @Query("SELECT * FROM entries WHERE kind IN (:kinds) ORDER BY occurred_at DESC, id DESC")
    fun observeKinds(kinds: List<Kind>): Flow<List<Entry>>

    @Query("SELECT * FROM entries WHERE kind IN (:kinds) AND person = :person ORDER BY occurred_at DESC, id DESC")
    fun observeKindsByPerson(kinds: List<Kind>, person: String): Flow<List<Entry>>

    @Query("SELECT * FROM entries WHERE kind IN (:kinds) AND occasion = :occasion ORDER BY occurred_at DESC, id DESC")
    fun observeKindsByOccasion(kinds: List<Kind>, occasion: String): Flow<List<Entry>>

    @Query("SELECT * FROM entries WHERE person = :person ORDER BY occurred_at DESC, id DESC")
    fun observeByPerson(person: String): Flow<List<Entry>>

    @Query("SELECT DISTINCT person FROM entries ORDER BY person COLLATE NOCASE")
    fun observePersons(): Flow<List<String>>

    @Query("SELECT * FROM entries")
    suspend fun getAllOnce(): List<Entry>

    @Insert
    suspend fun insert(entry: Entry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<Entry>)

    @Update
    suspend fun update(entry: Entry)

    @Delete
    suspend fun delete(entry: Entry)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}
