package com.feiyu.youshu.data

import com.feiyu.youshu.data.db.EntryDao
import com.feiyu.youshu.domain.Entry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 存储模块：全部数据的唯一入口。
 * 小接口扛住所有查询变体；统计口径不在这里，在领域层纯函数里。
 */
@Singleton
class EntryStore @Inject constructor(
    private val dao: EntryDao,
) {
    fun observe(query: EntryQuery = EntryQuery()): Flow<List<Entry>> = when {
        query.kinds != null && query.person != null ->
            dao.observeKindsByPerson(query.kinds, query.person)
        query.kinds != null && query.occasion != null ->
            dao.observeKindsByOccasion(query.kinds, query.occasion)
        query.kinds != null ->
            dao.observeKinds(query.kinds)
        query.person != null ->
            dao.observeByPerson(query.person)
        else ->
            dao.observeAll()
    }

    /** 全部出现过的姓名（输入自动补全候选），按名不区分大小写排序 */
    fun observePersons(): Flow<List<String>> = dao.observePersons()

    /** 一次性全量（备份用） */
    suspend fun getAllOnce(): List<Entry> = dao.getAllOnce()

    /** 批量写入，冲突按主键覆盖（恢复备份用，保留原 id） */
    suspend fun insertAll(entries: List<Entry>) = dao.insertAll(entries)

    /** id=0 视为新增，否则更新。返回记录 id。 */
    suspend fun save(entry: Entry): Long =
        if (entry.id == 0L) {
            dao.insert(entry)
        } else {
            dao.update(entry)
            entry.id
        }

    suspend fun delete(id: Long) = dao.deleteById(id)
}
