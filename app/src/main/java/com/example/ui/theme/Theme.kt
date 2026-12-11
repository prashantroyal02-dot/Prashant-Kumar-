package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DgClubDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color.White,
    primaryContainer = ElectricBlueDeep,
    onPrimaryContainer = SlateTextPrimary,
    secondary = CyanAccent,
    onSecondary = ObsidianBlack,
    secondaryContainer = NavySurfaceHighest,
    onSecondaryContainer = CyanAccent,
    tertiary = IndigoAccent,
    onTertiary = Color.White,
    background = ObsidianBlack,
    onBackground = SlateTextPrimary,
    surface = DeepNavy,
    onSurface = SlateTextPrimary,
    surfaceVariant = NavySurface,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceHighest,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
    error = RoseInactive,
    onError = Color.White,
    errorContainer = RoseSurface,
    onErrorContainer = RoseInactive
)

val DgClubShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DgClubTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = DgClubDarkColorScheme,
        typography = DgClubTypography,
        shapes = DgClubShapes,
        content = content
    )
}
