package com.feiyu.youshu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feiyu.youshu.ui.theme.IconGradBlue
import com.feiyu.youshu.ui.theme.IconGradBrown
import com.feiyu.youshu.ui.theme.IconGradGreen
import com.feiyu.youshu.ui.theme.IconGradOrange
import com.feiyu.youshu.ui.theme.IconGradPink
import com.feiyu.youshu.ui.theme.IconGradTeal

/**
 * 分类圆形渐变图标 —— 该设计体系里列表项的视觉重心。
 * 尺寸 49dp（列表）/ 57dp（头部）/ 36dp（紧凑行）。
 */
enum class IconTone {
    GREEN, BLUE, ORANGE, PINK, BROWN, TEAL;

    val palette: List<Color>
        get() = when (this) {
            GREEN -> IconGradGreen
            BLUE -> IconGradBlue
            ORANGE -> IconGradOrange
            PINK -> IconGradPink
            BROWN -> IconGradBrown
            TEAL -> IconGradTeal
        }
}

/** 按姓名稳定地分配一个色调（同一人永远同一色） */
fun toneForPerson(person: String): IconTone {
    val tones = IconTone.entries
    return tones[(person.hashCode().mod(tones.size))]
}

@Composable
fun CategoryIcon(
    tone: IconTone,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 49.dp,
    iconSize: Dp = 23.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(tone.palette)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** 纯文字圆标（如姓名首字），同色系 */
@Composable
fun LetterBadge(
    text: String,
    tone: IconTone,
    modifier: Modifier = Modifier,
    size: Dp = 49.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(tone.palette)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Text(
            text = text.take(1),
            color = Color.White,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

/** 全站统一方向图标：流入（收/借入/还我）= ↓，流出（送/借出/我还）= ↑ */
fun iconForKind(kind: com.feiyu.youshu.domain.Kind): ImageVector = when (kind) {
    com.feiyu.youshu.domain.Kind.GIFT_IN,
    com.feiyu.youshu.domain.Kind.LEND_IN,
    com.feiyu.youshu.domain.Kind.REPAY_RECEIVED -> Icons.Outlined.ArrowDownward
    else -> Icons.Outlined.ArrowUpward
}

/** 资金是否流出（借出/送礼/我还）；与 Kind.sign 的「债权」语义不同 */
fun isMoneyOut(kind: com.feiyu.youshu.domain.Kind): Boolean = when (kind) {
    com.feiyu.youshu.domain.Kind.GIFT_OUT,
    com.feiyu.youshu.domain.Kind.LEND_OUT,
    com.feiyu.youshu.domain.Kind.REPAY_PAID -> true
    else -> false
}
