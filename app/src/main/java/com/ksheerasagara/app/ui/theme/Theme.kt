package com.ksheerasagara.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/* ── Premium Palette ── */
private val ForestGreen      = Color(0xFF1A6B3C)
private val MeadowGreen      = Color(0xFF2E7D32)
private val EmeraldLight      = Color(0xFF4CAF50)
private val Cream             = Color(0xFFFFF9F0)
private val CreamCard         = Color(0xFFFFFFFF)
private val SoftGold          = Color(0xFFF5C842)
private val Ruby              = Color(0xFFB23A48)
private val TextDark          = Color(0xFF1A1D1A)
private val TextSecondary     = Color(0xFF5A6B5A)
private val SurfaceVariantLt  = Color(0xFFF0F5EC)
private val OnSurfVariant     = Color(0xFF3E5641)

/* ── Dark premium ── */
private val DarkBg            = Color(0xFF0D1410)
private val DarkSurface       = Color(0xFF162019)
private val DarkCard          = Color(0xFF1E2C22)
private val GreenAccent       = Color(0xFF81C784)
private val TextLight         = Color(0xFFE8F0E6)

private val LightColors = lightColorScheme(
    primary           = MeadowGreen,
    onPrimary         = Color.White,
    primaryContainer  = Color(0xFFD0EFCB),
    onPrimaryContainer= ForestGreen,
    secondary         = SoftGold,
    onSecondary       = Color(0xFF3E2723),
    secondaryContainer= Color(0xFFFFF2CC),
    tertiary          = Ruby,
    onTertiary        = Color.White,
    background        = Cream,
    onBackground      = TextDark,
    surface           = CreamCard,
    onSurface         = TextDark,
    surfaceVariant    = SurfaceVariantLt,
    onSurfaceVariant  = OnSurfVariant,
    outline           = Color(0xFFB8C9B5),
    outlineVariant    = Color(0xFFDAE5D7),
)

private val DarkColors = darkColorScheme(
    primary           = GreenAccent,
    onPrimary         = Color(0xFF003912),
    primaryContainer  = Color(0xFF1B5E20),
    onPrimaryContainer= Color(0xFFA5D6A7),
    secondary         = SoftGold,
    onSecondary       = Color(0xFF3E2723),
    tertiary          = Color(0xFFFF8A80),
    onTertiary        = Color(0xFF3B0000),
    background        = DarkBg,
    onBackground      = TextLight,
    surface           = DarkSurface,
    onSurface         = TextLight,
    surfaceVariant    = DarkCard,
    onSurfaceVariant  = Color(0xFFB4CBB2),
    outline           = Color(0xFF4A6248),
    outlineVariant    = Color(0xFF2D3E2D),
)

/* ── Typography refinement ── */
private val KsTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Black,
        fontSize = 32.sp,
        letterSpacing = (-0.5).sp,
        lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        letterSpacing = (-0.3).sp,
        lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

@Composable
fun KsTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = KsTypography,
        content = content
    )
}
