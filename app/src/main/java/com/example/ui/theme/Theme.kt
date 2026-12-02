package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.panchang.AppLanguage
import com.example.panchang.ThemeMode

private val SanatanLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = OnSaffronPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = KumkumSecondary,
    onSecondary = OnKumkumSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = TulsiTertiary,
    onTertiary = OnTulsiTertiary,
    tertiaryContainer = TulsiContainer,
    onTertiaryContainer = OnTulsiContainer,
    background = CreamBackground,
    onBackground = DeepText,
    surface = ParchmentSurface,
    onSurface = DeepText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = WarmMutedText,
    outline = GoldOutline,
    error = RahuRed,
    errorContainer = RahuContainer,
    onErrorContainer = RahuRed
)

private val SanatanDarkColorScheme = darkColorScheme(
    primary = DarkSaffronPrimary,
    onPrimary = DarkOnSaffronPrimary,
    primaryContainer = DarkSaffronContainer,
    onPrimaryContainer = DarkOnSaffronContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnGoldSecondary,
    secondaryContainer = DarkKumkumContainer,
    onSecondaryContainer = DarkOnKumkumContainer,
    tertiary = DarkTulsiTertiary,
    onTertiary = DarkOnTulsiTertiary,
    tertiaryContainer = DarkTulsiContainer,
    onTertiaryContainer = DarkOnTulsiContainer,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkGoldOutline,
    error = DarkRahuRed,
    errorContainer = DarkRahuContainer,
    onErrorContainer = DarkRahuRed
)

val SanatanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SanatanCalendarTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) SanatanDarkColorScheme else SanatanLightColorScheme,
        typography = buildSanatanTypography(language),
        shapes = SanatanShapes,
        content = content
    )
}
