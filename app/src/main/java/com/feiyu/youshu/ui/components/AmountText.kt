package com.feiyu.youshu.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.feiyu.youshu.domain.formatCents

/**
 * 金额文本：等宽数字（tabular-nums，保证多行金额右对齐时位数对齐），
 * 正 = 主青绿 / 负 = 出账红 / 零 = 正文色。
 */
@Composable
fun AmountText(
    cents: Long,
    style: TextStyle,
    modifier: Modifier = Modifier,
    showPlus: Boolean = false,
    colored: Boolean = true,
    alignEnd: Boolean = false,
    /**
     * 资金流向模式（列表行用）：非空时忽略正负号，只显示金额数字，
     * 颜色由流向决定（出账红 / 入账绿），与图标保持一致。
     */
    outgoing: Boolean? = null,
) {
    val color = when {
        outgoing != null -> if (outgoing) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.primary
        !colored -> Color.Unspecified
        cents > 0 -> MaterialTheme.colorScheme.primary
        cents < 0 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val text = when {
        outgoing != null -> formatCents(kotlin.math.abs(cents))
        showPlus && cents > 0 -> "+" + formatCents(cents)
        else -> formatCents(cents)
    }
    Text(
        text = text,
        style = style.copy(
            fontFeatureSettings = "tnum",
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Unspecified,
        ),
        color = color,
        modifier = modifier,
    )
}

/** 无千分位、无符号的纯数字（大数字展示用，如 12,800 的拆解） */
@Composable
fun PlainAmountText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    Text(
        text = text,
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        modifier = modifier,
    )
}
