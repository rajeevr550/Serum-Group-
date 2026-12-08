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

private val LightColors = lightColorScheme(
    primary = LabBurgundy,
    onPrimary = Color.White,
    primaryContainer = LabBurgundyContainer,
    onPrimaryContainer = OnLabBurgundyContainer,
    secondary = ClinicalSlateBlue,
    onSecondary = Color.White,
    secondaryContainer = ClinicalSlateContainer,
    onSecondaryContainer = OnClinicalSlateContainer,
    tertiary = NormalTeal,
    onTertiary = Color.White,
    tertiaryContainer = NormalTealContainer,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonContainer,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = SoftSurfaceLow,
    surfaceContainer = PaperBackground,
    surfaceContainerHigh = SoftSurfaceVariant,
    surfaceContainerHighest = SoftSurfaceHigh,
    outline = BorderHairline,
    outlineVariant = Color(0xFFEBE4E1)
)

private val DarkColors = darkColorScheme(
    primary = DarkBurgundy,
    onPrimary = DarkOnBurgundy,
    primaryContainer = DarkBurgundyContainer,
    onPrimaryContainer = Color(0xFFFFDCE5),
    secondary = DarkSlateBlue,
    onSecondary = Color(0xFF102A52),
    secondaryContainer = Color(0xFF1D3A69),
    onSecondaryContainer = Color(0xFFD9E6FF),
    tertiary = Color(0xFF7FD9CF),
    error = Color(0xFFFF8A80),
    errorContainer = Color(0xFF5D1214),
    background = DarkBackground,
    onBackground = Color(0xFFF5EFF1),
    surface = DarkSurface,
    onSurface = Color(0xFFF5EFF1),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD5C8CC),
    surfaceContainerLowest = Color(0xFF100C0E),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF231C1E),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceHigh,
    outline = Color(0xFF4F4346),
    outlineVariant = Color(0xFF392F32)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun CbcReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
