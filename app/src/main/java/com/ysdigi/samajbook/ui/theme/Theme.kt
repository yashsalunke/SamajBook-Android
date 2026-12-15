package com.ysdigi.samajbook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SamajBookColors = lightColorScheme(
    primary = Kumkum600,
    onPrimary = Color.White,
    primaryContainer = Kumkum50,
    onPrimaryContainer = Kumkum800,
    secondary = Gold500,
    onSecondary = Ink900,
    secondaryContainer = Gold100,
    onSecondaryContainer = Ink900,
    tertiary = Neel600,
    onTertiary = Cream,
    background = Cream,
    onBackground = Ink950,
    surface = Cream,
    onSurface = Ink950,
    surfaceContainer = HeaderPaper,
    surfaceVariant = Sandal,
    onSurfaceVariant = Ink700,
    outline = Ink200,
    error = RoseBrand,
)

@Composable
fun SamajBookTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SamajBookColors,
        typography = SamajBookTypography,
        content = content,
    )
}
