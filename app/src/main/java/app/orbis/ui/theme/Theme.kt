package app.orbis.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import app.orbis.domain.model.ThemeMode

private val OrbisLight = lightColorScheme(
    primary = Color(0xFF3949AB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EAF6),
    onPrimaryContainer = Color(0xFF1A237E),
    secondary = Color(0xFF00838F),
    background = Color(0xFFF8F9FD),
    surface = Color(0xFFF8F9FD),
    surfaceVariant = Color(0xFFEDEFF7),
    onSurface = Color(0xFF191C24),
)

private val OrbisDark = darkColorScheme(
    primary = Color(0xFF9FA8DA),
    onPrimary = Color(0xFF0F1336),
    primaryContainer = Color(0xFF232B5C),
    onPrimaryContainer = Color(0xFFE8EAF6),
    secondary = Color(0xFF80DEEA),
    background = Color(0xFF0E111A),
    surface = Color(0xFF0E111A),
    surfaceVariant = Color(0xFF1A1F2E),
    onSurface = Color(0xFFEAECF5),
)

@Composable
fun OrbisTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> OrbisDark
        else -> OrbisLight
    }
    MaterialTheme(
        colorScheme = colors,
        content = content,
    )
}
