package com.feiyu.youshu.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 圆角档位（来自 huaypu 实测）：
 * 卡片 20 / 弹层 28 / 按钮 25 / 小件 12 / 底部导航顶部 30 / filter 20
 */
val YouShuShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

val CardShape = RoundedCornerShape(20.dp)
val SheetShape = RoundedCornerShape(28.dp)
val PillShape = RoundedCornerShape(25.dp)
val NavShape = RoundedCornerShape(30.dp)
val FilterShape = RoundedCornerShape(20.dp)
