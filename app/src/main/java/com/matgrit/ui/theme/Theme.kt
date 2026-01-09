package com.matgrit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Dark color scheme - the ONLY theme
private val MatgritDarkColorScheme = darkColorScheme(
    primary = MatgritBlue,
    onPrimary = MatgritWhite,
    primaryContainer = MatgritBlueDark,
    onPrimaryContainer = MatgritWhite,

    secondary = MatgritGreen,
    onSecondary = MatgritBlack,

    background = MatgritBlack,
    onBackground = MatgritWhite,

    surface = MatgritDarkGray,
    onSurface = MatgritWhite,
    surfaceVariant = MatgritMediumGray,
    onSurfaceVariant = MatgritLightGray,

    error = MatgritRed,
    onError = MatgritWhite,

    outline = MatgritDimGray
)

@Composable
fun MatgritTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MatgritDarkColorScheme,
        typography = MatgritTypography,
        content = content
    )
}
