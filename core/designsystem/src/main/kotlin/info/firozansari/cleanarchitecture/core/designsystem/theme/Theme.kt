package info.firozansari.cleanarchitecture.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import info.firozansari.cleanarchitecture.core.model.ThemeMode

private val LightColorScheme =
    lightColorScheme(
        primary = BrandTeal40,
        onPrimary = Color.White,
        primaryContainer = BrandTealContainerLight,
        onPrimaryContainer = Color(0xFF002020),
        secondary = SlateBlue40,
        onSecondary = Color.White,
        secondaryContainer = SlateBlueContainerLight,
        onSecondaryContainer = Color(0xFF051F1F),
        tertiary = IndigoAccent40,
        onTertiary = Color.White,
        tertiaryContainer = IndigoContainerLight,
        onTertiaryContainer = Color(0xFF041C35),
        background = SurfaceLight,
        surface = SurfaceLight,
        surfaceVariant = SurfaceContainerLight,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = BrandTeal80,
        onPrimary = Color(0xFF003737),
        primaryContainer = BrandTealContainerDark,
        onPrimaryContainer = BrandTealContainerLight,
        secondary = SlateBlue80,
        onSecondary = Color(0xFF1C3535),
        secondaryContainer = SlateBlueContainerDark,
        onSecondaryContainer = SlateBlueContainerLight,
        tertiary = IndigoAccent80,
        onTertiary = Color(0xFF1C314B),
        tertiaryContainer = IndigoContainerDark,
        onTertiaryContainer = IndigoContainerLight,
        background = SurfaceDark,
        surface = SurfaceDark,
        surfaceVariant = SurfaceContainerDark,
    )

/**
 * Root Material 3 theme for the application.
 *
 * Respects persisted [themeMode] and optionally enables Android 12+ Material You dynamic colors.
 */
@Composable
fun CleanArchTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CleanArchTypography,
        content = content,
    )
}
