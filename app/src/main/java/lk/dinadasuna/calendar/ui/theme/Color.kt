package lk.dinadasuna.calendar.ui.theme

import androidx.compose.ui.graphics.Color
import lk.dinadasuna.calendar.data.model.HolidayClassification

// Primary Sri Lankan Luxury Palette: Ceylon Emerald, Warm Ivory, Heritage Gold
val CeylonEmerald = Color(0xFF0B6B4F)
val CeylonEmeraldDark = Color(0xFF4CD09D)
val CeylonEmeraldContainer = Color(0xFFD2F0E4)
val CeylonEmeraldContainerDark = Color(0xFF143D30)

val HeritageGold = Color(0xFFC4922B)
val HeritageGoldDark = Color(0xFFEAC066)
val HeritageGoldContainer = Color(0xFFF9ECCB)
val HeritageGoldContainerDark = Color(0xFF3F3011)

val WarmIvoryBackground = Color(0xFFFAF6EE)
val WarmIvorySurface = Color(0xFFFFFDF8)
val WarmIvoryVariant = Color(0xFFF1EADF)
val ForestInk = Color(0xFF14241E)
val ForestInkMuted = Color(0xFF4F645B)
val SubtleOutlineLight = Color(0xFFDED6C8)

val ObsidianEmeraldBackground = Color(0xFF0D1512)
val ObsidianEmeraldSurface = Color(0xFF14201C)
val ObsidianEmeraldVariant = Color(0xFF1C2C26)
val MoonlightIvory = Color(0xFFF3EFE6)
val MoonlightIvoryMuted = Color(0xFFAABBB4)
val SubtleOutlineDark = Color(0xFF2B3F38)

// Official Holiday Color System (Section 10)
object HolidayIndicatorColors {
    val PublicRedLight = Color(0xFFC62828)
    val PublicRedDark = Color(0xFFFF8A80)

    val PoyaGoldLight = Color(0xFFD4941A)
    val PoyaGoldDark = Color(0xFFF8CE65)

    val BankBlueLight = Color(0xFF1565C0)
    val BankBlueDark = Color(0xFF7CB8FF)

    val MercantilePurpleLight = Color(0xFF7B1FA2)
    val MercantilePurpleDark = Color(0xFFD79BF0)

    val ReligiousTealLight = Color(0xFF00796B)
    val ReligiousTealDark = Color(0xFF64D8CB)

    val TodayEmeraldLight = Color(0xFF0B6B4F)
    val TodayEmeraldDark = Color(0xFF4CD09D)

    fun forClassification(classification: HolidayClassification, isDark: Boolean): Color = when (classification) {
        HolidayClassification.PUBLIC -> if (isDark) PublicRedDark else PublicRedLight
        HolidayClassification.POYA -> if (isDark) PoyaGoldDark else PoyaGoldLight
        HolidayClassification.BANK -> if (isDark) BankBlueDark else BankBlueLight
        HolidayClassification.MERCANTILE -> if (isDark) MercantilePurpleDark else MercantilePurpleLight
        HolidayClassification.NATIONAL -> if (isDark) PublicRedDark else PublicRedLight
        HolidayClassification.HINDU,
        HolidayClassification.MUSLIM,
        HolidayClassification.CHRISTIAN -> if (isDark) ReligiousTealDark else ReligiousTealLight
    }
}

val EventColorSwatches: List<Long> = listOf(
    0xFF0B6B4F, // Emerald
    0xFFC4922B, // Gold
    0xFFC62828, // Crimson
    0xFF1565C0, // Sapphire
    0xFF7B1FA2, // Royal Purple
    0xFFD84374, // Lotus Rose
    0xFF00838F, // Lagoon Teal
    0xFFEF6C00  // Ceylon Cinnamon
)
