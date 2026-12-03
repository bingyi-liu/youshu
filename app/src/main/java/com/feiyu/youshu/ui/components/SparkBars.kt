package com.feiyu.youshu.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart

/**
 * 迷你柱状图（来自 .spark-bars：height 58px, gap 7px, 柱宽 5px）。
 * 用最近 7 天的收支强度做装饰性趋势；无数据时画等高灰柱。
 */
@Composable
fun SparkBars(
    values: List<Float>,
    modifier: Modifier = Modifier,
    height: Int = 58,
) {
    var play by remember { mutableStateOf(0f) }
    val animated by animateFloatAsState(
        targetValue = play,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "spark",
    )
    LaunchedEffect(values) { play = 1f }

    val max = values.maxOrNull()?.takeIf { it > 0f } ?: 1f
    val shown = if (values.isEmpty()) List(7) { 0f } else values.takeLast(7)

    Row(
        modifier = modifier.height(height.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        shown.forEach { v ->
            val ratio = if (v <= 0f) 0.12f else (v / max).coerceIn(0.12f, 1f)
            Box(
                Modifier
                    .width(5.dp)
                    .fillMaxHeight(ratio * animated)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.verticalGradient(listOf(GradStart, GradEnd))
                    )
            )
        }
    }
}
