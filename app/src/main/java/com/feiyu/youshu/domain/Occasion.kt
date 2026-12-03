package com.feiyu.youshu.domain

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 人情事由（结婚 / 满月 / 乔迁…）。
 * 内置项不可删除，自定义项可增删改。
 */
@Entity(tableName = "occasions")
data class Occasion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "name")
    val name: String,
    /** 内置项：预置的常用事由 */
    @ColumnInfo(name = "built_in")
    val builtIn: Boolean = false,
    /** 排序：小的在前，新增的排在内置项之后 */
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 100,
) {
    companion object {
        /** 首次初始化写入的内置事由 */
        val PRESETS = listOf(
            "结婚", "满月", "乔迁", "寿宴", "升学", "白事", "压岁", "节日",
        )

        fun presets(): List<Occasion> = PRESETS.mapIndexed { index, name ->
            Occasion(name = name, builtIn = true, sortOrder = index)
        }
    }
}
