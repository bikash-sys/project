package com.thela.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.thela.app.Food

val Ink = Color(0xFF17203A)
val Muted = Color(0xFF56607A)
val CartBlue = Color(0xFF1F4E9E)
val Marigold = Color(0xFFFFC02E)
val Leaf = Color(0xFF2A7347)
val Tamarind = Color(0xFF8A2B3B)
val MapGround = Color(0xFFDDE8E4)
val MapBlock = Color(0xFFCFDDD7)

/** Narrow, heavy letters, like a price painted on the side of a cart. */
val SignFont = FontFamily(Font(DeviceFontFamilyName("sans-serif-condensed"), FontWeight.Bold))

fun Food.color() = when (this) {
    Food.Golgappa -> Color(0xFFB36A00)
    Food.Momos -> CartBlue
    Food.VadaPav -> Tamarind
    Food.Dosa -> Leaf
    Food.Chaat -> Color(0xFF6B3FA0)
    Food.Rolls -> Color(0xFF0F6E78)
    Food.Other -> Muted
}

@Composable
fun ThelaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = CartBlue,
            onPrimary = Color.White,
            primaryContainer = Marigold,
            onPrimaryContainer = Ink,
            secondaryContainer = Marigold,
            onSecondaryContainer = Ink,
            background = Color.White,
            onBackground = Ink,
            surface = Color.White,
            onSurface = Ink,
            onSurfaceVariant = Muted,
            surfaceVariant = Color(0xFFEDF1F7),
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            outline = Color(0xFF7A849C),
            outlineVariant = Color(0xFFD5DBE6),
            error = Color(0xFFB3261E),
        ),
        typography = Typography(
            headlineMedium = TextStyle(fontFamily = SignFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp),
            titleLarge = TextStyle(fontFamily = SignFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
        ),
        content = content,
    )
}
