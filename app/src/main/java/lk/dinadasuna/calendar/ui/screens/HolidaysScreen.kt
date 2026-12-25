package lk.dinadasuna.calendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MoonPhaseType
import lk.dinadasuna.calendar.data.model.SriLankanHoliday
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.DinadasunaUiState
import lk.dinadasuna.calendar.ui.components.HolidayClassificationsRow
import lk.dinadasuna.calendar.ui.components.MoonPhaseIcon
import lk.dinadasuna.calendar.ui.components.isAppInDarkTheme
import lk.dinadasuna.calendar.ui.theme.HolidayIndicatorColors
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HolidaysScreen(
    uiState: DinadasunaUiState,
    onOpenHolidayOnCalendar: (LocalDate) -> Unit
) {
    val strings = LocalStrings.current
    val isDark = isAppInDarkTheme(uiState.preferences.themeMode)
    val verifiedYears = remember(uiState.holidayMetadata) {
        (uiState.holidayMetadata?.verifiedYears ?: setOf(2026, 2027)).sorted()
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=All, 1=Poya & Lunar, 2=Upcoming
    var selectedYear by remember { mutableIntStateOf(if (2027 in verifiedYears) 2027 else verifiedYears.last()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<HolidayClassification?>(null) }

    val holidaysForSelectedYear = remember(uiState.allHolidays, selectedYear, searchQuery, selectedFilter) {
        val q = searchQuery.trim().lowercase()
        uiState.allHolidays.filter { h ->
            h.date.year == selectedYear &&
                (selectedFilter == null || selectedFilter in h.classifications) &&
                (q.isEmpty() ||
                    h.nameSi.lowercase().contains(q) ||
                    h.nameEn.lowercase().contains(q) ||
                    h.nameTa.lowercase().contains(q))
        }
    }

    val poyaForYear = remember(uiState.allHolidays, selectedYear) {
        uiState.allHolidays.filter { it.date.year == selectedYear && it.isPoya }
    }

    val lunarForYear = remember(uiState.lunarPhases, selectedYear) {
        uiState.lunarPhases.filter { it.date.year == selectedYear }
    }

    val upcomingList = remember(uiState.allHolidays, uiState.today) {
        uiState.allHolidays.filter { !it.date.isBefore(uiState.today) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header + Verified Year selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.navHolidays,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = strings.verifiedDataBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (selectedTab != 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    verifiedYears.forEach { yr ->
                        val active = yr == selectedYear
                        Surface(
                            onClick = { selectedYear = yr },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = yr.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Segmented Tabs
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            val tabTitles = listOf(strings.tabAllHolidays, strings.tabPoyaLunar, strings.tabUpcoming)
            Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tabTitles.forEachIndexed { idx, label ->
                    val active = idx == selectedTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedTab = idx },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedTab) {
            0 -> {
                // Search & Category filter row
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchHolidaysHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
                            label = { Text(strings.allCategories) }
                        )
                    }
                    items(HolidayClassification.entries) { classification ->
                        FilterChip(
                            selected = selectedFilter == classification,
                            onClick = {
                                selectedFilter = if (selectedFilter == classification) null else classification
                            },
                            label = { Text(strings.classificationLabel(classification)) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                val grouped = remember(holidaysForSelectedYear) {
                    holidaysForSelectedYear.groupBy { it.date.monthValue }
                }

                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (holidaysForSelectedYear.isEmpty()) {
                        item {
                            Text(
                                text = strings.noHolidaysMatch,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        grouped.forEach { (monthNum, monthHolidays) ->
                            item(key = "month_hdr_$monthNum") {
                                Text(
                                    text = "${strings.monthName(monthNum)} $selectedYear",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                                )
                            }
                            items(monthHolidays, key = { it.id }) { holiday ->
                                HolidayCardItem(
                                    holiday = holiday,
                                    today = uiState.today,
                                    isDark = isDark,
                                    onOpenOnCalendar = { onOpenHolidayOnCalendar(holiday.date) }
                                )
                            }
                        }
                    }

                    item(key = "sources_footer") {
                        OfficialSourcesCard(uiState = uiState)
                    }
                }
            }

            1 -> {
                // Dedicated Poya Calendar + Verified SLST Moon Phases
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "poya_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${strings.poyaCalendarTitle} ($selectedYear)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) HolidayIndicatorColors.PoyaGoldDark
                                else HolidayIndicatorColors.PoyaGoldLight
                            )
                            Text(
                                text = strings.slstTimeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(poyaForYear, key = { it.id }) { poya ->
                        HolidayCardItem(
                            holiday = poya,
                            today = uiState.today,
                            isDark = isDark,
                            onOpenOnCalendar = { onOpenHolidayOnCalendar(poya.date) }
                        )
                    }

                    item(key = "moon_phases_header") {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${strings.moonPhasesTitle} ($selectedYear)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    items(lunarForYear, key = { "${it.date}_${it.phase}" }) { phase ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenHolidayOnCalendar(phase.date) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MoonPhaseIcon(
                                    phase = phase.phase,
                                    size = 22.dp,
                                    goldColor = if (isDark) HolidayIndicatorColors.PoyaGoldDark
                                    else HolidayIndicatorColors.PoyaGoldLight
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.moonPhaseLabel(phase.phase),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${strings.formatDateFull(phase.date)} • ${phase.timeSlst} SLST",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    phase.note?.let { note ->
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "lunar_sources") {
                        OfficialSourcesCard(uiState = uiState)
                    }
                }
            }

            else -> {
                // Upcoming Holidays across verified years
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(upcomingList, key = { it.id }) { holiday ->
                        HolidayCardItem(
                            holiday = holiday,
                            today = uiState.today,
                            isDark = isDark,
                            showCountdown = true,
                            onOpenOnCalendar = { onOpenHolidayOnCalendar(holiday.date) }
                        )
                    }
                    item(key = "upcoming_sources") {
                        OfficialSourcesCard(uiState = uiState)
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayCardItem(
    holiday: SriLankanHoliday,
    today: LocalDate,
    isDark: Boolean,
    showCountdown: Boolean = false,
    onOpenOnCalendar: () -> Unit
) {
    val strings = LocalStrings.current
    val poyaGold = if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
    val publicRed = if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
    val accent = if (holiday.isPoya) poyaGold else publicRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenOnCalendar),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = holiday.date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = strings.monthName(holiday.date.monthValue).take(4),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = holiday.localizedName(strings.language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.formatDateFull(holiday.date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (holiday.isPoya) {
                    MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 20.dp, goldColor = poyaGold)
                }
            }

            if (holiday.isAdditionalPoya) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = strings.additionalPoyaTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            HolidayClassificationsRow(
                classifications = holiday.classifications,
                isDark = isDark
            )

            Text(
                text = holiday.localizedDescription(strings.language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showCountdown) {
                    val diff = ChronoUnit.DAYS.between(today, holiday.date)
                    val countdown = when (diff) {
                        0L -> strings.todayTag
                        1L -> strings.tomorrowTag
                        else -> strings.inDays(diff)
                    }
                    Text(
                        text = countdown,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                TextButton(
                    onClick = onOpenOnCalendar,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(strings.viewOnCalendar, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun OfficialSourcesCard(uiState: DinadasunaUiState) {
    val strings = LocalStrings.current
    val meta = uiState.holidayMetadata ?: return

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = strings.officialSourcesTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = meta.localizedNotes(strings.language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            meta.sources.forEach { src ->
                Text(
                    text = "• ${src.name}\n  ${src.url}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            uiState.lunarMetadata?.sources?.forEach { lSrc ->
                Text(
                    text = "• $lSrc",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${strings.datasetVersionLabel}: ${meta.datasetVersion} • ${strings.lastUpdatedLabel}: ${meta.lastUpdated}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
