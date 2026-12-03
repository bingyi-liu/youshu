package com.feiyu.youshu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val OnDarkInk = Color(0xFF0E1318)

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = SurfaceSolid,
    primaryContainer = GreenTint,
    onPrimaryContainer = GreenText,
    secondary = GreenDeep,
    onSecondary = SurfaceSolid,
    background = Page,
    onBackground = Ink,
    surface = SurfaceSolid,
    onSurface = Ink,
    surfaceVariant = FieldBg,
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = Divider,
    error = Red,
    onError = SurfaceSolid,
    tertiary = RedDeep,
)

private val DarkColors = darkColorScheme(
    primary = GreenDark,
    onPrimary = OnDarkInk,
    primaryContainer = GreenTintDark,
    onPrimaryContainer = GreenTextDark,
    secondary = GreenDark,
    onSecondary = OnDarkInk,
    background = PageDark,
    onBackground = InkDark,
    surface = SurfaceSolidDark,
    onSurface = InkDark,
    surfaceVariant = FieldBgDark,
    onSurfaceVariant = MutedDark,
    outline = LineDark,
    outlineVariant = DividerDark,
    error = RedDark,
    onError = OnDarkInk,
    tertiary = RedDeepDark,
)

@Composable
fun YouShuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = YouShuTypography,
        shapes = YouShuShapes,
        content = content,
    )
}

/** 当前是否深色（组件内部需要取主题专用色时用） */
@Composable
fun isDark(): Boolean = MaterialTheme.colorScheme.background == PageDark
