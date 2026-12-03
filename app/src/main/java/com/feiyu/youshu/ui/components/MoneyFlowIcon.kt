package com.feiyu.youshu.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot

/** 资金流向配色：入账绿、出账橘红 */
object FlowColors {
    val InAccent = Color(0xFF279E80)
    val InTint = Color(0xFFE1F3EE)
    val OutAccent = Color(0xFFE2624B)
    val OutTint = Color(0xFFFCEBE7)
}

/**
 * 资金流向图标：浅色圆底 + 圆角描边箭头 + ¥。
 * 箭头宽扁（宽高比接近 1:1）、处处圆角，贴合参考设计。
 */
@Composable
fun MoneyFlowIcon(
    outgoing: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val accent = if (outgoing) FlowColors.OutAccent else FlowColors.InAccent
    val tint = if (outgoing) FlowColors.OutTint else FlowColors.InTint
    val canvasSize = size * 0.70f

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(tint),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(canvasSize)) {
            val w = this.size.width
            val cx = w / 2f

            // 更宽更圆：头宽 0.80w、整高 0.74w（宽高比 1.1:1），顶点圆角加大
            val shaft = w * 0.190f     // 半杆宽
            val head = w * 0.400f      // 半头宽
            val top = w * 0.12f
            val neck = w * 0.50f
            val tip = w * 0.86f
            val radius = w * 0.115f    // 每个顶点的圆角（更大更柔和）

            val pts = if (outgoing) {
                // 向上箭头（尖在上）
                listOf(
                    Offset(cx - shaft, tip),
                    Offset(cx + shaft, tip),
                    Offset(cx + shaft, w - neck),
                    Offset(cx + head, w - neck),
                    Offset(cx, top),
                    Offset(cx - head, w - neck),
                    Offset(cx - shaft, w - neck),
                )
            } else {
                // 向下箭头（尖在下）
                listOf(
                    Offset(cx - shaft, top),
                    Offset(cx + shaft, top),
                    Offset(cx + shaft, neck),
                    Offset(cx + head, neck),
                    Offset(cx, tip),
                    Offset(cx - head, neck),
                    Offset(cx - shaft, neck),
                )
            }

            val path = roundedPolygon(pts, radius)
            drawPath(
                path = path,
                color = accent,
                style = Stroke(
                    width = w * 0.085f,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round,
                ),
            )
        }
        // ¥ 落在箭杆区中心：出账尖在上→¥ 偏下；入账尖在下→¥ 偏上
        Text(
            "¥",
            color = accent,
            fontSize = (size.value * 0.19f).sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(y = if (outgoing) canvasSize * 0.19f else canvasSize * -0.19f),
        )
    }
}

/**
 * 给折线多边形加圆角：每个顶点两侧各退让 radius，再用二次贝塞尔连接。
 */
private fun roundedPolygon(points: List<Offset>, radius: Float): Path {
    val path = Path()
    val n = points.size
    if (n < 3) return path

    fun unit(from: Offset, to: Offset): Offset {
        val dx = to.x - from.x
        val dy = to.y - from.y
        val len = hypot(dx, dy).takeIf { it > 0.0001f } ?: return Offset.Zero
        return Offset(dx / len, dy / len)
    }

    for (i in 0 until n) {
        val prev = points[(i - 1 + n) % n]
        val cur = points[i]
        val next = points[(i + 1) % n]

        // 进边方向（prev→cur），出边方向（cur→next）
        val inDir = unit(prev, cur)
        val outDir = unit(cur, next)

        // 顶点两侧的圆角起点/终点（按相邻边长度限制，避免溢出）
        val inLen = hypot(cur.x - prev.x, cur.y - prev.y) / 2f
        val outLen = hypot(next.x - cur.x, next.y - cur.y) / 2f
        val r = radius.coerceAtMost(minOf(inLen, outLen))

        val start = Offset(cur.x - inDir.x * r, cur.y - inDir.y * r)
        val end = Offset(cur.x + outDir.x * r, cur.y + outDir.y * r)

        if (i == 0) path.moveTo(start.x, start.y) else path.lineTo(start.x, start.y)
        path.quadraticTo(cur.x, cur.y, end.x, end.y)
    }
    path.close()
    return path
}
