package com.feiyu.youshu.ui.theme

import androidx.compose.ui.graphics.Color

// ============ 提取自 huayoupu 真实 CSS 变量 ============
// :root{--green:#279e80;--ink:#101421;--muted:#818ba0;--page:#f4f6fa;--surface:#ffffffbd;--line:#e0e6f061}

/** 页面底色：冷灰白，不是纯白 */
val Page = Color(0xFFF4F6FA)

/** 卡片：半透明白，让底色微微透出 —— 这是通透感的来源 */
val Surface = Color(0xBDFFFFFF)

/** 卡片实心变体（叠在彩色底上时用） */
val SurfaceSolid = Color(0xFFFFFFFF)

val Ink = Color(0xFF101421)
val Muted = Color(0xFF818BA0)
val Line = Color(0x1FE0E6F0)

val Green = Color(0xFF279E80)
val GreenDeep = Color(0xFF249A7A)
val GreenText = Color(0xFF268C76)

/** 主按钮渐变 */
val GradStart = Color(0xFF41B99A)
val GradEnd = Color(0xFF2AA889)

/** 分段器选中渐变 */
val SegStart = Color(0xFF49B9A1)
val SegEnd = Color(0xFF28A387)

/** 浅绿底（pending 标签、扫描区、review 块） */
val GreenTint = Color(0xFFE1F3EE)
val GreenTintSoft = Color(0xFFEDF8F4)

/** 次级按钮底 / filter 容器底 */
val FieldBg = Color(0xFFEDF1F6)

val Red = Color(0xFFC74754)
val RedLight = Color(0xFFD5727D)
val RedDeep = Color(0xFFAD354D)

val WarnBg = Color(0xFFFFF4DF)
val WarnText = Color(0xFF805D27)

val Dot = Color(0xFFEDF1F4)
val Divider = Color(0xFFEDF1F4)

// ============ 深色映射（同构，主色略提亮保对比）============
val PageDark = Color(0xFF0E1318)
val SurfaceDark = Color(0xB31A2129)
val SurfaceSolidDark = Color(0xFF1A2129)
val InkDark = Color(0xFFE9EEF3)
val MutedDark = Color(0xFF8A95A3)
val LineDark = Color(0x1FFFFFFF)
val GreenDark = Color(0xFF3FBCA0)
val GreenTextDark = Color(0xFF54C7AB)
val GreenTintDark = Color(0xFF17332C)
val GreenTintSoftDark = Color(0xFF12271F)
val FieldBgDark = Color(0xFF232C35)
val DividerDark = Color(0xFF262F39)
val RedDark = Color(0xFFE0747F)
val RedDeepDark = Color(0xFFE5A3A9)
val WarnBgDark = Color(0xFF3A2E14)
val WarnTextDark = Color(0xFFE8C06A)

/** 分类圆形图标渐变（来自 .category-icon 的 5 套色板） */
val IconGradGreen = listOf(Color(0xFF59BDA4), Color(0xFF238F76))
val IconGradBlue = listOf(Color(0xFF70B2FF), Color(0xFF3269FF))
val IconGradOrange = listOf(Color(0xFFFFB260), Color(0xFFF88A28))
val IconGradPink = listOf(Color(0xFF9C8AFF), Color(0xFF6355ED))
val IconGradBrown = listOf(Color(0xFFD5AE86), Color(0xFF9B754F))
val IconGradTeal = listOf(Color(0xFF4ECDC4), Color(0xFF2A9D8F))

/** 环形图调色板 */
val ChartPalette = listOf(
    Color(0xFF279E80),
    Color(0xFF5B8DEF),
    Color(0xFFF2A65A),
    Color(0xFF8E7CC3),
    Color(0xFF4ECDC4),
    Color(0xFFE07A5F),
    Color(0xFF87A878),
    Color(0xFFC79ACB),
)
