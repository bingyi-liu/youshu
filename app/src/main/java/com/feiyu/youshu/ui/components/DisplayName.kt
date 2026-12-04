package com.feiyu.youshu.ui.components

/** 常见复姓：这些要一次去掉两个字 */
private val COMPOUND_SURNAMES = listOf(
    "欧阳", "司马", "上官", "诸葛", "慕容", "令狐", "宇文", "司徒",
    "夏侯", "公孙", "皇甫", "尉迟", "长孙", "端木", "东方", "独孤",
)

/** 称谓前缀：这些不是姓，不能去掉（老丈人 / 小姨子 / 阿强） */
private val TITLE_PREFIXES = setOf("老", "小", "阿", "大", "幺", "二")

/**
 * 详情页展示名：去掉姓氏，只留名。
 *
 * 规则（宁可不删，也不删错）：
 * - 2 个字及以下 → 原样（去姓只剩一个字，比如「张三」变「三」，读着别扭）
 * - 以称谓前缀开头 → 原样（老丈人 / 小姨子）
 * - 常见复姓开头 → 去掉两个字（欧阳娜娜 → 娜娜）
 * - 其余 → 去掉一个字（张浩轩 → 浩轩）
 */
fun givenName(full: String): String {
    val name = full.trim()
    if (name.length <= 2) return name
    if (name.first().toString() in TITLE_PREFIXES) return name
    COMPOUND_SURNAMES.firstOrNull { name.startsWith(it) }
        ?.let { return name.drop(it.length) }
    return name.drop(1)
}
