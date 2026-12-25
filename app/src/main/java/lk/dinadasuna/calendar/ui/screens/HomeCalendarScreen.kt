package lk.dinadasuna.calendar.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import lk.dinadasuna.calendar.data.model.CalendarEventEntity
import lk.dinadasuna.calendar.data.model.CalendarViewMode
import lk.dinadasuna.calendar.data.model.EventOccurrence
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MonthlyThemeCatalog
import lk.dinadasuna.calendar.data.model.MoonPhaseType
import lk.dinadasuna.calendar.data.model.SriLankanHoliday
import lk.dinadasuna.calendar.domain.CalendarEngine
import lk.dinadasuna.calendar.domain.RecurrenceEngine
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.DinadasunaUiState
import lk.dinadasuna.calendar.ui.components.HolidayClassificationsRow
import lk.dinadasuna.calendar.ui.components.MonthYearPickerDialog
import lk.dinadasuna.calendar.ui.components.MoonPhaseIcon
import lk.dinadasuna.calendar.ui.components.formatTimeMinutes
import lk.dinadasuna.calendar.ui.components.isAppInDarkTheme
import lk.dinadasuna.calendar.ui.theme.HolidayIndicatorColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private const val BASE_YEAR = 1970
private const val TOTAL_MONTH_PAGES = 131 * 12 // 1970..2100

private fun yearMonthToPage(ym: YearMonth): Int =
    ((ym.year - BASE_YEAR) * 12 + (ym.monthValue - 1)).coerceIn(0, TOTAL_MONTH_PAGES - 1)

private fun pageToYearMonth(page: Int): YearMonth {
    val year = BASE_YEAR + page / 12
    val month = (page % 12) + 1
    return YearMonth.of(year, month)
}

@Composable
fun HomeCalendarScreen(
    uiState: DinadasunaUiState,
    onSelectDate: (LocalDate) -> Unit,
    onMonthChanged: (YearMonth) -> Unit,
    onJumpToToday: () -> Unit,
    onChangeViewMode: (CalendarViewMode) -> Unit,
    onAddEventForDate: (LocalDate) -> Unit,
    onEditEvent: (CalendarEventEntity) -> Unit,
    onOpenHolidayDate: (LocalDate) -> Unit
) {
    val strings = LocalStrings.current
    val isDark = isAppInDarkTheme(uiState.preferences.themeMode)
    val scope = rememberCoroutineScope()
    var showMonthYearPicker by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = yearMonthToPage(uiState.currentMonth),
        pageCount = { TOTAL_MONTH_PAGES }
    )

    // Synchronize pager -> ViewModel on user swipe
    LaunchedEffect(pagerState.currentPage) {
        val pageYm = pageToYearMonth(pagerState.currentPage)
        if (pageYm != uiState.currentMonth) {
            onMonthChanged(pageYm)
        }
    }

    // Synchronize ViewModel -> pager on programmatic month jump (e.g., Today, Holiday click, Picker)
    LaunchedEffect(uiState.currentMonth) {
        val target = yearMonthToPage(uiState.currentMonth)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialMonth = uiState.currentMonth,
            onDismiss = { showMonthYearPicker = false },
            onSelect = { ym ->
                onMonthChanged(ym)
                val targetDay = uiState.selectedDate.dayOfMonth.coerceAtMost(ym.lengthOfMonth())
                onSelectDate(ym.atDay(targetDay))
            }
        )
    }

    val monthTheme = MonthlyThemeCatalog.forMonth(uiState.currentMonth.monthValue)
    val selectedHolidays = uiState.filteredHolidaysForDate(uiState.selectedDate)
    val selectedPhases = uiState.phasesForDate(uiState.selectedDate)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        // 1. Dynamic Monthly Photographic Hero Banner (or Minimalist Header when toggled off)
        item(key = "hero_banner") {
            MonthlyHeroBanner(
                currentMonth = uiState.currentMonth,
                today = uiState.today,
                showPhotos = uiState.preferences.showMonthlyPhotos,
                monthTheme = monthTheme,
                onOpenPicker = { showMonthYearPicker = true },
                onJumpToToday = onJumpToToday,
                onPrevMonth = {
                    val prev = uiState.currentMonth.minusMonths(1)
                    scope.launch { pagerState.animateScrollToPage(yearMonthToPage(prev)) }
                },
                onNextMonth = {
                    val next = uiState.currentMonth.plusMonths(1)
                    scope.launch { pagerState.animateScrollToPage(yearMonthToPage(next)) }
                }
            )
        }

        // 2. View Mode Switcher (Monthly | Weekly | Daily | Annual)
        item(key = "view_mode_switcher") {
            ViewModeSelectorRow(
                activeMode = uiState.viewMode,
                onSelect = onChangeViewMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // 3. Primary Calendar View
        item(key = "primary_calendar") {
            when (uiState.viewMode) {
                CalendarViewMode.MONTHLY -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                            WeekdayHeaderRow(
                                firstDayOfWeek = uiState.preferences.firstDayOfWeek,
                                isDark = isDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                val pageYm = pageToYearMonth(page)
                                MonthGridContent(
                                    yearMonth = pageYm,
                                    uiState = uiState,
                                    isDark = isDark,
                                    onSelectDate = onSelectDate
                                )
                            }
                        }
                    }
                }

                CalendarViewMode.WEEKLY -> {
                    WeeklyCalendarSection(
                        uiState = uiState,
                        isDark = isDark,
                        onSelectDate = onSelectDate
                    )
                }

                CalendarViewMode.DAILY -> {
                    DailyAgendaBanner(
                        date = uiState.selectedDate,
                        onPrevDay = { onSelectDate(uiState.selectedDate.minusDays(1)) },
                        onNextDay = { onSelectDate(uiState.selectedDate.plusDays(1)) }
                    )
                }

                CalendarViewMode.ANNUAL -> {
                    AnnualOverviewSection(
                        year = uiState.currentMonth.year,
                        uiState = uiState,
                        isDark = isDark,
                        onPrevYear = { onMonthChanged(YearMonth.of((uiState.currentMonth.year - 1).coerceAtLeast(1970), 1)) },
                        onNextYear = { onMonthChanged(YearMonth.of((uiState.currentMonth.year + 1).coerceAtMost(2100), 1)) },
                        onSelectMonth = { ym ->
                            onMonthChanged(ym)
                            onSelectDate(ym.atDay(1))
                            onChangeViewMode(CalendarViewMode.MONTHLY)
                        }
                    )
                }
            }
        }

        // Unverified Year Notice (Never fabricate holiday dates!)
        if (!uiState.isYearVerified(uiState.currentMonth.year)) {
            item(key = "unverified_notice") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = strings.unverifiedYearNotice(uiState.currentMonth.year),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 4. Selected Date Detail Card (Holidays, Moon Phases & Personal Events)
        item(key = "selected_date_card") {
            Spacer(modifier = Modifier.height(14.dp))
            SelectedDateDetailCard(
                selectedDate = uiState.selectedDate,
                holidays = selectedHolidays,
                moonPhases = selectedPhases,
                events = uiState.selectedDateEvents,
                isDark = isDark,
                onAddEvent = { onAddEventForDate(uiState.selectedDate) },
                onEditEvent = onEditEvent
            )
        }

        // 5. Next Poya Day & Next Public Holiday Spotlight Cards
        item(key = "sri_lanka_spotlight") {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpotlightHolidayCard(
                    header = strings.nextPoyaTitle,
                    holiday = uiState.nextPoya,
                    today = uiState.today,
                    isPoya = true,
                    isDark = isDark,
                    onClick = { uiState.nextPoya?.let { onOpenHolidayDate(it.date) } },
                    modifier = Modifier.weight(1f)
                )
                SpotlightHolidayCard(
                    header = strings.nextHolidayTitle,
                    holiday = uiState.nextPublicHoliday,
                    today = uiState.today,
                    isPoya = false,
                    isDark = isDark,
                    onClick = { uiState.nextPublicHoliday?.let { onOpenHolidayDate(it.date) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Today's Personal Events & Upcoming Reminders Summary
        item(key = "today_and_upcoming_section") {
            Spacer(modifier = Modifier.height(12.dp))
            TodayAndUpcomingSummaryCard(
                todaysEvents = uiState.todaysEvents,
                upcomingEvents = uiState.upcomingEvents.filter { it.occurrenceDate != uiState.today }.take(4),
                onAddEvent = { onAddEventForDate(uiState.today) },
                onEditEvent = onEditEvent
            )
        }
    }
}

@Composable
private fun MonthlyHeroBanner(
    currentMonth: YearMonth,
    today: LocalDate,
    showPhotos: Boolean,
    monthTheme: lk.dinadasuna.calendar.data.model.MonthlyThemeInfo,
    onOpenPicker: () -> Unit,
    onJumpToToday: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val strings = LocalStrings.current
    val bgColor = MaterialTheme.colorScheme.background

    if (showPhotos) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            Crossfade(
                targetState = monthTheme.photoRes,
                animationSpec = tween(durationMillis = 600),
                label = "monthlyPhotoCrossfade"
            ) { photoRes ->
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = monthTheme.localizedTitle(strings.language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Soft top vignette for status bar readability + smooth bottom gradient fading into calendar background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.45f),
                                0.35f to Color.Transparent,
                                0.72f to Color(monthTheme.tintScrimHex).copy(alpha = 0.55f),
                                1.0f to bgColor
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row: Brand & Today jump pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = strings.formatDateShort(today),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    Surface(
                        onClick = onJumpToToday,
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.38f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = strings.today,
                                tint = Color(0xFFF6D57A),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.today,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Bottom row: Month/Year Selector + Scenic Caption + Prev/Next chevrons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenPicker)
                            .padding(vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${strings.monthName(currentMonth.monthValue)} ${currentMonth.year}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = strings.jumpToMonthYear,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = monthTheme.localizedLocation(strings.language),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF6E7C1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            onClick = onPrevMonth,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.35f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(7.dp).size(20.dp)
                            )
                        }
                        Surface(
                            onClick = onNextMonth,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.35f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(7.dp).size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Simple clean non-photographic header when user disables monthly photographs
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.appName} • ${strings.formatDateShort(today)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onJumpToToday) {
                        Text(strings.today, fontWeight = FontWeight.Bold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenPicker)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.monthName(currentMonth.monthValue)} ${currentMonth.year}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null)
                    }
                    Row {
                        IconButton(onClick = onPrevMonth) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                        }
                        IconButton(onClick = onNextMonth) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewModeSelectorRow(
    activeMode: CalendarViewMode,
    onSelect: (CalendarViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarViewMode.entries.forEach { mode ->
                val selected = mode == activeMode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(mode) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                ) {
                    Text(
                        text = strings.calendarViewLabel(mode),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekdayHeaderRow(
    firstDayOfWeek: lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption,
    isDark: Boolean
) {
    val strings = LocalStrings.current
    val days = CalendarEngine.orderedDaysOfWeek(firstDayOfWeek)
    Row(modifier = Modifier.fillMaxWidth()) {
        days.forEach { dow ->
            val isSunday = dow == DayOfWeek.SUNDAY
            Text(
                text = strings.shortDayOfWeek(dow),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isSunday) {
                    if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
                } else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthGridContent(
    yearMonth: YearMonth,
    uiState: DinadasunaUiState,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    val cells = remember(yearMonth, uiState.preferences.firstDayOfWeek, uiState.today) {
        CalendarEngine.buildMonthGrid(yearMonth, uiState.preferences.firstDayOfWeek, uiState.today)
    }

    val rangeStart = cells.first().date
    val rangeEnd = cells.last().date

    val eventsByDate = remember(uiState.allEvents, rangeStart, rangeEnd) {
        RecurrenceEngine.expandEventsInRange(uiState.allEvents, rangeStart, rangeEnd)
            .groupBy { it.occurrenceDate }
    }

    val holidaysByDate = remember(uiState.allHolidays, uiState.preferences.visibleHolidayCategories, rangeStart, rangeEnd) {
        uiState.allHolidays
            .filter { !it.date.isBefore(rangeStart) && !it.date.isAfter(rangeEnd) }
            .filter { h -> h.classifications.any { it in uiState.preferences.visibleHolidayCategories } }
            .groupBy { it.date }
    }

    val todayEmerald = if (isDark) HolidayIndicatorColors.TodayEmeraldDark else HolidayIndicatorColors.TodayEmeraldLight
    val poyaGold = if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
    val publicRed = if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
    val bankBlue = if (isDark) HolidayIndicatorColors.BankBlueDark else HolidayIndicatorColors.BankBlueLight
    val mercPurple = if (isDark) HolidayIndicatorColors.MercantilePurpleDark else HolidayIndicatorColors.MercantilePurpleLight

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { cell ->
                    val isSelected = cell.date == uiState.selectedDate
                    val dayHolidays = holidaysByDate[cell.date].orEmpty()
                    val dayEvents = eventsByDate[cell.date].orEmpty()

                    val hasPoya = dayHolidays.any { it.isPoya }
                    val hasPublic = dayHolidays.any { it.isPublic }
                    val hasBank = dayHolidays.any { it.isBank }
                    val hasMercantile = dayHolidays.any { it.isMercantile }

                    val dayNumberColor = when {
                        cell.isToday -> if (isDark) Color(0xFF062017) else Color.White
                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                        hasPoya -> poyaGold
                        hasPublic || cell.date.dayOfWeek == DayOfWeek.SUNDAY -> publicRed
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDate(cell.date) }
                            .then(
                                if (isSelected && !cell.isToday) {
                                    Modifier
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f))
                                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                } else Modifier
                            )
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .then(
                                    if (cell.isToday) Modifier.background(todayEmerald)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (cell.isToday || isSelected || hasPoya || hasPublic) FontWeight.Bold else FontWeight.Medium,
                                color = dayNumberColor
                            )
                        }

                        // Compact accessible indicator strip (Poya moon + category dots + personal event dots)
                        Row(
                            modifier = Modifier.height(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasPoya) {
                                MoonPhaseIcon(
                                    phase = MoonPhaseType.FULL_MOON,
                                    size = 8.dp,
                                    goldColor = poyaGold
                                )
                            }
                            if (hasPublic && !hasPoya) {
                                IndicatorDot(publicRed)
                            }
                            if (hasMercantile) {
                                IndicatorDot(mercPurple)
                            } else if (hasBank && !hasPublic && !hasPoya) {
                                IndicatorDot(bankBlue)
                            }
                            dayEvents.take(2).forEach { occ ->
                                IndicatorDot(Color(occ.event.colorArgb))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndicatorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun WeeklyCalendarSection(
    uiState: DinadasunaUiState,
    isDark: Boolean,
    onSelectDate: (LocalDate) -> Unit
) {
    val strings = LocalStrings.current
    val weekDays = remember(uiState.selectedDate, uiState.preferences.firstDayOfWeek) {
        CalendarEngine.buildWeekDays(uiState.selectedDate, uiState.preferences.firstDayOfWeek)
    }
    val todayEmerald = if (isDark) HolidayIndicatorColors.TodayEmeraldDark else HolidayIndicatorColors.TodayEmeraldLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSelectDate(uiState.selectedDate.minusWeeks(1)) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                }
                Text(
                    text = "${strings.formatDateShort(weekDays.first())} — ${strings.formatDateShort(weekDays.last())}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = { onSelectDate(uiState.selectedDate.plusWeeks(1)) }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                weekDays.forEach { day ->
                    val isSelected = day == uiState.selectedDate
                    val isToday = day == uiState.today
                    val holidays = uiState.filteredHolidaysForDate(day)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectDate(day) },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isToday -> todayEmerald
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.shortDayOfWeek(day.dayOfWeek),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) Color.White.copy(alpha = 0.9f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (holidays.any { it.isPoya }) {
                                MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 9.dp)
                            } else if (holidays.isNotEmpty()) {
                                IndicatorDot(if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyAgendaBanner(
    date: LocalDate,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrevDay) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.formatDateFull(date),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(onClick = onNextDay) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
        }
    }
}

@Composable
private fun AnnualOverviewSection(
    year: Int,
    uiState: DinadasunaUiState,
    isDark: Boolean,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit,
    onSelectMonth: (YearMonth) -> Unit
) {
    val strings = LocalStrings.current
    val months = remember(year) { CalendarEngine.buildYearMonths(year) }
    val yearHolidays = remember(uiState.allHolidays, year) {
        uiState.allHolidays.filter { it.date.year == year }.groupBy { it.date.monthValue }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevYear) { Icon(Icons.Rounded.ChevronLeft, contentDescription = null) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = year.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (CalendarEngine.isLeapYear(year)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = strings.leapYearBadge,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                IconButton(onClick = onNextYear) { Icon(Icons.Rounded.ChevronRight, contentDescription = null) }
            }
        }

        months.chunked(3).forEach { rowMonths ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowMonths.forEach { ym ->
                    val monthHolidays = yearHolidays[ym.monthValue].orEmpty()
                    val isCurrent = ym == YearMonth.from(uiState.today)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectMonth(ym) }
                            .then(
                                if (isCurrent) Modifier.border(
                                    1.5.dp,
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(16.dp)
                                ) else Modifier
                            ),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = strings.monthName(ym.monthValue),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ym.lengthOfMonth()} d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (monthHolidays.any { it.isPoya }) {
                                    MoonPhaseIcon(
                                        phase = MoonPhaseType.FULL_MOON,
                                        size = 11.dp,
                                        goldColor = if (isDark) HolidayIndicatorColors.PoyaGoldDark
                                        else HolidayIndicatorColors.PoyaGoldLight
                                    )
                                }
                                if (monthHolidays.isNotEmpty()) {
                                    Text(
                                        text = "${monthHolidays.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) HolidayIndicatorColors.PublicRedDark
                                        else HolidayIndicatorColors.PublicRedLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDateDetailCard(
    selectedDate: LocalDate,
    holidays: List<SriLankanHoliday>,
    moonPhases: List<lk.dinadasuna.calendar.data.model.MoonPhaseEvent>,
    events: List<EventOccurrence>,
    isDark: Boolean,
    onAddEvent: () -> Unit,
    onEditEvent: (CalendarEventEntity) -> Unit
) {
    val strings = LocalStrings.current
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.selectedDateEventsTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.formatDateFull(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalButton(
                    onClick = onAddEvent,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addEvent, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Moon Phase on Selected Date
            moonPhases.forEach { phase ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MoonPhaseIcon(
                            phase = phase.phase,
                            size = 20.dp,
                            goldColor = if (isDark) HolidayIndicatorColors.PoyaGoldDark
                            else HolidayIndicatorColors.PoyaGoldLight
                        )
                        Column {
                            Text(
                                text = strings.moonPhaseLabel(phase.phase),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${phase.timeSlst} SLST" + (phase.note?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Verified Holidays on Selected Date (supports multiple holidays on same date!)
            holidays.forEach { holiday ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = holiday.localizedName(strings.language),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        HolidayClassificationsRow(
                            classifications = holiday.classifications,
                            isDark = isDark
                        )
                        Text(
                            text = holiday.localizedDescription(strings.language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Personal Events on Selected Date
            if (events.isEmpty()) {
                if (holidays.isEmpty() && moonPhases.isEmpty()) {
                    Text(
                        text = strings.noEventsOnDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                events.forEach { occ ->
                    EventMiniRow(occurrence = occ, onClick = { onEditEvent(occ.event) })
                }
            }
        }
    }
}

@Composable
private fun SpotlightHolidayCard(
    header: String,
    holiday: SriLankanHoliday?,
    today: LocalDate,
    isPoya: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val accent = if (isPoya) {
        if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
    } else {
        if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
    }

    Card(
        modifier = modifier.clickable(enabled = holiday != null, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isPoya) {
                    MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 14.dp, goldColor = accent)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = header,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (holiday != null) {
                val diff = ChronoUnit.DAYS.between(today, holiday.date)
                val countdown = when (diff) {
                    0L -> strings.todayTag
                    1L -> strings.tomorrowTag
                    else -> strings.inDays(diff)
                }
                Text(
                    text = holiday.localizedName(strings.language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.formatDateShort(holiday.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = countdown,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TodayAndUpcomingSummaryCard(
    todaysEvents: List<EventOccurrence>,
    upcomingEvents: List<EventOccurrence>,
    onAddEvent: () -> Unit,
    onEditEvent: (CalendarEventEntity) -> Unit
) {
    val strings = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${strings.todaysEventsTitle} & ${strings.upcomingRemindersTitle}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (todaysEvents.isEmpty() && upcomingEvents.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.noUpcomingEvents,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onAddEvent) {
                        Text(strings.addEvent)
                    }
                }
            } else {
                todaysEvents.forEach { occ ->
                    EventMiniRow(occurrence = occ, onClick = { onEditEvent(occ.event) })
                }
                upcomingEvents.forEach { occ ->
                    EventMiniRow(occurrence = occ, showDate = true, onClick = { onEditEvent(occ.event) })
                }
            }
        }
    }
}

@Composable
private fun EventMiniRow(
    occurrence: EventOccurrence,
    showDate: Boolean = false,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(occurrence.event.colorArgb))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = occurrence.event.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val timePart = if (occurrence.event.isAllDay) strings.allDay
                else "${formatTimeMinutes(occurrence.event.startTimeMinutes)} – ${formatTimeMinutes(occurrence.event.endTimeMinutes)}"
                val subtitle = buildString {
                    if (showDate) {
                        append(strings.formatDateShort(occurrence.occurrenceDate))
                        append(" • ")
                    }
                    append(timePart)
                    append(" • ")
                    append(strings.eventCategoryLabel(occurrence.event.category))
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.Event,
                contentDescription = null,
                tint = Color(occurrence.event.colorArgb),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
