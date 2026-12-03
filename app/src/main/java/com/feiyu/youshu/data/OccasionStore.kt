package com.feiyu.youshu.data

import com.feiyu.youshu.data.db.OccasionDao
import com.feiyu.youshu.domain.Occasion
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 事由存储：数据来源为 Room 表 occasions。
 * 首次访问时若表为空，写入内置预设。
 */
@Singleton
class OccasionStore @Inject constructor(
    private val dao: OccasionDao,
) {
    fun observe(): Flow<List<Occasion>> = dao.observeAll()

    /** 只取名称，供下拉选择使用 */
    fun observeNames(): Flow<List<String>> = dao.observeNames()

    /** 首次启动时补种内置事由 */
    suspend fun ensureSeeded() {
        if (dao.count() == 0) {
            dao.insertAll(Occasion.presets())
        }
    }

    suspend fun add(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        if (dao.exists(trimmed)) return false
        val order = dao.maxSortOrder() + 1
        dao.insert(Occasion(name = trimmed, builtIn = false, sortOrder = order))
        return true
    }

    /** 保存流水时调用：事由不在库里就自动加入（内置或自定义都算已存在） */
    suspend fun ensureExists(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || dao.exists(trimmed)) return
        dao.insert(Occasion(name = trimmed, builtIn = false, sortOrder = dao.maxSortOrder() + 1))
    }

    suspend fun rename(occasion: Occasion, newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty() || trimmed == occasion.name) return false
        if (dao.exists(trimmed)) return false
        dao.update(occasion.copy(name = trimmed))
        return true
    }

    /** 仅自定义项可删除 */
    suspend fun delete(occasion: Occasion) {
        if (occasion.builtIn) return
        dao.deleteCustom(occasion.id)
    }
}
