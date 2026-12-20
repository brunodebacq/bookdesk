package com.bookdesk.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = OnForestGreen,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = TerracottaSecondary,
    onSecondary = OnTerracotta,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = WarmGoldTertiary,
    onTertiary = OnWarmGold,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = OnWarmGoldContainer,
    background = CreamBackground,
    onBackground = InkTextPrimary,
    surface = WarmSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    outline = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = SageGreenPrimaryDark,
    onPrimary = OnSageGreenDark,
    primaryContainer = SageGreenContainerDark,
    onPrimaryContainer = OnSageGreenContainerDark,
    secondary = SoftTerracottaDark,
    onSecondary = OnSoftTerracottaDark,
    secondaryContainer = SoftTerracottaContainerDark,
    onSecondaryContainer = OnSoftTerracottaContainerDark,
    tertiary = SoftGoldTertiaryDark,
    onTertiary = OnSoftGoldDark,
    tertiaryContainer = SoftGoldContainerDark,
    onTertiaryContainer = OnSoftGoldContainerDark,
    background = DarkEspressoBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline
)

@Composable
fun BookDeskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Standaard op false zodat het warme BookDesk-palet zichtbaar is, maar door gebruiker aan te zetten in Instellingen
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BookDeskTypography,
        content = content
    )
}
