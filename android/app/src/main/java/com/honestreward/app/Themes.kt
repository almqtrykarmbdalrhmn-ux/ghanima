package com.honestreward.app

import android.content.Context
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale

const val APP_NAME = "Ghanima Games"

/** A color theme: three gradient colors + a light accent, and the dark-mode background colors. */
class AppTheme(
    val id: String, val ar: String, val en: String,
    val maroon: Color, val purple: Color, val blue: Color, val cyan: Color,
    val dTop: Color, val dBottom: Color, val dDialog: Color
)

val THEMES = listOf(
    AppTheme("ghanima", "غنيمة", "Ghanima", Color(0xFF8E1B4A), Color(0xFF7C3AED), Color(0xFF2F6BFF), Color(0xFF22D3EE), Color(0xFF150F4F), Color(0xFF2A1160), Color(0xFF231A5E)),
    AppTheme("maroon_gold", "عنابي وذهبي", "Maroon & Gold", Color(0xFF7A1230), Color(0xFFC9971C), Color(0xFFE0B04A), Color(0xFFFFD98A), Color(0xFF2B0612), Color(0xFF4A0D22), Color(0xFF3A0A1B)),
    AppTheme("amber", "كهرماني", "Amber", Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFFBBF24), Color(0xFFFDE68A), Color(0xFF2A1500), Color(0xFF4A2A06), Color(0xFF3A2008)),
    AppTheme("electric", "أزرق كهربائي", "Electric Blue", Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFF031433), Color(0xFF06306B), Color(0xFF0A2552)),
    AppTheme("emerald", "زمردي", "Emerald", Color(0xFF065F46), Color(0xFF10B981), Color(0xFF14B8A6), Color(0xFF6EE7B7), Color(0xFF03251C), Color(0xFF064436), Color(0xFF08382C)),
    AppTheme("rose", "وردي", "Rose", Color(0xFF9D174D), Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFF3A0720), Color(0xFF5E0F37), Color(0xFF4A0B2B)),
    AppTheme("sunset", "غروب", "Sunset", Color(0xFFB91C1C), Color(0xFFF97316), Color(0xFFFB923C), Color(0xFFFDBA74), Color(0xFF2A0A06), Color(0xFF4A1A0A), Color(0xFF3A130A)),
    AppTheme("black_gold", "أسود وذهبي", "Black & Gold", Color(0xFF3A2E10), Color(0xFFC9A227), Color(0xFFF2D675), Color(0xFFFFE9A6), Color(0xFF0A0A0A), Color(0xFF1A1710), Color(0xFF191712))
)

// Brand palette = the selected theme (reads Compose state, so every screen recolors when the theme changes)
val MAROON: Color get() = Pal.theme.maroon
val PURPLE: Color get() = Pal.theme.purple
val BLUE: Color get() = Pal.theme.blue
val CYAN: Color get() = Pal.theme.cyan
val BRAND: List<Color> get() = listOf(Pal.theme.maroon, Pal.theme.purple, Pal.theme.blue)

object Pal {
    var dark by mutableStateOf(false)
    var themeId by mutableStateOf("ghanima")
    val theme: AppTheme get() = THEMES.firstOrNull { it.id == themeId } ?: THEMES[0]
    val text: Color get() = if (dark) Color(0xFFF7EEFF) else Color(0xFF241A3A)
    val soft: Color get() = if (dark) Color(0xFFCDB8E6) else Color(0xFF6B5E86)
    val glass: Color get() = if (dark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.72f)
    val glassBorder: Color get() = if (dark) Color.White.copy(alpha = 0.16f) else PURPLE.copy(alpha = 0.18f)
    val bgTop: Color get() = if (dark) theme.dTop else Color.White
    val bgBottom: Color get() = if (dark) theme.dBottom else Color(0xFFFAF7FF)
    val dialog: Color get() = if (dark) theme.dDialog else Color.White
    fun load(ctx: Context) {
        val p = ctx.getSharedPreferences("hr", Context.MODE_PRIVATE)
        dark = p.getBoolean("dark", true)
        themeId = p.getString("theme", "ghanima") ?: "ghanima"
    }
    fun set(ctx: Context, v: Boolean) { dark = v; ctx.getSharedPreferences("hr", Context.MODE_PRIVATE).edit().putBoolean("dark", v).apply() }
    fun setTheme(ctx: Context, id: String) { themeId = id; ctx.getSharedPreferences("hr", Context.MODE_PRIVATE).edit().putString("theme", id).apply() }
}

object Lang {
    var ar by mutableStateOf(Locale.getDefault().language == "ar")
    fun load(ctx: Context) {
        val p = ctx.getSharedPreferences("hr", Context.MODE_PRIVATE)
        if (p.contains("lang")) ar = p.getString("lang", "ar") == "ar"
    }
    fun set(ctx: Context, isAr: Boolean) { ar = isAr; ctx.getSharedPreferences("hr", Context.MODE_PRIVATE).edit().putString("lang", if (isAr) "ar" else "en").apply() }
}

fun tr(ar: String, en: String) = if (Lang.ar) ar else en

@Composable fun GhanimaTheme(content: @Composable () -> Unit) {
    val d = Pal.dark
    val scheme = if (d) darkColorScheme(
        primary = PURPLE, onPrimary = Color.White, secondary = CYAN, background = Pal.bgBottom, surface = Pal.bgBottom,
        onSurface = Pal.text, onBackground = Pal.text, surfaceVariant = Pal.glass, onSurfaceVariant = Pal.soft, outline = Pal.soft,
        surfaceContainerHigh = Pal.dialog, surfaceContainerHighest = Pal.dialog, surfaceContainer = Pal.dialog
    ) else lightColorScheme(
        primary = PURPLE, onPrimary = Color.White, secondary = CYAN, background = Pal.bgTop, surface = Pal.bgTop,
        onSurface = Pal.text, onBackground = Pal.text, surfaceVariant = Pal.glass, onSurfaceVariant = Pal.soft, outline = Pal.soft,
        surfaceContainerHigh = Pal.dialog, surfaceContainerHighest = Pal.dialog, surfaceContainer = Pal.dialog
    )
    CompositionLocalProvider(LocalLayoutDirection provides (if (Lang.ar) LayoutDirection.Rtl else LayoutDirection.Ltr)) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = Shapes(small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(28.dp)),
            content = content
        )
    }
}
