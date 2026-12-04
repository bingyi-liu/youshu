package com.feiyu.youshu.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayNameTest {

    @Test
    fun `三字名去掉姓`() {
        assertEquals("浩轩", givenName("张浩轩"))
        assertEquals("旭东", givenName("黄旭东"))
        assertEquals("志宇", givenName("孙志宇"))
        assertEquals("东续", givenName("敖东续"))
    }

    @Test
    fun `两字名保留原样`() {
        // 去姓只剩一个字，读着别扭
        assertEquals("张三", givenName("张三"))
        assertEquals("李四", givenName("李四"))
        assertEquals("包娇", givenName("包娇"))
    }

    @Test
    fun `称谓前缀不当姓删掉`() {
        assertEquals("老丈人", givenName("老丈人"))
        assertEquals("小姨子", givenName("小姨子"))
        assertEquals("阿强", givenName("阿强"))
    }

    @Test
    fun `复姓去掉两个字`() {
        assertEquals("娜娜", givenName("欧阳娜娜"))
        assertEquals("光", givenName("司马光"))
        assertEquals("亮", givenName("诸葛亮"))
    }

    @Test
    fun `单字和空串不炸`() {
        assertEquals("张", givenName("张"))
        assertEquals("", givenName(""))
    }

    @Test
    fun `首尾空格被裁掉`() {
        assertEquals("浩轩", givenName(" 张浩轩 "))
        assertEquals("张", givenName(" 张 "))
    }
}
