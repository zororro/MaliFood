package com.malifood.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MaliFoodColorScheme = lightColorScheme(
    primary = VertSombre,
    onPrimary = Blanc,
    primaryContainer = VertClair,
    onPrimaryContainer = VertSombre,
    secondary = VertMoyen,
    onSecondary = Blanc,
    secondaryContainer = VertClair,
    onSecondaryContainer = VertSombre,
    background = Creme,
    onBackground = TexteSombre,
    surface = Blanc,
    onSurface = TexteSombre,
    surfaceContainer = Blanc,
    surfaceContainerLowest = Blanc,
    surfaceContainerLow = Blanc,
    surfaceContainerHigh = Blanc,
    surfaceContainerHighest = Blanc,
    error = RougeErreur,
    onError = Blanc
)

@Composable
fun MaliFoodTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MaliFoodColorScheme,
        typography = Typography,
        content = content
    )
}
