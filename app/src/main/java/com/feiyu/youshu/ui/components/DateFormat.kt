package com.feiyu.youshu.ui.components

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val WEEKDAYS = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

/** "2026年11月30日 · 周日" */
fun LocalDate.dayHeader(): String =
    "${year}年${monthValue}月${dayOfMonth}日 · ${WEEKDAYS[dayOfWeek.value - 1]}"

private val ROW_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val ROW_CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
private val LEGACY_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

/** 行内日期："2026-12-02" */
fun LocalDateTime.rowDate(): String = format(ROW_DATE)

/** 行内时间："12:12:00" */
fun LocalDateTime.rowClock(): String = format(ROW_CLOCK)

/** 旧格式（统计页等处仍在用）："11-30 14:30" */
fun LocalDateTime.rowTime(): String = format(LEGACY_TIME)
