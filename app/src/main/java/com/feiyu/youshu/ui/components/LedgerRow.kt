package com.feiyu.youshu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.EntryAmountStyle

/** 收支标签：入账绿、出账红，与图标同源配色 */
@Composable
fun FlowTag(text: String, outgoing: Boolean) {
    val bg = if (outgoing) FlowColors.OutTint else FlowColors.InTint
    val fg = if (outgoing) FlowColors.OutAccent else FlowColors.InAccent
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = fg,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/** 事由标签：中性灰，不与收支色抢注意力 */
@Composable
fun OccasionTag(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/**
 * 统一流水行（单行排列）：
 *
 * [图标] 人名 [进出账] [事由]           金额  ✏  🗑
 *
 * 日期不在行内，由日期分组头承载（含年份）。
 * actions=false 时用于首页最近流水（无编辑/删除）。
 */
@Composable
fun LedgerRow(
    title: String,
    kindLabel: String,
    outgoing: Boolean,
    occasion: String?,
    amountCents: Long,
    onClick: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onTitleClick: (() -> Unit)? = null,
    trailingBadge: (@Composable () -> Unit)? = null,
    /** 额外标签（如「逾期」红标），排在事由之后 */
    extraTag: (@Composable () -> Unit)? = null,
    /** 是否显示收支标签；标题本身已是收支类型时可关掉避免重复 */
    showKindTag: Boolean = true,
    showDivider: Boolean = true,
    actions: Boolean = true,
) {
    val iconSize = 30.dp
    val iconGap = 10.dp

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MoneyFlowIcon(outgoing = outgoing, size = iconSize)
            Spacer(Modifier.width(iconGap))

            // 左组：人名（固定宽度保证标签列对齐）+ 收支标签 + 事由标签
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // 固定宽度：2 字名与 3 字名混排时，后面的标签/事由才会纵向对齐
                    modifier = Modifier
                        .width(52.dp)
                        .then(
                            if (onTitleClick != null) {
                                Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(onClick = onTitleClick)
                            } else Modifier
                        ),
                )
                if (showKindTag) FlowTag(kindLabel, outgoing)
                occasion?.let { OccasionTag(it) }
                extraTag?.invoke()
                trailingBadge?.invoke()
            }

            Spacer(Modifier.width(6.dp))

            // 金额：固定宽度右对齐，多行金额也能对齐
            AmountText(
                cents = amountCents,
                style = EntryAmountStyle,
                outgoing = outgoing,
                modifier = Modifier.width(72.dp),
                alignEnd = true,
            )

            if (actions) {
                Spacer(Modifier.width(4.dp))
                Row(
                    modifier = Modifier.width(72.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "编辑",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "删除",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = iconSize + iconGap),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

/** 日期分组头：左侧「2026年12月3日 · 周四」，右侧当日小计 */
@Composable
fun DateGroupHeader(
    label: String,
    summary: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 2.dp, end = 2.dp, top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (summary != null) {
            Spacer(Modifier.weight(1f))
            Text(
                summary,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 告警标签（逾期等）：红底红字 */
@Composable
fun AlertTag(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onErrorContainer,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}
