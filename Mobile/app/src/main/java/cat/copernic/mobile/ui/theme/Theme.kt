package cat.copernic.mobile.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Colores para modo oscuro
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),      // Morado brillante
    secondary = Color(0xFF03DAC6),    // Verde-agua
    tertiary = Color(0xFFFF4081),     // Rosa
    background = Color(0xFF121212),   // Fondo oscuro
    surface = Color(0xFF1E1E1E),      // Tarjetas/Paneles
    onPrimary = Color.Black,           // Texto sobre primary
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,        // Texto sobre fondo oscuro
    onSurface = Color.White
)

// Colores para modo claro
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),      // Morado oscuro
    secondary = Color(0xFF03DAC5),    // Verde-agua
    tertiary = Color(0xFFD81B60),     // Rosa fuerte
    background = Color(0xFFFFFFFF),   // Fondo claro
    surface = Color(0xFFF2F2F2),      // Tarjetas/Paneles
    onPrimary = Color.White,           // Texto sobre primary
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color.Black,        // Texto sobre fondo claro
    onSurface = Color.Black
)

@Composable
fun MobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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