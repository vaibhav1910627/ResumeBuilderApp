package com.example.myresumeapp.core.theme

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

//private val DarkColorScheme = darkColorScheme(
//    primary = Purple80,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
//)
//
//private val LightColorScheme = lightColorScheme(
//    primary = Purple40,
//    secondary = PurpleGrey40,
//    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
//)


//private val LightColorScheme = lightColorScheme(
//    primary = DeepNavy,
//    onPrimary = Color.White,
//    primaryContainer = NavyContainerLight,
//    onPrimaryContainer = OnNavyContainerLight,
//    secondary = Color(0xFF4A5768),
//    onSecondary = Color.White,
//    secondaryContainer = Color(0xFFDDE3EC),
//    onSecondaryContainer = Color(0xFF17202B),
//    tertiary = ExpressiveAccent,
//    onTertiary = Color.White,
//    tertiaryContainer = ExpressiveAccentContainer,
//    onTertiaryContainer = OnExpressiveAccentContainer,
//    background = BackgroundLight,
//    onBackground = OnBackgroundLight,
//    surface = SurfaceLight,
//    onSurface = OnBackgroundLight,
//    surfaceVariant = SurfaceVariantLight,
//    onSurfaceVariant = Color(0xFF475569)
//)
//
//private val DarkColorScheme = darkColorScheme(
//    primary = Color(0xFF90B0D8),
//    onPrimary = DeepNavyDark,
//    primaryContainer = DeepNavy,
//    onPrimaryContainer = Color(0xFFD6E4F5),
//    secondary = Color(0xFFB0C0D4),
//    onSecondary = Color(0xFF202C3A),
//    tertiary = Color(0xFF76D7F2),
//    onTertiary = Color(0xFF003645),
//    tertiaryContainer = Color(0xFF00546C),
//    onTertiaryContainer = Color(0xFFCBEFFA),
//    background = BackgroundDark,
//    onBackground = OnBackgroundDark,
//    surface = SurfaceDark,
//    onSurface = OnBackgroundDark,
//    surfaceVariant = SurfaceVariantDark,
//    onSurfaceVariant = Color(0xFFCBD5E1)
//)


private val LightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    outline = md_theme_light_outline
)

private val DarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    outline = md_theme_dark_outline
)

@Composable
fun MyResumeAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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
        typography = Typography,
        content = content
    )
}