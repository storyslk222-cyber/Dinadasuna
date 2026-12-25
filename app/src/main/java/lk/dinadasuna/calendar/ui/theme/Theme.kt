package lk.dinadasuna.calendar.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import lk.dinadasuna.calendar.data.model.AccentPreset
import lk.dinadasuna.calendar.data.model.MonthlyThemeCatalog
import lk.dinadasuna.calendar.data.model.ThemeMode
import lk.dinadasuna.calendar.data.model.UserPreferences
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.localization.LocalizationProvider

@Composable
fun DinadasunaTheme(
    preferences: UserPreferences,
    activeMonthNumber: Int,
    content: @Composable () -> Unit
) {
    val isDark = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val monthTheme = MonthlyThemeCatalog.forMonth(activeMonthNumber)
    val targetPrimary = when (preferences.accentPreset) {
        AccentPreset.DYNAMIC_MONTHLY -> Color(if (isDark) monthTheme.accentDarkHex else monthTheme.accentLightHex)
        else -> Color(if (isDark) preferences.accentPreset.darkHex else preferences.accentPreset.lightHex)
    }

    val animatedPrimary by animateColorAsState(
        targetValue = targetPrimary,
        animationSpec = tween(durationMillis = 500),
        label = "dinadasunaPrimaryAccent"
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = animatedPrimary,
            onPrimary = Color(0xFF062017),
            primaryContainer = CeylonEmeraldContainerDark,
            onPrimaryContainer = Color(0xFFD4F5E8),
            secondary = HeritageGoldDark,
            onSecondary = Color(0xFF281D04),
            secondaryContainer = HeritageGoldContainerDark,
            onSecondaryContainer = Color(0xFFFBE6B5),
            tertiary = HolidayIndicatorColors.BankBlueDark,
            background = ObsidianEmeraldBackground,
            onBackground = MoonlightIvory,
            surface = ObsidianEmeraldSurface,
            onSurface = MoonlightIvory,
            surfaceVariant = ObsidianEmeraldVariant,
            onSurfaceVariant = MoonlightIvoryMuted,
            outline = SubtleOutlineDark,
            outlineVariant = Color(0xFF20302A),
            error = HolidayIndicatorColors.PublicRedDark
        )
    } else {
        lightColorScheme(
            primary = animatedPrimary,
            onPrimary = Color.White,
            primaryContainer = CeylonEmeraldContainer,
            onPrimaryContainer = Color(0xFF063224),
            secondary = HeritageGold,
            onSecondary = Color.White,
            secondaryContainer = HeritageGoldContainer,
            onSecondaryContainer = Color(0xFF3E2A04),
            tertiary = HolidayIndicatorColors.BankBlueLight,
            background = WarmIvoryBackground,
            onBackground = ForestInk,
            surface = WarmIvorySurface,
            onSurface = ForestInk,
            surfaceVariant = WarmIvoryVariant,
            onSurfaceVariant = ForestInkMuted,
            outline = SubtleOutlineLight,
            outlineVariant = Color(0xFFEAE2D6),
            error = HolidayIndicatorColors.PublicRedLight
        )
    }

    val strings = LocalizationProvider.getStrings(preferences.language)
    val typography = buildDinadasunaTypography(preferences.language, preferences.fontScale.scale)

    CompositionLocalProvider(LocalStrings provides strings) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
