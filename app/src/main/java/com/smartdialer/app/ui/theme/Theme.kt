package com.smartdialer.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

/**
 * Theme family shown as filter chips in the theme picker.
 */
enum class ThemeCategory { DARK, LIGHT, DYNAMIC }

/**
 * Full description of one Smart Dialer skin.
 *
 * The first block of fields is the original palette contract that every screen already uses.
 * The second block (all with safe defaults) powers the advanced theme engine:
 * gradients, glow, AMOLED flag, animated caller backgrounds and picker metadata.
 */
data class AppThemePalette(
    val id: String,
    val name: String,
    val primary: Color,
    val primaryLight: Color,
    val primaryUltraLight: Color,
    val background: Color,
    val surface: Color,
    val cardBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val isDark: Boolean,
    val dialpadButtonBg: Color,
    val dialpadText: Color,
    val dialpadSubText: Color,
    val callButtonColor: Color,
    val callerScreenGradient: List<Color>,
    val callerAccent: Color,
    val callerButtonBg: Color,
    val topBarBg: Color,
    val bottomBarBg: Color,
    // ---- Advanced engine fields ----
    val description: String = "",
    val category: ThemeCategory = if (isDark) ThemeCategory.DARK else ThemeCategory.LIGHT,
    val badge: String? = null,
    val secondaryAccent: Color = primaryLight,
    val onPrimary: Color = if (primary.luminance() > 0.55f) Color(0xFF0B0B0F) else Color.White,
    val backgroundGradient: List<Color> = listOf(background, background, background),
    val glowColor: Color = primary.copy(alpha = 0.35f),
    val isAmoled: Boolean = false,
    val animatedCallerBackground: Boolean = false,
    val minSdk: Int = Build.VERSION_CODES.O
)

/** Ensures a gradient always has exactly 3 stops so it can be animated safely. */
private fun List<Color>.normalized3(): List<Color> = when {
    isEmpty() -> listOf(Color.Black, Color.Black, Color.Black)
    size == 1 -> listOf(this[0], this[0], this[0])
    size == 2 -> listOf(this[0], lerp(this[0], this[1], 0.5f), this[1])
    else -> listOf(this[0], this[size / 2], this[size - 1])
}

// =====================================================================
// DARK THEMES
// =====================================================================

val ClassicDarkPalette = AppThemePalette(
    id = "CLASSIC_DARK",
    name = "Classic Dark",
    description = "Deep navy gradient with sleek indigo controls",
    primary = Color(0xFF6366F1),
    primaryLight = Color(0xFF818CF8),
    primaryUltraLight = Color(0xFF1E1B4B),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    cardBackground = Color(0xFF1E293B),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    divider = Color(0xFF334155),
    isDark = true,
    dialpadButtonBg = Color(0xFF1E293B),
    dialpadText = Color(0xFFF8FAFC),
    dialpadSubText = Color(0xFF94A3B8),
    callButtonColor = Color(0xFF22C55E),
    callerScreenGradient = listOf(Color(0xFF0B1021), Color(0xFF1E1B4B), Color(0xFF0F172A)),
    callerAccent = Color(0xFF6366F1),
    callerButtonBg = Color(0x33FFFFFF),
    topBarBg = Color(0xFF0F172A),
    bottomBarBg = Color(0xFF0F172A),
    secondaryAccent = Color(0xFF22D3EE),
    backgroundGradient = listOf(Color(0xFF0F172A), Color(0xFF111A33), Color(0xFF0F172A)),
    animatedCallerBackground = true
)

val IosGlassPalette = AppThemePalette(
    id = "IOS_GLASS",
    name = "iOS Glassmorphism",
    description = "Frosted translucent glass with Apple-style blur",
    primary = Color(0xFF0A84FF),
    primaryLight = Color(0xFF5AC8FA),
    primaryUltraLight = Color(0xFF1C2C3E),
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    cardBackground = Color(0xFF2C2C2E),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8E8E93),
    textMuted = Color(0xFF636366),
    divider = Color(0xFF38383A),
    isDark = true,
    dialpadButtonBg = Color(0xFF2A2A2D),
    dialpadText = Color(0xFFFFFFFF),
    dialpadSubText = Color(0xFF8E8E93),
    callButtonColor = Color(0xFF30D158),
    callerScreenGradient = listOf(Color(0xFF1C2C3E), Color(0xFF1C1C1E), Color(0xFF000000)),
    callerAccent = Color(0xFF0A84FF),
    callerButtonBg = Color(0x38FFFFFF),
    topBarBg = Color(0xFF1C1C1E),
    bottomBarBg = Color(0xFF1C1C1E),
    secondaryAccent = Color(0xFFBF5AF2),
    backgroundGradient = listOf(Color(0xFF0B0B0D), Color(0xFF000000), Color(0xFF0B0B0D)),
    glowColor = Color(0x550A84FF)
)

val SamsungOneUiPalette = AppThemePalette(
    id = "SAMSUNG_ONE_UI",
    name = "Samsung One UI",
    description = "Midnight slate with clean circular One UI controls",
    primary = Color(0xFF0284C7),
    primaryLight = Color(0xFF38BDF8),
    primaryUltraLight = Color(0xFF0C243B),
    background = Color(0xFF0B1120),
    surface = Color(0xFF0F172A),
    cardBackground = Color(0xFF1E293B),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    divider = Color(0xFF1E293B),
    isDark = true,
    dialpadButtonBg = Color(0xFF1E293B),
    dialpadText = Color(0xFFF8FAFC),
    dialpadSubText = Color(0xFF94A3B8),
    callButtonColor = Color(0xFF10B981),
    callerScreenGradient = listOf(Color(0xFF0F172A), Color(0xFF0C243B), Color(0xFF0B1120)),
    callerAccent = Color(0xFF38BDF8),
    callerButtonBg = Color(0x3338BDF8),
    topBarBg = Color(0xFF0B1120),
    bottomBarBg = Color(0xFF0F172A),
    secondaryAccent = Color(0xFF34D399),
    backgroundGradient = listOf(Color(0xFF0B1120), Color(0xFF0D1628), Color(0xFF0B1120))
)

val CyberpunkAmoledPalette = AppThemePalette(
    id = "CYBERPUNK_AMOLED",
    name = "Cyberpunk AMOLED",
    description = "Pitch black OLED with neon cyan & magenta glow",
    badge = "NEON",
    primary = Color(0xFF00F0FF),
    primaryLight = Color(0xFFFF007F),
    primaryUltraLight = Color(0xFF002B30),
    background = Color(0xFF000000),
    surface = Color(0xFF080814),
    cardBackground = Color(0xFF0E0E22),
    textPrimary = Color(0xFFE6FDFF),
    textSecondary = Color(0xFF9D9DB8),
    textMuted = Color(0xFF6B6B8A),
    divider = Color(0xFF1F1B3B),
    isDark = true,
    dialpadButtonBg = Color(0xFF0D0D1F),
    dialpadText = Color(0xFF00F0FF),
    dialpadSubText = Color(0xFFFF007F),
    callButtonColor = Color(0xFF00F0FF),
    callerScreenGradient = listOf(Color(0xFF000000), Color(0xFF120324), Color(0xFF00151A)),
    callerAccent = Color(0xFF00F0FF),
    callerButtonBg = Color(0xFF141428),
    topBarBg = Color(0xFF000000),
    bottomBarBg = Color(0xFF080814),
    secondaryAccent = Color(0xFFFF007F),
    backgroundGradient = listOf(Color(0xFF000000), Color(0xFF05010C), Color(0xFF000000)),
    glowColor = Color(0x6600F0FF),
    isAmoled = true,
    animatedCallerBackground = true
)

val EmeraldAuroraPalette = AppThemePalette(
    id = "EMERALD_AURORA",
    name = "Emerald Aurora",
    description = "Animated teal & emerald aurora with luxury sheen",
    badge = "ANIMATED",
    primary = Color(0xFF10B981),
    primaryLight = Color(0xFF34D399),
    primaryUltraLight = Color(0xFF063326),
    background = Color(0xFF021B1A),
    surface = Color(0xFF042F2E),
    cardBackground = Color(0xFF064E3B),
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFF6EE7B7),
    textMuted = Color(0xFF34D399).copy(alpha = 0.7f),
    divider = Color(0xFF065F46),
    isDark = true,
    dialpadButtonBg = Color(0xFF064E3B),
    dialpadText = Color(0xFFECFDF5),
    dialpadSubText = Color(0xFF6EE7B7),
    callButtonColor = Color(0xFF10B981),
    callerScreenGradient = listOf(Color(0xFF021B1A), Color(0xFF064E3B), Color(0xFF042F2E)),
    callerAccent = Color(0xFF10B981),
    callerButtonBg = Color(0x3310B981),
    topBarBg = Color(0xFF021B1A),
    bottomBarBg = Color(0xFF042F2E),
    secondaryAccent = Color(0xFF2DD4BF),
    backgroundGradient = listOf(Color(0xFF021B1A), Color(0xFF032622), Color(0xFF021B1A)),
    animatedCallerBackground = true
)

val SunsetVelvetPalette = AppThemePalette(
    id = "SUNSET_VELVET",
    name = "Sunset Velvet",
    description = "Warm royal purple & ruby crimson gradient",
    primary = Color(0xFFE11D48),
    primaryLight = Color(0xFFFB7185),
    primaryUltraLight = Color(0xFF3B0718),
    background = Color(0xFF180A28),
    surface = Color(0xFF2A0B3F),
    cardBackground = Color(0xFF3B0A2E),
    textPrimary = Color(0xFFFFF1F2),
    textSecondary = Color(0xFFFDA4AF),
    textMuted = Color(0xFFF43F5E).copy(alpha = 0.7f),
    divider = Color(0xFF4C0519),
    isDark = true,
    dialpadButtonBg = Color(0xFF2A0B3F),
    dialpadText = Color(0xFFFFF1F2),
    dialpadSubText = Color(0xFFFDA4AF),
    callButtonColor = Color(0xFF22C55E),
    callerScreenGradient = listOf(Color(0xFF4C0519), Color(0xFF3B0764), Color(0xFF180A28)),
    callerAccent = Color(0xFFE11D48),
    callerButtonBg = Color(0x33E11D48),
    topBarBg = Color(0xFF180A28),
    bottomBarBg = Color(0xFF1F0B32),
    secondaryAccent = Color(0xFFF59E0B),
    backgroundGradient = listOf(Color(0xFF180A28), Color(0xFF220A2A), Color(0xFF180A28)),
    animatedCallerBackground = true
)

val PureAmoledPalette = AppThemePalette(
    id = "AMOLED_BLACK",
    name = "Pure AMOLED Black",
    description = "Battery-saving true #000000 black for OLED screens",
    badge = "BATTERY",
    primary = Color(0xFF3B82F6),
    primaryLight = Color(0xFF60A5FA),
    primaryUltraLight = Color(0xFF0B192E),
    background = Color(0xFF000000),
    surface = Color(0xFF0A0A0A),
    cardBackground = Color(0xFF121212),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    divider = Color(0xFF27272A),
    isDark = true,
    dialpadButtonBg = Color(0xFF141414),
    dialpadText = Color(0xFFFFFFFF),
    dialpadSubText = Color(0xFF71717A),
    callButtonColor = Color(0xFF22C55E),
    callerScreenGradient = listOf(Color(0xFF000000), Color(0xFF050505), Color(0xFF000000)),
    callerAccent = Color(0xFF3B82F6),
    callerButtonBg = Color(0x28FFFFFF),
    topBarBg = Color(0xFF000000),
    bottomBarBg = Color(0xFF000000),
    isAmoled = true
)

val RoyalGoldPalette = AppThemePalette(
    id = "ROYAL_GOLD",
    name = "Royal Obsidian Gold",
    description = "Luxury obsidian black with warm 24K amber gold",
    badge = "PREMIUM",
    primary = Color(0xFFF59E0B),
    primaryLight = Color(0xFFFBBF24),
    primaryUltraLight = Color(0xFF2B1D05),
    background = Color(0xFF0F0D0A),
    surface = Color(0xFF1C1914),
    cardBackground = Color(0xFF262119),
    textPrimary = Color(0xFFFEF3C7),
    textSecondary = Color(0xFFFDE68A),
    textMuted = Color(0xFFD97706).copy(alpha = 0.8f),
    divider = Color(0xFF45361E),
    isDark = true,
    dialpadButtonBg = Color(0xFF1C1914),
    dialpadText = Color(0xFFFEF3C7),
    dialpadSubText = Color(0xFFD97706),
    callButtonColor = Color(0xFF10B981),
    callerScreenGradient = listOf(Color(0xFF0F0D0A), Color(0xFF2B1D05), Color(0xFF0F0D0A)),
    callerAccent = Color(0xFFF59E0B),
    callerButtonBg = Color(0x33F59E0B),
    topBarBg = Color(0xFF0F0D0A),
    bottomBarBg = Color(0xFF1C1914),
    secondaryAccent = Color(0xFFFDE68A),
    backgroundGradient = listOf(Color(0xFF0F0D0A), Color(0xFF17120A), Color(0xFF0F0D0A)),
    glowColor = Color(0x55F59E0B)
)

val OceanDepthPalette = AppThemePalette(
    id = "OCEAN_DEPTH",
    name = "Ocean Depth",
    description = "Deep-sea blue with animated teal currents",
    badge = "NEW",
    primary = Color(0xFF06B6D4),
    primaryLight = Color(0xFF67E8F9),
    primaryUltraLight = Color(0xFF083344),
    background = Color(0xFF020B18),
    surface = Color(0xFF071A2E),
    cardBackground = Color(0xFF0B2540),
    textPrimary = Color(0xFFE0F7FF),
    textSecondary = Color(0xFF7DD3FC),
    textMuted = Color(0xFF5B8BA8),
    divider = Color(0xFF12324F),
    isDark = true,
    dialpadButtonBg = Color(0xFF0B2540),
    dialpadText = Color(0xFFE0F7FF),
    dialpadSubText = Color(0xFF67E8F9),
    callButtonColor = Color(0xFF22C55E),
    callerScreenGradient = listOf(Color(0xFF020B18), Color(0xFF083344), Color(0xFF0B2540)),
    callerAccent = Color(0xFF06B6D4),
    callerButtonBg = Color(0x3306B6D4),
    topBarBg = Color(0xFF020B18),
    bottomBarBg = Color(0xFF071A2E),
    secondaryAccent = Color(0xFF3B82F6),
    backgroundGradient = listOf(Color(0xFF020B18), Color(0xFF041427), Color(0xFF020B18)),
    animatedCallerBackground = true
)

// =====================================================================
// LIGHT THEMES
// =====================================================================

val LightPurplePalette = AppThemePalette(
    id = "LIGHT_PURPLE",
    name = "Classic Purple (Light)",
    description = "Clean white backdrop with signature royal violet",
    primary = Color(0xFF5B42F3),
    primaryLight = Color(0xFF8B5CF6),
    primaryUltraLight = Color(0xFFF5F3FF),
    background = Color(0xFFF6F8FC),
    surface = Color(0xFFFFFFFF),
    cardBackground = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1E293B),
    textSecondary = Color(0xFF64748B),
    textMuted = Color(0xFF94A3B8),
    divider = Color(0xFFE2E8F0),
    isDark = false,
    dialpadButtonBg = Color(0xFFFFFFFF),
    dialpadText = Color(0xFF1E293B),
    dialpadSubText = Color(0xFF64748B),
    callButtonColor = Color(0xFF16A34A),
    callerScreenGradient = listOf(Color(0xFF0F0C29), Color(0xFF2A1B6B), Color(0xFF100E2E)),
    callerAccent = Color(0xFF8B5CF6),
    callerButtonBg = Color(0x33FFFFFF),
    topBarBg = Color(0xFFFFFFFF),
    bottomBarBg = Color(0xFFFFFFFF),
    backgroundGradient = listOf(Color(0xFFF6F8FC), Color(0xFFF3F0FF), Color(0xFFF6F8FC))
)

val ArcticFrostPalette = AppThemePalette(
    id = "ARCTIC_FROST",
    name = "Arctic Frost (Light)",
    description = "Crisp icy white with cool glacier-blue accents",
    badge = "NEW",
    primary = Color(0xFF0369A1),
    primaryLight = Color(0xFF0EA5E9),
    primaryUltraLight = Color(0xFFE0F2FE),
    background = Color(0xFFF4F9FD),
    surface = Color(0xFFFFFFFF),
    cardBackground = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0C1A2B),
    textSecondary = Color(0xFF4B6478),
    textMuted = Color(0xFF8AA0B3),
    divider = Color(0xFFDCE8F2),
    isDark = false,
    dialpadButtonBg = Color(0xFFFFFFFF),
    dialpadText = Color(0xFF0C1A2B),
    dialpadSubText = Color(0xFF4B6478),
    callButtonColor = Color(0xFF16A34A),
    callerScreenGradient = listOf(Color(0xFF0C1A2B), Color(0xFF0C4A6E), Color(0xFF082F49)),
    callerAccent = Color(0xFF38BDF8),
    callerButtonBg = Color(0x33FFFFFF),
    topBarBg = Color(0xFFFFFFFF),
    bottomBarBg = Color(0xFFFFFFFF),
    secondaryAccent = Color(0xFF14B8A6),
    backgroundGradient = listOf(Color(0xFFF4F9FD), Color(0xFFEAF5FC), Color(0xFFF4F9FD)),
    animatedCallerBackground = true
)

val RoseQuartzPalette = AppThemePalette(
    id = "ROSE_QUARTZ",
    name = "Rose Quartz (Light)",
    description = "Soft blush pink with elegant rose-gold highlights",
    badge = "NEW",
    primary = Color(0xFFDB2777),
    primaryLight = Color(0xFFF472B6),
    primaryUltraLight = Color(0xFFFCE7F3),
    background = Color(0xFFFDF7FA),
    surface = Color(0xFFFFFFFF),
    cardBackground = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF2B1220),
    textSecondary = Color(0xFF7A5566),
    textMuted = Color(0xFFB08A9B),
    divider = Color(0xFFF3DCE6),
    isDark = false,
    dialpadButtonBg = Color(0xFFFFFFFF),
    dialpadText = Color(0xFF2B1220),
    dialpadSubText = Color(0xFF7A5566),
    callButtonColor = Color(0xFF16A34A),
    callerScreenGradient = listOf(Color(0xFF2B1220), Color(0xFF831843), Color(0xFF3B0A24)),
    callerAccent = Color(0xFFF472B6),
    callerButtonBg = Color(0x33FFFFFF),
    topBarBg = Color(0xFFFFFFFF),
    bottomBarBg = Color(0xFFFFFFFF),
    secondaryAccent = Color(0xFFD97706),
    backgroundGradient = listOf(Color(0xFFFDF7FA), Color(0xFFFCEEF5), Color(0xFFFDF7FA))
)

// =====================================================================
// DYNAMIC THEMES (resolved at runtime)
// =====================================================================

/** Preview / fallback entry for "Follow System" (light ↔ dark with the OS). */
val SystemAutoPalette = ClassicDarkPalette.copy(
    id = "SYSTEM_AUTO",
    name = "Auto (Follow System)",
    description = "Switches between light & dark with your phone setting",
    category = ThemeCategory.DYNAMIC,
    badge = "AUTO",
    backgroundGradient = listOf(Color(0xFFF6F8FC), Color(0xFF5B42F3), Color(0xFF0F172A))
)

/** Preview / fallback entry for Material You (wallpaper-based colors). */
val MaterialYouPalette = ClassicDarkPalette.copy(
    id = "MATERIAL_YOU",
    name = "Material You",
    description = "Colors extracted from your wallpaper automatically",
    category = ThemeCategory.DYNAMIC,
    badge = "Android 12+",
    backgroundGradient = listOf(Color(0xFF7C4DFF), Color(0xFF00BFA5), Color(0xFFFFAB40)),
    animatedCallerBackground = true,
    minSdk = Build.VERSION_CODES.S
)

object AppThemeRegistry {

    const val DEFAULT_THEME_ID = "CLASSIC_DARK"

    /** Every theme in display order. */
    val all: List<AppThemePalette> = listOf(
        SystemAutoPalette,
        MaterialYouPalette,
        ClassicDarkPalette,
        IosGlassPalette,
        SamsungOneUiPalette,
        CyberpunkAmoledPalette,
        EmeraldAuroraPalette,
        SunsetVelvetPalette,
        OceanDepthPalette,
        PureAmoledPalette,
        RoyalGoldPalette,
        LightPurplePalette,
        ArcticFrostPalette,
        RoseQuartzPalette
    )

    private val byId: Map<String, AppThemePalette> = all.associateBy { it.id }

    /**
     * Static lookup (no Compose / Context needed). Dynamic themes return their preview palette;
     * use [rememberResolvedPalette] inside Compose for the real runtime colors.
     */
    fun getPalette(id: String): AppThemePalette = byId[id] ?: ClassicDarkPalette

    fun isSupported(palette: AppThemePalette): Boolean = Build.VERSION.SDK_INT >= palette.minSdk

    fun isSupported(id: String): Boolean = isSupported(getPalette(id))

    /** Human readable summary for settings rows. */
    fun summary(id: String): String {
        val p = getPalette(id)
        return if (p.description.isNotBlank()) "${p.name} • ${p.description}" else p.name
    }
}

// =====================================================================
// RUNTIME RESOLUTION (Material You / Follow-System)
// =====================================================================

@Composable
fun rememberResolvedPalette(themeId: String): AppThemePalette {
    val systemDark = isSystemInDarkTheme()
    val context = LocalContext.current
    return remember(themeId, systemDark, context) {
        resolvePalette(context, themeId, systemDark)
    }
}

fun resolvePalette(context: Context, themeId: String, systemDark: Boolean): AppThemePalette {
    return when (themeId) {
        "SYSTEM_AUTO" -> {
            val base = if (systemDark) ClassicDarkPalette else LightPurplePalette
            base.copy(id = "SYSTEM_AUTO", name = SystemAutoPalette.name, category = ThemeCategory.DYNAMIC)
        }
        "MATERIAL_YOU" -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    buildMaterialYouPalette(context, systemDark)
                } catch (t: Throwable) {
                    // Some OEM ROMs ship broken monet resources – never crash, just fall back.
                    if (systemDark) ClassicDarkPalette else LightPurplePalette
                }
            } else {
                if (systemDark) ClassicDarkPalette else LightPurplePalette
            }
        }
        else -> AppThemeRegistry.getPalette(themeId)
    }
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.S)
private fun buildMaterialYouPalette(context: Context, systemDark: Boolean): AppThemePalette {
    val cs: ColorScheme = if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    val dark: ColorScheme = if (systemDark) cs else dynamicDarkColorScheme(context)
    return AppThemePalette(
        id = "MATERIAL_YOU",
        name = MaterialYouPalette.name,
        description = MaterialYouPalette.description,
        category = ThemeCategory.DYNAMIC,
        badge = MaterialYouPalette.badge,
        minSdk = Build.VERSION_CODES.S,
        primary = cs.primary,
        primaryLight = cs.tertiary,
        primaryUltraLight = cs.primaryContainer,
        background = cs.background,
        surface = cs.surface,
        cardBackground = cs.surfaceContainer,
        textPrimary = cs.onBackground,
        textSecondary = cs.onSurfaceVariant,
        textMuted = cs.outline,
        divider = cs.outlineVariant,
        isDark = systemDark,
        dialpadButtonBg = cs.surfaceContainerHigh,
        dialpadText = cs.onSurface,
        dialpadSubText = cs.onSurfaceVariant,
        callButtonColor = Color(0xFF22C55E),
        callerScreenGradient = listOf(
            dark.background,
            lerp(dark.background, dark.primaryContainer, 0.65f),
            dark.surfaceContainerLowest
        ),
        callerAccent = dark.primary,
        callerButtonBg = Color.White.copy(alpha = 0.18f),
        topBarBg = cs.surface,
        bottomBarBg = cs.surface,
        secondaryAccent = cs.secondary,
        onPrimary = cs.onPrimary,
        backgroundGradient = listOf(
            cs.background,
            lerp(cs.background, cs.primaryContainer, 0.25f),
            cs.background
        ),
        glowColor = cs.primary.copy(alpha = 0.35f),
        animatedCallerBackground = true
    )
}

// =====================================================================
// SMOOTH ANIMATED THEME SWITCHING
// =====================================================================

private const val THEME_ANIM_MS = 450

@Composable
private fun Color.animated(label: String): Color =
    animateColorAsState(targetValue = this, animationSpec = tween(THEME_ANIM_MS), label = label).value

@Composable
private fun List<Color>.animated3(label: String): List<Color> {
    val n = normalized3()
    val a = n[0].animated("${label}0")
    val b = n[1].animated("${label}1")
    val c = n[2].animated("${label}2")
    return listOf(a, b, c)
}

/** Cross-fades every palette color when the user switches theme (no hard flash). */
@Composable
fun animatePalette(target: AppThemePalette): AppThemePalette = target.copy(
    primary = target.primary.animated("primary"),
    primaryLight = target.primaryLight.animated("primaryLight"),
    primaryUltraLight = target.primaryUltraLight.animated("primaryUltraLight"),
    background = target.background.animated("background"),
    surface = target.surface.animated("surface"),
    cardBackground = target.cardBackground.animated("cardBackground"),
    textPrimary = target.textPrimary.animated("textPrimary"),
    textSecondary = target.textSecondary.animated("textSecondary"),
    textMuted = target.textMuted.animated("textMuted"),
    divider = target.divider.animated("divider"),
    dialpadButtonBg = target.dialpadButtonBg.animated("dialpadButtonBg"),
    dialpadText = target.dialpadText.animated("dialpadText"),
    dialpadSubText = target.dialpadSubText.animated("dialpadSubText"),
    callButtonColor = target.callButtonColor.animated("callButtonColor"),
    callerScreenGradient = target.callerScreenGradient.animated3("callerGradient"),
    callerAccent = target.callerAccent.animated("callerAccent"),
    callerButtonBg = target.callerButtonBg.animated("callerButtonBg"),
    topBarBg = target.topBarBg.animated("topBarBg"),
    bottomBarBg = target.bottomBarBg.animated("bottomBarBg"),
    secondaryAccent = target.secondaryAccent.animated("secondaryAccent"),
    onPrimary = target.onPrimary.animated("onPrimary"),
    backgroundGradient = target.backgroundGradient.animated3("bgGradient"),
    glowColor = target.glowColor.animated("glowColor")
)

// =====================================================================
// MATERIAL 3 COLOR SCHEME (every slot filled so stock M3 widgets match)
// =====================================================================

private fun AppThemePalette.toColorScheme(dark: Boolean): ColorScheme {
    val onPrimaryContainer = if (dark) textPrimary else primary
    val error = if (dark) Color(0xFFF87171) else Color(0xFFDC2626)
    val errorContainer = if (dark) Color(0xFF7F1D1D) else Color(0xFFFEE2E2)
    val onErrorContainer = if (dark) Color(0xFFFEE2E2) else Color(0xFF7F1D1D)
    return if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryUltraLight,
            onPrimaryContainer = onPrimaryContainer,
            inversePrimary = primaryLight,
            secondary = secondaryAccent,
            onSecondary = if (secondaryAccent.luminance() > 0.55f) Color.Black else Color.White,
            secondaryContainer = lerp(surface, secondaryAccent, 0.22f),
            onSecondaryContainer = textPrimary,
            tertiary = primaryLight,
            onTertiary = if (primaryLight.luminance() > 0.55f) Color.Black else Color.White,
            tertiaryContainer = lerp(surface, primaryLight, 0.22f),
            onTertiaryContainer = textPrimary,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = cardBackground,
            onSurfaceVariant = textSecondary,
            surfaceTint = primary,
            inverseSurface = textPrimary,
            inverseOnSurface = background,
            error = error,
            onError = Color.White,
            errorContainer = errorContainer,
            onErrorContainer = onErrorContainer,
            outline = divider,
            outlineVariant = divider.copy(alpha = 0.6f),
            scrim = Color.Black,
            surfaceBright = lerp(surface, Color.White, 0.08f),
            surfaceDim = background,
            surfaceContainerLowest = background,
            surfaceContainerLow = lerp(background, surface, 0.5f),
            surfaceContainer = surface,
            surfaceContainerHigh = cardBackground,
            surfaceContainerHighest = lerp(cardBackground, Color.White, 0.06f)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryUltraLight,
            onPrimaryContainer = onPrimaryContainer,
            inversePrimary = primaryLight,
            secondary = secondaryAccent,
            onSecondary = if (secondaryAccent.luminance() > 0.55f) Color.Black else Color.White,
            secondaryContainer = lerp(surface, secondaryAccent, 0.14f),
            onSecondaryContainer = textPrimary,
            tertiary = primaryLight,
            onTertiary = if (primaryLight.luminance() > 0.55f) Color.Black else Color.White,
            tertiaryContainer = lerp(surface, primaryLight, 0.14f),
            onTertiaryContainer = textPrimary,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = lerp(background, divider, 0.5f),
            onSurfaceVariant = textSecondary,
            surfaceTint = primary,
            inverseSurface = textPrimary,
            inverseOnSurface = surface,
            error = error,
            onError = Color.White,
            errorContainer = errorContainer,
            onErrorContainer = onErrorContainer,
            outline = divider,
            outlineVariant = divider.copy(alpha = 0.6f),
            scrim = Color.Black,
            surfaceBright = surface,
            surfaceDim = lerp(background, divider, 0.4f),
            surfaceContainerLowest = surface,
            surfaceContainerLow = lerp(surface, background, 0.5f),
            surfaceContainer = background,
            surfaceContainerHigh = lerp(background, divider, 0.3f),
            surfaceContainerHighest = lerp(background, divider, 0.6f)
        )
    }
}

val LocalAppTheme = staticCompositionLocalOf { ClassicDarkPalette }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun SmartDialerTheme(
    themeId: String = AppThemeRegistry.DEFAULT_THEME_ID,
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val resolved = rememberResolvedPalette(themeId)
    val palette = animatePalette(resolved)
    val effectiveIsDark = darkTheme ?: resolved.isDark
    val colorScheme = palette.toColorScheme(effectiveIsDark)

    // ---------------------------------------------------------------
    // System bars – one code path that behaves identically on
    // Android 8 (API 26) → Android 15/16 (edge-to-edge enforced).
    // ---------------------------------------------------------------
    val view = LocalView.current
    // Forced-dark screens (in-call UI) use the caller gradient so light skins never
    // paint a white navigation bar under the dark call screen on API 26-28.
    val navScrim = (
        if (darkTheme == true) resolved.callerScreenGradient.normalized3()[2] else resolved.bottomBarBg
    ).toArgb()
    if (!view.isInEditMode) {
        LaunchedEffect(effectiveIsDark, navScrim) {
            val activity = view.context.findActivity() ?: return@LaunchedEffect
            try {
                if (activity is ComponentActivity) {
                    val transparent = android.graphics.Color.TRANSPARENT
                    activity.enableEdgeToEdge(
                        statusBarStyle = if (effectiveIsDark) {
                            SystemBarStyle.dark(transparent)
                        } else {
                            SystemBarStyle.light(transparent, transparent)
                        },
                        // API 26-28: solid bar tinted to the theme; API 29+: transparent gesture bar
                        navigationBarStyle = if (effectiveIsDark) {
                            SystemBarStyle.dark(navScrim)
                        } else {
                            SystemBarStyle.light(navScrim, navScrim)
                        }
                    )
                }
            } catch (t: Throwable) {
                // Never let a cosmetic system-bar call crash the dialer on exotic ROMs.
            }
        }
    }

    CompositionLocalProvider(LocalAppTheme provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
