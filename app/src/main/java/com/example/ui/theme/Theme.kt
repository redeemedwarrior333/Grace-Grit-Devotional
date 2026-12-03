package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepTerracottaRose,
    onPrimary = Color.White,
    primaryContainer = SoftBlushContainer,
    onPrimaryContainer = OnBlushContainer,
    secondary = OliveSage,
    onSecondary = Color.White,
    secondaryContainer = SageTintContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = BurnishedGold,
    onTertiary = Color.White,
    tertiaryContainer = GoldTintContainer,
    onTertiaryContainer = OnGoldContainer,
    background = LinenBackground,
    onBackground = EspressoInk,
    surface = IvorySurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmSandContainer,
    onSurfaceVariant = WarmTaupe,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IvorySurface,
    surfaceContainer = WarmSandContainer,
    surfaceContainerHigh = Color(0xFFEAE0D5),
    outline = WarmOutline,
    outlineVariant = SubtleOutlineVariant,
    error = SanctuaryError,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftRoseDark,
    onPrimary = OnRoseDark,
    primaryContainer = RoseContainerDark,
    onPrimaryContainer = Color(0xFFFFDADE),
    secondary = SageDark,
    onSecondary = OnSageDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = Color(0xFFD5E8CF),
    tertiary = GoldDark,
    onTertiary = OnGoldDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = Color(0xFFFAE2B0),
    background = EspressoBackground,
    onBackground = WarmParchmentInk,
    surface = DarkRoastSurface,
    onSurface = WarmParchmentInk,
    surfaceVariant = DarkSandContainer,
    onSurfaceVariant = MutedTaupeDark,
    surfaceContainerLowest = Color(0xFF14100E),
    surfaceContainerLow = DarkRoastSurface,
    surfaceContainer = DarkSandContainer,
    surfaceContainerHigh = Color(0xFF3E3530),
    outline = DarkOutline,
    outlineVariant = Color(0xFF3B322D),
    error = Color(0xFFF28B82),
    onError = Color(0xFF4F1414)
)

val SelahShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SelahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SelahTypography,
        shapes = SelahShapes,
        content = content
    )
}
