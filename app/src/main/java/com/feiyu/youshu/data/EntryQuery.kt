package com.feiyu.youshu.data

import com.feiyu.youshu.domain.Kind

/** 流水查询条件；null = 不限制该维度 */
data class EntryQuery(
    val kinds: List<Kind>? = null,
    val person: String? = null,
    val occasion: String? = null,
)
