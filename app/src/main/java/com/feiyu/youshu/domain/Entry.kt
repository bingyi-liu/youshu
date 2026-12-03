package com.feiyu.youshu.domain

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 单表设计：人情与借贷共用一条流水，用 [kind] 区分域。
 * 金额一律以「分」存储（[amountCents]），杜绝浮点误差。
 */
@Entity(
    tableName = "entries",
    indices = [
        Index(value = ["kind", "person"]),
        Index(value = ["kind", "occasion"]),
        Index(value = ["occurred_at"]),
        Index(value = ["person"]),
    ],
)
data class Entry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val kind: Kind,
    val person: String,
    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,
    /** 事由（仅人情域有意义），预设清单 + 自定义 */
    val occasion: String? = null,
    /** 账目时间，列表按天分组、时间范围筛选的依据 */
    @ColumnInfo(name = "occurred_at")
    val occurredAt: LocalDateTime,
    /** 约定还款日（仅借贷域），逾期的判据 */
    @ColumnInfo(name = "due_date")
    val dueDate: LocalDate? = null,
    val note: String? = null,
    /** 凭证图片相对路径（仅借贷域），存 app 私有目录 */
    val images: List<String> = emptyList(),
    /** 录入时间，仅作兜底排序 */
    @ColumnInfo(name = "created_at")
    val createdAt: Instant = Instant.now(),
)
