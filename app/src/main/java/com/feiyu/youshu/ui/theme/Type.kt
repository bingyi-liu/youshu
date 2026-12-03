package com.feiyu.youshu.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 字体：使用系统默认字体（与 OneAccount 一致），不打包自定义字体，APK 更小。
 * 跨设备字形由系统决定（多数为 MiSans / HarmonyOS Sans / Roboto）。
 */
val AppFontFamily: FontFamily = FontFamily.Default

/**
 * 统一字号阶梯（仅 6 档，全局禁用其他字号）：
 *
 *  Display  32sp  页面级大数字（净额、余额）
 *  Title    20sp  页面标题
 *  Number   22sp  卡片内数字
 *  Body     16sp  列表主标题、正文
 *  Caption  13sp  副标题、元信息、日期头
 *  Label    11sp  标签、极小字
 */
object TypeScale {
    val Display = 32.sp
    val Title = 20.sp
    val Number = 22.sp
    val Body = 16.sp
    val Caption = 13.sp
    val Label = 11.sp
}

val YouShuTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = TypeScale.Title,
        fontWeight = FontWeight.Bold,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = TypeScale.Body,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = TypeScale.Body,
        fontWeight = FontWeight.Medium,
    ),
    bodyLarge = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Body, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Caption, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Label, lineHeight = 16.sp),
    labelLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = TypeScale.Body,
        fontWeight = FontWeight.Medium,
    ),
    labelMedium = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Caption),
    labelSmall = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Label),
)

/** 页面大数字：净额 / 余额 */
val SummaryAmountStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Display,
    fontWeight = FontWeight.Bold,
    letterSpacing = (-0.6).sp,
)

/** 统计页总额（与页面大数字同档） */
val AnalysisTotalStyle = SummaryAmountStyle

/** 卡片内数字 */
val CardNumberStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Number,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = (-0.3).sp,
)

/** 列表金额 */
val EntryAmountStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Body,
    fontWeight = FontWeight.Medium,
)

/** 金额输入 */
val AmountInputStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Number,
    fontWeight = FontWeight.SemiBold,
)

/** 页面副标题 */
val SubtitleStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Caption,
    lineHeight = 19.sp,
)

/** 日期分组头 */
val DateLineStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontSize = TypeScale.Caption,
    fontWeight = FontWeight.Medium,
)

/** 兼容旧引用 */
val AssetTotalStyle = SummaryAmountStyle
val RecordNameStyle = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Body)
val RecordMetaStyle = TextStyle(fontFamily = AppFontFamily, fontSize = TypeScale.Caption)
val BrandTitleStyle = YouShuTypography.titleLarge
