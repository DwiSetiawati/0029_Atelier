package com.example.atelier.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Skema warna mode terang (nilai dari Color.kt)
private val LightColorScheme = lightColorScheme(
    primary = AtelierPrimary,
    onPrimary = AtelierOnPrimary,
    primaryContainer = AtelierPrimaryContainer,
    onPrimaryContainer = AtelierOnPrimaryContainer,
    secondary = AtelierSecondary,
    onSecondary = AtelierOnSecondary,
    secondaryContainer = AtelierSecondaryContainer,
    onSecondaryContainer = AtelierOnSecondaryContainer,
    tertiary = AtelierTertiary,
    onTertiary = AtelierOnTertiary,
    tertiaryContainer = AtelierTertiaryContainer,
    onTertiaryContainer = AtelierOnTertiaryContainer,
    error = AtelierError,
    onError = AtelierOnError,
    errorContainer = AtelierErrorContainer,
    onErrorContainer = AtelierOnErrorContainer,
    background = AtelierBackground,
    onBackground = AtelierOnBackground,
    surface = AtelierSurface,
    onSurface = AtelierOnSurface,
    surfaceVariant = AtelierSurfaceVariant,
    onSurfaceVariant = AtelierOnSurfaceVariant,
    outline = AtelierOutline,
    outlineVariant = AtelierOutlineVariant
)

// Skema warna mode gelap
private val DarkColorScheme = darkColorScheme(
    primary = AtelierPrimaryDark,
    onPrimary = AtelierOnPrimaryDark,
    primaryContainer = AtelierPrimaryContainerDark,
    onPrimaryContainer = AtelierOnPrimaryContainerDark,
    secondary = AtelierSecondaryDark,
    onSecondary = AtelierOnSecondaryDark,
    secondaryContainer = AtelierSecondaryContainerDark,
    onSecondaryContainer = AtelierOnSecondaryContainerDark,
    tertiary = AtelierTertiaryDark,
    onTertiary = AtelierOnTertiaryDark,
    tertiaryContainer = AtelierTertiaryContainerDark,
    onTertiaryContainer = AtelierOnTertiaryContainerDark,
    error = AtelierErrorDark,
    onError = AtelierOnErrorDark,
    errorContainer = AtelierErrorContainerDark,
    onErrorContainer = AtelierOnErrorContainerDark,
    background = AtelierBackgroundDark,
    onBackground = AtelierOnBackgroundDark,
    surface = AtelierSurfaceDark,
    onSurface = AtelierOnSurfaceDark,
    surfaceVariant = AtelierSurfaceVariantDark,
    onSurfaceVariant = AtelierOnSurfaceVariantDark,
    outline = AtelierOutlineDark,
    outlineVariant = AtelierOutlineVariantDark
)

// Sudut membulat yang seragam: field 12dp, kartu 20dp, sheet 28dp
private val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/*
 * Tema Material 3 aplikasi Atelier (SRS 4.1).
 * Dynamic color tidak dipakai agar identitas warna butik tetap konsisten.
 */
@Composable
fun AtelierTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AtelierShapes,
        content = content
    )
}
