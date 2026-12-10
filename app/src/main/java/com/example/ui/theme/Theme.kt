package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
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

private val NurLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldSecondary,
    onSecondary = OnGoldSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = OasisTealTertiary,
    onTertiary = OnOasisTealTertiary,
    tertiaryContainer = OasisTealContainer,
    onTertiaryContainer = OnOasisTealContainer,
    background = IvoryBackground,
    onBackground = CharcoalOnSurface,
    surface = IvorySurface,
    onSurface = CharcoalOnSurface,
    surfaceVariant = IvorySurfaceContainer,
    onSurfaceVariant = MutedOnSurfaceVariant,
    surfaceContainerLowest = IvorySurfaceLow,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurfaceContainer,
    surfaceContainerHigh = IvorySurfaceHigh,
    outline = SandOutline,
    outlineVariant = SandOutlineVariant,
    error = RoseError
)

private val NurDarkColorScheme = darkColorScheme(
    primary = JadePrimaryDark,
    onPrimary = OnJadePrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SoftGoldDark,
    onSecondary = OnSoftGoldDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = TealTertiaryDark,
    onTertiary = OnTealTertiaryDark,
    tertiaryContainer = TealContainerDark,
    onTertiaryContainer = OnTealContainerDark,
    background = NightBackground,
    onBackground = WarmIvoryOnDark,
    surface = NightSurface,
    onSurface = WarmIvoryOnDark,
    surfaceVariant = NightSurfaceContainer,
    onSurfaceVariant = MutedSageOnDark,
    surfaceContainerLowest = NightSurfaceLow,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurfaceContainer,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = RoseErrorDark
)

val NurShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NurWaktuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NurDarkColorScheme
        else -> NurLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NurWaktuTypography,
        shapes = NurShapes,
        content = content
    )
}
