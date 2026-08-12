package com.berkmoon.love.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.berkmoon.love.R

val DisplayFont = FontFamily(
    Font(R.font.zcool_xiaowei, FontWeight.Normal)
)

val BrandFont = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold)
)

val RoseDeep = Color(0xFF6B2D3C)
val RoseSoft = Color(0xFFC47A8A)
val Ivory = Color(0xFFFFF8F4)
val Ink = Color(0xFF2A1A1E)
val Mist = Color(0x66FFFFFF)
val OverlayDark = Color(0x99000000)
val OverlaySoft = Color(0x66000000)

val DefaultBgBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF3D1F2B),
        Color(0xFF6B3A4A),
        Color(0xFFA56B78),
        Color(0xFFD9A8B0)
    )
)

val LoveTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 72.sp,
        lineHeight = 80.sp,
        color = Ivory
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        color = Ivory
    ),
    headlineLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        color = Ivory
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        color = Ivory
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        color = Ivory
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        color = Ivory
    ),
    bodyLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Ivory
    ),
    bodyMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = Ivory.copy(alpha = 0.9f)
    ),
    labelLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = Ivory
    )
)

@Composable
fun LoveTheme(content: @Composable () -> Unit) {
    androidx.compose.material3.MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = RoseDeep,
            onPrimary = Ivory,
            secondary = RoseSoft,
            onSecondary = Ink,
            background = Color(0xFFF7EDEE),
            onBackground = Ink,
            surface = Ivory,
            onSurface = Ink
        ),
        typography = LoveTypography,
        content = content
    )
}
