package com.feiyu.youshu.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feiyu.youshu.domain.TrendBucket
import com.feiyu.youshu.ui.theme.GradEnd
import com.feiyu.youshu.ui.theme.GradStart

/**
 * 双向柱状图：绿柱向上（收/入），红柱向下（送/出）。
 * 每个时间桶一组，标签在底部；自适应显示最近 N 桶。
 */
@Composable
fun TrendBarChart(
    buckets: List<TrendBucket>,
    modifier: Modifier = Modifier,
    chartHeight: Int = 132,
    inLabel: String = "收",
    outLabel: String = "送",
) {
    if (buckets.isEmpty()) {
        Box(
            modifier
                .fillMaxWidth()
                .height(chartHeight.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("暂无数据", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var play by remember { mutableStateOf(0f) }
    val animated by animateFloatAsState(
        targetValue = play,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "bars",
    )
    LaunchedEffect(buckets) { play = 1f }

    val maxValue = buckets.maxOfOrNull { maxOf(it.inCents, it.outCents) }?.coerceAtLeast(1) ?: 1
    val inColor = Color(0xFF2AA889)
    val outColor = MaterialTheme.colorScheme.error
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val guideColor = MaterialTheme.colorScheme.outlineVariant

    // 图例
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LegendDot(inColor, inLabel)
            Spacer(Modifier.width(14.dp))
            LegendDot(outColor, outLabel)
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height((chartHeight + 22).dp)
        ) {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.argb(
                    (labelColor.alpha * 255).toInt().coerceIn(0, 255),
                    (labelColor.red * 255).toInt().coerceIn(0, 255),
                    (labelColor.green * 255).toInt().coerceIn(0, 255),
                    (labelColor.blue * 255).toInt().coerceIn(0, 255),
                )
                textSize = 24f
                isAntiAlias = true
                textAlign = android.graphics.Paint.Align.CENTER
            }

            val topPad = 6.dp.toPx()
            val bottomLabel = 20.dp.toPx()
            val usable = size.height - bottomLabel - topPad
            val half = usable / 2
            val baseline = topPad + half

            // 中线
            drawLine(
                color = guideColor,
                start = Offset(0f, baseline),
                end = Offset(size.width, baseline),
                strokeWidth = 1.dp.toPx(),
            )

            val n = buckets.size
            val slot = size.width / n
            val barW = (slot * 0.28f).coerceAtMost(14.dp.toPx())

            buckets.forEachIndexed { i, b ->
                val cx = slot * i + slot / 2

                val inH = (b.inCents.toFloat() / maxValue) * half * animated
                if (inH > 0f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(GradStart, GradEnd)),
                        topLeft = Offset(cx - barW / 2, baseline - inH),
                        size = Size(barW, inH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2),
                    )
                }
                val outH = (b.outCents.toFloat() / maxValue) * half * animated
                if (outH > 0f) {
                    drawRoundRect(
                        color = outColor,
                        topLeft = Offset(cx - barW / 2, baseline),
                        size = Size(barW, outH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2, barW / 2),
                    )
                }

                // 标签（桶多时省略部分）
                val step = if (n > 7) n / 6 else 1
                if (i % step == 0 || i == n - 1) {
                    drawContext.canvas.nativeCanvas.drawText(
                        b.label,
                        cx,
                        size.height - 4.dp.toPx(),
                        textPaint,
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
