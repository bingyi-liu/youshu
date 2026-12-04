package com.feiyu.youshu.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FilterOptionsTest {

    private val persons = listOf("张三", "张浩轩", "李四", "老丈人", "Wang Wu", "wangwu")

    @Test
    fun `空查询返回全部`() {
        assertEquals(persons, filterOptions(persons, ""))
        assertEquals(persons, filterOptions(persons, "   "))
    }

    @Test
    fun `中文部分匹配`() {
        assertEquals(listOf("张三", "张浩轩"), filterOptions(persons, "张"))
        assertEquals(listOf("张浩轩"), filterOptions(persons, "浩"))
        assertEquals(listOf("老丈人"), filterOptions(persons, "丈人"))
    }

    @Test
    fun `英文忽略大小写`() {
        assertEquals(listOf("Wang Wu", "wangwu"), filterOptions(persons, "wang"))
        assertEquals(listOf("Wang Wu", "wangwu"), filterOptions(persons, "WANG"))
    }

    @Test
    fun `首尾空格被忽略`() {
        assertEquals(listOf("张三", "张浩轩"), filterOptions(persons, "  张  "))
    }

    @Test
    fun `无匹配返回空列表`() {
        assertEquals(emptyList<String>(), filterOptions(persons, "不存在"))
    }

    @Test
    fun `空候选集不炸`() {
        assertEquals(emptyList<String>(), filterOptions(emptyList(), "张"))
        assertEquals(emptyList<String>(), filterOptions(emptyList(), ""))
    }

    @Test
    fun `单字命中`() {
        assertEquals(listOf("满月"), filterOptions(listOf("结婚", "满月", "乔迁"), "月"))
    }
}
