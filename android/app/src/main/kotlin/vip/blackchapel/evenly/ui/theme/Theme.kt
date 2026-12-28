package vip.blackchapel.evenly.ui.theme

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

// Below Android 12 there is no wallpaper colour; these are the mockup's "Ocean" scheme (seed #00658f).
private val Light = lightColorScheme(
    primary = Color(0xFF236488),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC7E7FF),
    onPrimaryContainer = Color(0xFF004C6D),
    secondaryContainer = Color(0xFFD2E5F5),
    onSecondaryContainer = Color(0xFF384956),
    tertiary = Color(0xFF63597C),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFBA1A1A),
    background = Color(0xFFF6FAFE),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF6FAFE),
    onSurface = Color(0xFF181C20),
    onSurfaceVariant = Color(0xFF41484D),
    surfaceContainer = Color(0xFFEBEEF3),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF93CDF6),
    onPrimary = Color(0xFF00344C),
    primaryContainer = Color(0xFF004C6D),
    onPrimaryContainer = Color(0xFFC7E7FF),
    secondaryContainer = Color(0xFF384956),
    onSecondaryContainer = Color(0xFFD2E5F5),
    tertiary = Color(0xFFCDC0E9),
    onTertiary = Color(0xFF342B4B),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF101417),
    onBackground = Color(0xFFDFE3E7),
    surface = Color(0xFF101417),
    onSurface = Color(0xFFDFE3E7),
    onSurfaceVariant = Color(0xFFC1C7CE),
    surfaceContainer = Color(0xFF1C2024),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41484D),
)

@Composable
fun EvenlyTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = colors, content = content)
}
