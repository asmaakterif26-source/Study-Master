package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.StudentZone

val FredokaFamily = FontFamily(Font(R.font.fredoka, FontWeight.Normal))
val PlusJakartaFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val HindSiliguriFamily = FontFamily(Font(R.font.hind_siliguri, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

data class ZoneVisualTokens(
    val zone: StudentZone,
    val isDark: Boolean,
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val accentGlow: Color,
    val secondaryAccent: Color,
    val canvasGradientStart: Color,
    val canvasGradientMid: Color,
    val canvasGradientEnd: Color,
    val glassSurface: Color,
    val cardGradientTop: Color,
    val cardGradientBottom: Color,
    val glassBorder: Color,
    val dockSurface: Color,
    val cardCornerRadius: Dp,
    val isPlayful: Boolean,
    val isGlassmorphic: Boolean
)

val LocalZoneTokens = staticCompositionLocalOf {
    ZoneVisualTokens(
        zone = StudentZone.JUNIOR,
        isDark = false,
        heroGradientStart = Color(0xFF1E1B4B),
        heroGradientEnd = Color(0xFF0891B2),
        accentGlow = Color(0xFF22D3EE),
        secondaryAccent = Color(0xFF818CF8),
        canvasGradientStart = Color(0xFFEEF2FF),
        canvasGradientMid = Color(0xFFF3F0FF),
        canvasGradientEnd = Color(0xFFECFEFF),
        glassSurface = Color(0xEBF8FAFF),
        cardGradientTop = Color(0xF5FFFFFF),
        cardGradientBottom = Color(0xDCEEF2FF),
        glassBorder = Color(0x664F46E5),
        dockSurface = Color(0xF0FFFFFF),
        cardCornerRadius = 20.dp,
        isPlayful = false,
        isGlassmorphic = true
    )
}

// --- ZONE 1: KIDS ZONE (Class 1–5) — Reference 1: Colorful 3D Pastel Purple, Pink, Cyan & Sunny Yellow ---
private val KidsLightScheme = lightColorScheme(
    primary = Color(0xFF8B5CF6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3E8FF),
    onPrimaryContainer = Color(0xFF3B0764),
    secondary = Color(0xFFEC4899),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF6B0F3A),
    tertiary = Color(0xFF06B6D4),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF083344),
    background = Color(0xFFF9F3FF),
    onBackground = Color(0xFF221542),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF221542),
    surfaceVariant = Color(0xFFFFF4CC),
    onSurfaceVariant = Color(0xFF534175),
    outline = Color(0xFFDDC6FA)
)

private val KidsDarkScheme = darkColorScheme(
    primary = Color(0xFFC084FC),
    onPrimary = Color(0xFF2E0854),
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFF3E8FF),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF4D0B2B),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = Color(0xFF22D3EE),
    onTertiary = Color(0xFF00323D),
    tertiaryContainer = Color(0xFF155E75),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = Color(0xFF191233),
    onBackground = Color(0xFFFAF5FF),
    surface = Color(0xFF251C4A),
    onSurface = Color(0xFFFAF5FF),
    surfaceVariant = Color(0xFF332663),
    onSurfaceVariant = Color(0xFFDDD2F7),
    outline = Color(0xFF614EA3)
)

// --- ZONE 2: JUNIOR ZONE (Class 6–8) — Mature Indigo/Navy with Purple & Cyan Glassmorphism ---
private val JuniorLightScheme = lightColorScheme(
    primary = Color(0xFF3730A3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0891B2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF083344),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF2E1065),
    background = Color(0xFFEEF2FC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F8),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFC0CCFA)
)

private val JuniorDarkScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF131542),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF22D3EE),
    onSecondary = Color(0xFF00323D),
    secondaryContainer = Color(0xFF155E75),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = Color(0xFFA78BFA),
    onTertiary = Color(0xFF240A59),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = Color(0xFF080D21),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111938),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1D2852),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF3B4A85)
)

// --- ZONE 3: SENIOR ZONE (Class 9–10) — Reference 3: Deep Obsidian Navy, Brushed Gold & Electric Blue ---
private val SeniorDarkScheme = darkColorScheme(
    primary = Color(0xFFE5B94E),
    onPrimary = Color(0xFF1A1200),
    primaryContainer = Color(0xFF3B2D0B),
    onPrimaryContainer = Color(0xFFFFF0C2),
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF071B3B),
    secondaryContainer = Color(0xFF172C59),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFF818CF8),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF272663),
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = Color(0xFF050914),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0D1529),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF172342),
    onSurfaceVariant = Color(0xFF9FB0CC),
    outline = Color(0xFF33436E)
)

private val SeniorLightScheme = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0F1F4D),
    secondary = Color(0xFFB48619),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF452D00),
    tertiary = Color(0xFF4338CA),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE0E7FF),
    onTertiaryContainer = Color(0xFF1E1B4B),
    background = Color(0xFFF1F5FB),
    onBackground = Color(0xFF0B1224),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1224),
    surfaceVariant = Color(0xFFE4ECF8),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFC6D2E8)
)

// --- ZONE 4: ADVANCED ZONE — Reference 2: Modern Pearl-Lavender / Deep Studio Violet & Emerald ---
private val AdvancedDarkScheme = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1A0647),
    primaryContainer = Color(0xFF331B70),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF002B1C),
    secondaryContainer = Color(0xFF0B4632),
    onSecondaryContainer = Color(0xFFC6FBE5),
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF00263A),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = Color(0xFF070917),
    onBackground = Color(0xFFF5F3FF),
    surface = Color(0xFF11152B),
    onSurface = Color(0xFFF5F3FF),
    surfaceVariant = Color(0xFF1B2142),
    onSurfaceVariant = Color(0xFFACB3CE),
    outline = Color(0xFF39416E)
)

private val AdvancedLightScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = Color(0xFF0D9488),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF042F2E),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = Color(0xFFF3F0FF),
    onBackground = Color(0xFF11132A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF11132A),
    surfaceVariant = Color(0xFFEAE6FA),
    onSurfaceVariant = Color(0xFF4B556B),
    outline = Color(0xFFD2C7F7)
)

private fun buildTypography(zone: StudentZone, language: AppLanguage): Typography {
    val displayFont = when {
        language == AppLanguage.BANGLA -> HindSiliguriFamily
        zone == StudentZone.KIDS -> FredokaFamily
        zone == StudentZone.SENIOR || zone == StudentZone.ADVANCED -> SpaceGroteskFamily
        else -> PlusJakartaFamily
    }
    val bodyFont = if (language == AppLanguage.BANGLA) HindSiliguriFamily else PlusJakartaFamily

    return Typography(
        displayLarge = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
        displayMedium = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp),
        headlineLarge = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
        headlineMedium = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
        headlineSmall = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
        titleLarge = TextStyle(fontFamily = displayFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
        titleMedium = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp),
        titleSmall = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
        bodyLarge = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
        labelSmall = TextStyle(fontFamily = bodyFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
    )
}

private fun buildShapes(zone: StudentZone): Shapes = when (zone) {
    StudentZone.KIDS -> Shapes(
        small = RoundedCornerShape(18.dp),
        medium = RoundedCornerShape(26.dp),
        large = RoundedCornerShape(32.dp),
        extraLarge = RoundedCornerShape(36.dp)
    )
    StudentZone.JUNIOR -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp)
    )
    StudentZone.SENIOR -> Shapes(
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(14.dp),
        large = RoundedCornerShape(18.dp),
        extraLarge = RoundedCornerShape(22.dp)
    )
    StudentZone.ADVANCED -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(22.dp),
        extraLarge = RoundedCornerShape(26.dp)
    )
}

private fun buildZoneTokens(zone: StudentZone, darkTheme: Boolean): ZoneVisualTokens = when (zone) {
    StudentZone.KIDS -> ZoneVisualTokens(
        zone = zone,
        isDark = darkTheme,
        heroGradientStart = Color(0xFF9333EA),
        heroGradientEnd = Color(0xFFEC4899),
        accentGlow = Color(0xFFFACC15),
        secondaryAccent = Color(0xFF22D3EE),
        canvasGradientStart = if (darkTheme) Color(0xFF1A1138) else Color(0xFFF4E9FF),
        canvasGradientMid = if (darkTheme) Color(0xFF26174F) else Color(0xFFFFEEF8),
        canvasGradientEnd = if (darkTheme) Color(0xFF151E42) else Color(0xFFE8FBFF),
        glassSurface = if (darkTheme) Color(0xF02B1F54) else Color(0xFAFFFFFF),
        cardGradientTop = if (darkTheme) Color(0xF5342566) else Color(0xFFFFFFFF),
        cardGradientBottom = if (darkTheme) Color(0xEB231847) else Color(0xF7FAF4FF),
        glassBorder = if (darkTheme) Color(0x88F472B6) else Color(0x66A855F7),
        dockSurface = if (darkTheme) Color(0xF5251A4B) else Color(0xFAFFFFFF),
        cardCornerRadius = 28.dp,
        isPlayful = true,
        isGlassmorphic = false
    )
    StudentZone.JUNIOR -> ZoneVisualTokens(
        zone = zone,
        isDark = darkTheme,
        heroGradientStart = Color(0xFF1E1B4B),
        heroGradientEnd = Color(0xFF0891B2),
        accentGlow = Color(0xFF22D3EE),
        secondaryAccent = Color(0xFF818CF8),
        canvasGradientStart = if (darkTheme) Color(0xFF070C20) else Color(0xFFE9EEFF),
        canvasGradientMid = if (darkTheme) Color(0xFF0F183D) else Color(0xFFF2EEFF),
        canvasGradientEnd = if (darkTheme) Color(0xFF0A1D3B) else Color(0xFFE6FAFF),
        glassSurface = if (darkTheme) Color(0xD9131C3E) else Color(0xE8FFFFFF),
        cardGradientTop = if (darkTheme) Color(0xE61A2552) else Color(0xF5FFFFFF),
        cardGradientBottom = if (darkTheme) Color(0xD6101736) else Color(0xDCF1F5FF),
        glassBorder = if (darkTheme) Color(0x6622D3EE) else Color(0x554338CA),
        dockSurface = if (darkTheme) Color(0xEE101736) else Color(0xF2FFFFFF),
        cardCornerRadius = 20.dp,
        isPlayful = false,
        isGlassmorphic = true
    )
    StudentZone.SENIOR -> ZoneVisualTokens(
        zone = zone,
        isDark = darkTheme,
        heroGradientStart = Color(0xFF070D1F),
        heroGradientEnd = Color(0xFF1D2B5E),
        accentGlow = Color(0xFFE5B94E),
        secondaryAccent = Color(0xFF60A5FA),
        canvasGradientStart = if (darkTheme) Color(0xFF040712) else Color(0xFFEEF3FB),
        canvasGradientMid = if (darkTheme) Color(0xFF0B132B) else Color(0xFFF7F5EE),
        canvasGradientEnd = if (darkTheme) Color(0xFF0E1A3D) else Color(0xFFE8EFFA),
        glassSurface = if (darkTheme) Color(0xE60F1830) else Color(0xF5FFFFFF),
        cardGradientTop = if (darkTheme) Color(0xEE152142) else Color(0xFAFFFFFF),
        cardGradientBottom = if (darkTheme) Color(0xDE0B1226) else Color(0xEBF3F6FC),
        glassBorder = if (darkTheme) Color(0x80E5B94E) else Color(0x551E3A8A),
        dockSurface = if (darkTheme) Color(0xF20B1224) else Color(0xF5FFFFFF),
        cardCornerRadius = 14.dp,
        isPlayful = false,
        isGlassmorphic = true
    )
    StudentZone.ADVANCED -> ZoneVisualTokens(
        zone = zone,
        isDark = darkTheme,
        heroGradientStart = Color(0xFF3B0764),
        heroGradientEnd = Color(0xFF6D28D9),
        accentGlow = Color(0xFFA78BFA),
        secondaryAccent = Color(0xFF34D399),
        canvasGradientStart = if (darkTheme) Color(0xFF070818) else Color(0xFFEDE7FF),
        canvasGradientMid = if (darkTheme) Color(0xFF120F2E) else Color(0xFFF9F7FF),
        canvasGradientEnd = if (darkTheme) Color(0xFF0B182E) else Color(0xFFEAFBF7),
        glassSurface = if (darkTheme) Color(0xE0131833) else Color(0xECFFFFFF),
        cardGradientTop = if (darkTheme) Color(0xEB1A2042) else Color(0xF7FFFFFF),
        cardGradientBottom = if (darkTheme) Color(0xD90E1329) else Color(0xE0F4F0FF),
        glassBorder = if (darkTheme) Color(0x66A78BFA) else Color(0x557C3AED),
        dockSurface = if (darkTheme) Color(0xF010142B) else Color(0xF5FFFFFF),
        cardCornerRadius = 18.dp,
        isPlayful = false,
        isGlassmorphic = true
    )
}

@Composable
fun StudyMasterTheme(
    zone: StudentZone = StudentZone.JUNIOR,
    darkTheme: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val colorScheme = when (zone) {
        StudentZone.KIDS -> if (darkTheme) KidsDarkScheme else KidsLightScheme
        StudentZone.JUNIOR -> if (darkTheme) JuniorDarkScheme else JuniorLightScheme
        StudentZone.SENIOR -> if (darkTheme) SeniorDarkScheme else SeniorLightScheme
        StudentZone.ADVANCED -> if (darkTheme) AdvancedDarkScheme else AdvancedLightScheme
    }
    val zoneTokens = buildZoneTokens(zone, darkTheme)

    CompositionLocalProvider(LocalZoneTokens provides zoneTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(zone, language),
            shapes = buildShapes(zone),
            content = content
        )
    }
}
