package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val NreDarkColorScheme = darkColorScheme(
    primary = NreGold,
    onPrimary = NreBlack,
    primaryContainer = NreGoldDim,
    onPrimaryContainer = NreGoldSoft,
    inversePrimary = NreGoldDark,
    secondary = NreCyan,
    onSecondary = NreBlack,
    secondaryContainer = NreCyanDim,
    onSecondaryContainer = NreCyan,
    tertiary = NreCrimson,
    onTertiary = NreTextPrimary,
    tertiaryContainer = NreCrimsonDim,
    onTertiaryContainer = NreCrimsonBright,
    background = NreVoid,
    onBackground = NreTextPrimary,
    surface = NrePanel,
    onSurface = NreTextPrimary,
    surfaceVariant = NrePanelSoft,
    onSurfaceVariant = NreTextMuted,
    surfaceContainerLowest = NreBlack,
    surfaceContainerLow = NreCharcoal,
    surfaceContainer = NrePanel,
    surfaceContainerHigh = NrePanelSoft,
    surfaceContainerHighest = NrePanelElevated,
    inverseSurface = NreIvory,
    inverseOnSurface = NreVoid,
    outline = NreBorder,
    outlineVariant = NreBorderGold,
    error = NreDanger,
    onError = NreTextPrimary,
    errorContainer = NreDangerDim,
    onErrorContainer = NreDanger,
    scrim = NreScrim
)

val NreLightColorScheme = lightColorScheme(
    primary = NreGoldDark,
    onPrimary = NreLightSurface,
    primaryContainer = NreGoldSoft.copy(alpha = 0.35f),
    onPrimaryContainer = NreLightTextPrimary,
    inversePrimary = NreGold,
    secondary = NreCyanDark,
    onSecondary = NreLightSurface,
    secondaryContainer = NreCyanDim,
    onSecondaryContainer = NreCyanDark,
    tertiary = NreCrimson,
    onTertiary = NreLightSurface,
    tertiaryContainer = NreCrimsonDim,
    onTertiaryContainer = NreCrimson,
    background = NreLightBackground,
    onBackground = NreLightTextPrimary,
    surface = NreLightSurface,
    onSurface = NreLightTextPrimary,
    surfaceVariant = NreLightSurfaceSoft,
    onSurfaceVariant = NreLightTextMuted,
    surfaceContainerLowest = NreLightSurface,
    surfaceContainerLow = NreLightBackground,
    surfaceContainer = NreLightSurfaceSoft,
    surfaceContainerHigh = NreLightSurfaceElevated,
    surfaceContainerHighest = NreLightSurfaceElevated,
    inverseSurface = NreCharcoal,
    inverseOnSurface = NreTextPrimary,
    outline = NreLightBorder,
    outlineVariant = NreBorderGold,
    error = NreDanger,
    onError = NreLightSurface,
    errorContainer = NreDangerDim,
    onErrorContainer = NreCrimson,
    scrim = NreScrim
)

val NreShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NotRealEngineTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NreDarkColorScheme
        else -> NreLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = NreShapes,
        content = content
    )
}
