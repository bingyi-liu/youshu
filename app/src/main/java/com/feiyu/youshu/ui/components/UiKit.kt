package com.feiyu.youshu.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.ui.theme.FilterShape
import com.feiyu.youshu.ui.theme.SegEnd
import com.feiyu.youshu.ui.theme.SegStart

/**
 * 滤镜式分段选择器（来自 .filter：容器 #edf1f6 圆角 20，内 padding 3；
 * 未选中透明字 #7a849b，选中白底字 #249a7a）。
 * 另有 .segmented 变体：选中为青绿渐变实心。
 */
@Composable
fun <T> PillFilter(
    options: List<Pair<T, String>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .clip(FilterShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            val bg = when {
                !active -> Color.Transparent
                filled -> Brush.linearGradient(listOf(SegStart, SegEnd))
                else -> null
            }
            Row(
                modifier = Modifier
                    .then(
                        if (active && !filled) Modifier.background(Color.White, FilterShape)
                        else Modifier
                    )
                    .then(
                        if (bg is Brush) Modifier.background(bg, FilterShape) else Modifier
                    )
                    .clip(FilterShape)
                    .clickable { onSelect(value) }
                    .padding(
                        horizontal = if (compact) 10.dp else 13.dp,
                        vertical = if (compact) 5.dp else 6.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    fontSize = if (compact) 11.sp else 12.sp,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    color = when {
                        active && filled -> Color.White
                        active -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

/** 页头：31sp/800 大标题 + 15sp 副标题（该设计最辨识度的一处） */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    /** 首页 31sp（品牌级），次级页 26sp */
    primary: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.padding(start = 10.dp, end = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = if (primary) {
                    MaterialTheme.typography.titleLarge          // 22sp
                } else {
                    MaterialTheme.typography.titleLarge.copy(    // 次级页 22sp
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        letterSpacing = 0.2.sp,
                    )
                },
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        trailing?.invoke()
    }
}

/** 小标签（来自 .pending / .tag：#e1f3ee 底 #268c76 字，圆角 20） */
@Composable
fun SoftTag(
    text: String,
    modifier: Modifier = Modifier,
    bg: Color = MaterialTheme.colorScheme.primaryContainer,
    fg: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    fontSize: Int = 11,
) {
    Text(
        text = text,
        fontSize = fontSize.sp,
        color = fg,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** 细线分隔（#edf1f4） */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}
