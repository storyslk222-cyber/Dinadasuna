package lk.dinadasuna.calendar

import lk.dinadasuna.calendar.data.model.AppLanguage
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MoonPhaseType
import lk.dinadasuna.calendar.data.repository.HolidayRepository
import lk.dinadasuna.calendar.data.repository.LunarRepository
import lk.dinadasuna.calendar.localization.LocalizationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class HolidayAndLunarDatasetTest {

    private fun readAsset(relativePath: String): String {
        val candidates = listOf(
            File("src/main/assets/$relativePath"),
            File("app/src/main/assets/$relativePath")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate asset $relativePath from ${File(".").absolutePath}")
        return file.readText()
    }

    @Test
    fun verified2027HolidayDatasetMatchesOfficialGazetteAndCbsl() {
        val raw = readAsset("data/sri_lanka_holidays.json")
        val (meta, allHolidays) = HolidayRepository.parseHolidayDataset(raw)

        assertTrue(2026 in meta.verifiedYears)
        assertTrue(2027 in meta.verifiedYears)
        assertFalse(2028 in meta.verifiedYears) // Never fabricate future unverified years

        val h2027 = allHolidays.filter { it.date.year == 2027 }
        assertEquals(25, h2027.size)
        assertEquals(12, h2027.count { it.isPoya })
        assertEquals(8, h2027.count { it.isMercantile })

        // Verify key official 2027 dates from CBSL & Gazette Extraordinary No. 2493/05
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 1, 15) && it.nameEn.contains("Thai Pongal") })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 1, 22) && it.poyaKey == "DURUTHU" })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 2, 4) && it.nameEn.contains("Independence") })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 3, 6) && it.nameEn.contains("Mahasivarathri") })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 4, 14) && it.nameEn.contains("New Year") })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 5, 19) && it.poyaKey == "VESAK" })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 6, 18) && it.poyaKey == "POSON" })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 10, 28) && it.nameEn.contains("Deepawali") })
        assertTrue(h2027.any { it.date == LocalDate.of(2027, 12, 25) && it.nameEn.contains("Christmas") })

        // Verify 2026 includes official Adhi Poson Poya and multiple holidays on May 1, 2026
        val h2026 = allHolidays.filter { it.date.year == 2026 }
        assertEquals(26, h2026.size)
        assertEquals(13, h2026.count { it.isPoya })
        assertTrue(h2026.any { it.date == LocalDate.of(2026, 5, 30) && it.isAdditionalPoya })
        assertEquals(2, h2026.count { it.date == LocalDate.of(2026, 5, 1) })

        // Every holiday has non-blank Sinhala, English, and Tamil names & descriptions
        allHolidays.forEach { h ->
            assertTrue(h.nameSi.isNotBlank())
            assertTrue(h.nameEn.isNotBlank())
            assertTrue(h.nameTa.isNotBlank())
            assertTrue(h.descriptionSi.isNotBlank())
            assertTrue(h.descriptionEn.isNotBlank())
            assertTrue(h.descriptionTa.isNotBlank())
            assertTrue(HolidayClassification.PUBLIC in h.classifications)
        }
    }

    @Test
    fun verifiedLunarPhasesCoverAllFourPrimaryPhasesInSlst() {
        val raw = readAsset("data/sri_lanka_lunar_phases.json")
        val (meta, phases) = LunarRepository.parseLunarDataset(raw)

        assertEquals("Asia/Colombo", meta.timeZone)
        assertEquals("+05:30", meta.utcOffset)

        val phases2027 = phases.filter { it.date.year == 2027 }
        assertTrue(phases2027.count { it.phase == MoonPhaseType.FULL_MOON } == 12)
        assertTrue(phases2027.count { it.phase == MoonPhaseType.NEW_MOON } >= 12)
        assertTrue(phases2027.count { it.phase == MoonPhaseType.FIRST_QUARTER } == 12)
        assertTrue(phases2027.count { it.phase == MoonPhaseType.LAST_QUARTER } == 12)

        // Spot-check USNO UTC+5:30 conversions
        assertTrue(phases2027.any {
            it.date == LocalDate.of(2027, 1, 22) && it.timeSlst == "17:47" && it.phase == MoonPhaseType.FULL_MOON
        })
        assertTrue(phases2027.any {
            it.date == LocalDate.of(2027, 1, 8) && it.timeSlst == "01:54" && it.phase == MoonPhaseType.NEW_MOON
        })
    }

    @Test
    fun sinhalaNavigationLabelsMatchSpecification() {
        val si = LocalizationProvider.getStrings(AppLanguage.SINHALA)
        assertEquals("දිනදසුන", si.navCalendar)
        assertEquals("සිදුවීම්", si.navEvents)
        assertEquals("නිවාඩු දින", si.navHolidays)
        assertEquals("සිහි කැඳවීම්", si.navReminders)
        assertEquals("සැකසුම්", si.navSettings)

        // Verify all 12 months exist across all 3 languages
        AppLanguage.entries.forEach { lang ->
            val s = LocalizationProvider.getStrings(lang)
            for (m in 1..12) {
                assertTrue(s.monthName(m).isNotBlank())
            }
        }
    }
}
