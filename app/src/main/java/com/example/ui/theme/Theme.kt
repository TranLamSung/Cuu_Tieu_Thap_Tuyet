package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val JadeCardCornerRadius = 8.dp
val JadeCardShape = RoundedCornerShape(JadeCardCornerRadius)

@Immutable
data class JadeExtendedColors(
    val isDark: Boolean,
    val abyss: Color,
    val headerSurface: Color,
    val cardElevated: Color,
    val cardBottom: Color,
    val softSky: Color,
    val skyWash: Color,
    val progressTrack: Color,
    val borderBright: Color,
    val borderSubtle: Color,
    val glowStart: Color,
    val glowEnd: Color,
    val accentText: Color,
    val onGlowText: Color,
    val inkMuted: Color,
    val hpStart: Color,
    val hpEnd: Color,
    val staminaStart: Color,
    val staminaEnd: Color,
    val coinGold: Color,
    val coinSilver: Color,
    val coinCopper: Color,
    val statusGold: Color,
    val statusSuccess: Color,
    val statusDanger: Color,
    val goldBtnStart: Color,
    val goldBtnEnd: Color,
    val goldBtnText: Color,
    val cinnabar: Color = CinnabarDeep,
    val cardShadow: Color = Color(0xFF222629),
    val pineNavSurface: Color = InkCerulean,
    val brassGold: Color = GoldLightAccent,
)

private val ThuyMacLightExtended = JadeExtendedColors(
    isDark = false,
    abyss = InkPaperBackdrop,
    headerSurface = InkHeaderSurface,
    cardElevated = InkCardElevated,
    cardBottom = InkCardSurface,
    softSky = InkSkyPale,
    skyWash = InkSkyWash,
    progressTrack = InkTrackLight,
    borderBright = InkBorderLight,
    borderSubtle = InkBorderLight.copy(alpha = 0.28f),
    glowStart = InkCerulean,
    glowEnd = InkCeruleanBright,
    accentText = InkCerulean,
    onGlowText = Color.White,
    inkMuted = SumiInkMuted,
    hpStart = HpLightStart,
    hpEnd = HpLightEnd,
    staminaStart = StaminaLightStart,
    staminaEnd = StaminaLightEnd,
    coinGold = Color(0xFFA97822),
    coinSilver = CoinSilverDeep,
    coinCopper = CoinCopperDeep,
    statusGold = Color(0xFFB5761E),
    statusSuccess = StaminaLightStart,
    statusDanger = StatusDanger,
    goldBtnStart = GoldButtonStart,
    goldBtnEnd = GoldButtonEnd,
    goldBtnText = Color(0xFF2E2311),
    cinnabar = CinnabarDeep,
    cardShadow = SumiInkPrimary,
    pineNavSurface = InkCerulean,
    brassGold = GoldLightAccent,
)

private val DaNgocDarkExtended = JadeExtendedColors(
    isDark = true,
    abyss = SkyJadeAbyss,
    headerSurface = SkyJadeSurface,
    cardElevated = SkyJadeCardElevated,
    cardBottom = SkyJadeSurface,
    softSky = SkyJadeSoftTint,
    skyWash = SkyJadeCardElevated,
    progressTrack = SkyJadeTrack,
    borderBright = SkyJadeBorder,
    borderSubtle = SkyJadeBorder.copy(alpha = 0.24f),
    glowStart = SkyJadeGlowStart,
    glowEnd = SkyJadeGlowEnd,
    accentText = SkyJadeGlowEnd,
    onGlowText = InkOnGlow,
    inkMuted = InkMuted,
    hpStart = HpCoralStart,
    hpEnd = HpCoralEnd,
    staminaStart = StaminaEmeraldStart,
    staminaEnd = StaminaEmeraldEnd,
    coinGold = CoinGoldBright,
    coinSilver = CoinSilverBright,
    coinCopper = CoinCopperBright,
    statusGold = Color(0xFFFBBF24),
    statusSuccess = Color(0xFF34D399),
    statusDanger = Color(0xFFF87171),
    goldBtnStart = Color(0xFFC87D32),
    goldBtnEnd = Color(0xFFE9B95B),
    goldBtnText = InkOnGlow,
    cinnabar = Color(0xFFD96452),
    cardShadow = Color.Black,
    pineNavSurface = SkyJadeSurface,
    brassGold = CoinGold,
)

val LocalJadeColors = staticCompositionLocalOf { ThuyMacLightExtended }

private val ThuyMacLightColorScheme = lightColorScheme(
    primary = InkCerulean,
    onPrimary = Color.White,
    primaryContainer = InkSkyPale,
    onPrimaryContainer = InkCerulean,
    secondary = InkCeruleanBright,
    onSecondary = Color.White,
    secondaryContainer = InkSkyWash,
    onSecondaryContainer = SumiInkPrimary,
    tertiary = GoldLightAccent,
    onTertiary = Color.White,
    background = InkPaperBackground,
    onBackground = SumiInkPrimary,
    surface = InkCardSurface,
    onSurface = SumiInkPrimary,
    surfaceVariant = InkSkyPale,
    onSurfaceVariant = SumiInkMuted,
    outline = InkCerulean,
    outlineVariant = InkCerulean.copy(alpha = 0.20f),
    error = StatusDanger,
    onError = Color.White
)

private val DaNgocDarkColorScheme = darkColorScheme(
    primary = SkyJadeGlowStart,
    onPrimary = InkOnGlow,
    primaryContainer = SkyJadeSoftTint,
    onPrimaryContainer = SkyJadeGlowEnd,
    secondary = SkyJadeGlowEnd,
    onSecondary = InkOnGlow,
    secondaryContainer = SkyJadeCardElevated,
    onSecondaryContainer = InkPrimary,
    tertiary = CoinGoldBright,
    onTertiary = InkOnGlow,
    background = SkyJadeBackground,
    onBackground = InkPrimary,
    surface = SkyJadeCard,
    onSurface = InkPrimary,
    surfaceVariant = SkyJadeCardElevated,
    onSurfaceVariant = InkSecondary,
    outline = SkyJadeBorder,
    outlineVariant = SkyJadeBorder.copy(alpha = 0.24f),
    error = Color(0xFFF87171),
    onError = InkOnGlow
)

private val SkyJadeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun CuuTieuTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) DaNgocDarkExtended else ThuyMacLightExtended
    val colorScheme = if (darkTheme) DaNgocDarkColorScheme else ThuyMacLightColorScheme
    CompositionLocalProvider(LocalJadeColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SkyJadeShapes,
            content = content
        )
    }
}

object JadeTheme {
    val colors: JadeExtendedColors
        @Composable
        get() = LocalJadeColors.current
}
