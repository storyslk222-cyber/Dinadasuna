package lk.dinadasuna.calendar.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.shadow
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
import lk.dinadasuna.calendar.ui.components.LunarNightMedallion
import lk.dinadasuna.calendar.ui.components.MonthYearPickerDialog
import lk.dinadasuna.calendar.ui.components.MoonPhaseIcon
import lk.dinadasuna.calendar.ui.components.TintedIconBadge
import lk.dinadasuna.calendar.ui.components.formatBuddhistEraLabel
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

    LaunchedEffect(pagerState.currentPage) {
        val pageYm = pageToYearMonth(pagerState.currentPage)
        if (pageYm != uiState.currentMonth) {
            onMonthChanged(pageYm)
        }
    }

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

    // Compute accurate Sri Lankan Buddhist Era (BE) using verified Vesak Poya date when available
    val vesakForCurrentYear = remember(uiState.allHolidays, uiState.currentMonth.year) {
        uiState.allHolidays.firstOrNull {
            it.date.year == uiState.currentMonth.year && it.poyaKey == "VESAK"
        }?.date
    }
    val beYear = remember(uiState.currentMonth, vesakForCurrentYear) {
        val midMonth = uiState.currentMonth.atDay(15)
        CalendarEngine.buddhistEraYear(midMonth, vesakForCurrentYear)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // 1. Cinematic Photographic Monthly Hero Banner
        item(key = "hero_banner") {
            MonthlyHeroBanner(
                currentMonth = uiState.currentMonth,
                today = uiState.today,
                buddhistEraYear = beYear,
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

        // 2. View Mode Switcher (slightly tucked into the hero transition when photos active)
        item(key = "view_mode_switcher") {
            val topLift = if (uiState.preferences.showMonthlyPhotos) (-16).dp else 6.dp
            ViewModeSelectorRow(
                activeMode = uiState.viewMode,
                onSelect = onChangeViewMode,
                modifier = Modifier
                    .offset(y = topLift)
                    .padding(horizontal = 16.dp)
            )
        }

        // 3. Primary Floating Calendar Card
        item(key = "primary_calendar") {
            val cardOffset = if (uiState.preferences.showMonthlyPhotos) (-6).dp else 8.dp
            Box(modifier = Modifier.offset(y = cardOffset)) {
                when (uiState.viewMode) {
                    CalendarViewMode.MONTHLY -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            ),
                            shadowElevation = 4.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)) {
                                WeekdayHeaderRow(
                                    firstDayOfWeek = uiState.preferences.firstDayOfWeek,
                                    isDark = isDark
                                )
                                Spacer(modifier = Modifier.height(8.dp))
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
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                HolidayLegendStrip(isDark = isDark)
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
                            buddhistEraYear = CalendarEngine.buddhistEraYear(uiState.selectedDate, vesakForCurrentYear),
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
        }

        // Unverified Year Notice
        if (!uiState.isYearVerified(uiState.currentMonth.year)) {
            item(key = "unverified_notice") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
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

        // 4. Selected Date Detail Card
        item(key = "selected_date_card") {
            Spacer(modifier = Modifier.height(10.dp))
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

        // 5. Luxury Gradient Next Poya & Next Holiday Spotlight Cards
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
    buddhistEraYear: Int,
    showPhotos: Boolean,
    monthTheme: lk.dinadasuna.calendar.data.model.MonthlyThemeInfo,
    onOpenPicker: () -> Unit,
    onJumpToToday: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val strings = LocalStrings.current
    val bgColor = MaterialTheme.colorScheme.background
    val beBadge = formatBuddhistEraLabel(buddhistEraYear, strings.language)

    if (showPhotos) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(268.dp)
        ) {
            Crossfade(
                targetState = monthTheme.photoRes,
                animationSpec = tween(durationMillis = 650),
                label = "monthlyPhotoCrossfade"
            ) { photoRes ->
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = monthTheme.localizedTitle(strings.language),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Cinema multi-stop gradient seamlessly melting photography into calendar background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.54f),
                                0.36f to Color.Black.copy(alpha = 0.08f),
                                0.68f to Color(monthTheme.tintScrimHex).copy(alpha = 0.62f),
                                0.90f to bgColor.copy(alpha = 0.94f),
                                1.0f to bgColor
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Frosted Header Row: Brand + Buddhist Era Pill + Today Jump Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.appName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFF6D57A).copy(alpha = 0.22f),
                                border = BorderStroke(0.8.dp, Color(0xFFF6D57A).copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = beBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFFEAB3),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.formatDateShort(today),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    Surface(
                        onClick = onJumpToToday,
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = strings.today,
                                tint = Color(0xFFF7D77E),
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

                // Bottom Editorial Title Row: Month/Year Selector + Scenic Caption + Frosted Arrows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenPicker)
                            .padding(vertical = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${strings.monthName(currentMonth.monthValue)} ${currentMonth.year}",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = strings.jumpToMonthYear,
                                tint = Color(0xFFF7D77E),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFF7D77E),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = monthTheme.localizedLocation(strings.language),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFF9EBC5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = onPrevMonth,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                        Surface(
                            onClick = onNextMonth,
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    } else {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${strings.appName} • ${strings.formatDateShort(today)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = beBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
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
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarViewMode.entries.forEach { mode ->
                val selected = mode == activeMode
                val bg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(220),
                    label = "viewModeBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(220),
                    label = "viewModeFg"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(mode) },
                    shape = RoundedCornerShape(12.dp),
                    color = bg
                ) {
                    Text(
                        text = strings.calendarViewLabel(mode),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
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
                fontWeight = FontWeight.Bold,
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
    val todayGradient = Brush.linearGradient(
        colors = if (isDark) listOf(Color(0xFF56DDA9), Color(0xFF2FA87C))
        else listOf(Color(0xFF0E7D5C), Color(0xFF07543D))
    )
    val poyaGold = if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
    val publicRed = if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
    val bankBlue = if (isDark) HolidayIndicatorColors.BankBlueDark else HolidayIndicatorColors.BankBlueLight
    val mercPurple = if (isDark) HolidayIndicatorColors.MercantilePurpleDark else HolidayIndicatorColors.MercantilePurpleLight

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                        cell.isToday -> if (isDark) Color(0xFF052016) else Color.White
                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                        hasPoya -> poyaGold
                        hasPublic || cell.date.dayOfWeek == DayOfWeek.SUNDAY -> publicRed
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    val cellBackground = when {
                        isSelected && !cell.isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        hasPoya && cell.isCurrentMonth && !cell.isToday -> poyaGold.copy(alpha = if (isDark) 0.14f else 0.11f)
                        else -> Color.Transparent
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(cellBackground)
                            .clickable { onSelectDate(cell.date) }
                            .then(
                                if (isSelected && !cell.isToday) {
                                    Modifier.border(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.primary,
                                        RoundedCornerShape(14.dp)
                                    )
                                } else if (hasPoya && cell.isCurrentMonth && !cell.isToday) {
                                    Modifier.border(
                                        0.8.dp,
                                        poyaGold.copy(alpha = 0.4f),
                                        RoundedCornerShape(14.dp)
                                    )
                                } else Modifier
                            )
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(31.dp)
                                .then(
                                    if (cell.isToday) {
                                        Modifier
                                            .shadow(4.dp, CircleShape, ambientColor = todayEmerald, spotColor = todayEmerald)
                                            .clip(CircleShape)
                                            .background(todayGradient)
                                    } else Modifier.clip(CircleShape)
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

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.height(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasPoya) {
                                MoonPhaseIcon(
                                    phase = MoonPhaseType.FULL_MOON,
                                    size = 9.dp,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HolidayLegendStrip(isDark: Boolean) {
    val strings = LocalStrings.current
    val poyaGold = if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
    val publicRed = if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
    val bankBlue = if (isDark) HolidayIndicatorColors.BankBlueDark else HolidayIndicatorColors.BankBlueLight
    val mercPurple = if (isDark) HolidayIndicatorColors.MercantilePurpleDark else HolidayIndicatorColors.MercantilePurpleLight
    val todayEmerald = if (isDark) HolidayIndicatorColors.TodayEmeraldDark else HolidayIndicatorColors.TodayEmeraldLight

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LegendItem(label = strings.classificationLabel(HolidayClassification.POYA), color = poyaGold, isMoon = true)
        LegendItem(label = strings.classificationLabel(HolidayClassification.PUBLIC), color = publicRed)
        LegendItem(label = strings.classificationLabel(HolidayClassification.MERCANTILE), color = mercPurple)
        LegendItem(label = strings.classificationLabel(HolidayClassification.BANK), color = bankBlue)
        LegendItem(label = strings.today, color = todayEmerald)
    }
}

@Composable
private fun LegendItem(label: String, color: Color, isMoon: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        if (isMoon) {
            MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 9.dp, goldColor = color)
        } else {
            IndicatorDot(color)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun IndicatorDot(color: Color) {
    Box(
        modifier = Modifier
            .size(5.5.dp)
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
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { onSelectDate(uiState.selectedDate.plusWeeks(1)) }) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                weekDays.forEach { day ->
                    val isSelected = day == uiState.selectedDate
                    val isToday = day == uiState.today
                    val holidays = uiState.filteredHolidaysForDate(day)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectDate(day) },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isToday -> todayEmerald
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 11.dp),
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
                                MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 10.dp)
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
    buddhistEraYear: Int,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit
) {
    val strings = LocalStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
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
                Text(
                    text = formatBuddhistEraLabel(buddhistEraYear, strings.language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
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
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
            shadowElevation = 2.dp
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
                    val themeInfo = MonthlyThemeCatalog.forMonth(ym.monthValue)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectMonth(ym) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (isCurrent) 1.5.dp else 1.dp,
                            if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = themeInfo.photoRes),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.25f))
                                )
                            }
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                                    Text(
                                        text = if (monthHolidays.isNotEmpty()) "${monthHolidays.size}" else "${ym.lengthOfMonth()}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (monthHolidays.isNotEmpty()) {
                                            if (isDark) HolidayIndicatorColors.PublicRedDark
                                            else HolidayIndicatorColors.PublicRedLight
                                        } else MaterialTheme.colorScheme.onSurfaceVariant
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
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
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.formatDateFull(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                FilledTonalButton(
                    onClick = onAddEvent,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addEvent, style = MaterialTheme.typography.labelMedium)
                }
            }

            moonPhases.forEach { phase ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LunarNightMedallion(phase = phase.phase, size = 36.dp)
                        Column {
                            Text(
                                text = strings.moonPhaseLabel(phase.phase),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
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

            holidays.forEach { holiday ->
                val accent = if (holiday.isPoya) {
                    if (isDark) HolidayIndicatorColors.PoyaGoldDark else HolidayIndicatorColors.PoyaGoldLight
                } else {
                    if (isDark) HolidayIndicatorColors.PublicRedDark else HolidayIndicatorColors.PublicRedLight
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(56.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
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
            }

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

    val cardBrush = if (isPoya) {
        if (isDark) Brush.linearGradient(listOf(Color(0xFF282213), Color(0xFF171E1B)))
        else Brush.linearGradient(listOf(Color(0xFFFFF8E8), Color(0xFFFFFDF8)))
    } else {
        if (isDark) Brush.linearGradient(listOf(Color(0xFF2A181A), Color(0xFF171E1B)))
        else Brush.linearGradient(listOf(Color(0xFFFFF1F1), Color(0xFFFFFDF8)))
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = holiday != null, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isDark) 0.35f else 0.25f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .background(cardBrush)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isPoya) {
                    MoonPhaseIcon(phase = MoonPhaseType.FULL_MOON, size = 15.dp, goldColor = accent)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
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
                    color = accent.copy(alpha = if (isDark) 0.22f else 0.14f)
                ) {
                    Text(
                        text = countdown,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TintedIconBadge(
                    icon = Icons.Rounded.NotificationsActive,
                    tint = MaterialTheme.colorScheme.primary,
                    size = 34.dp
                )
                Text(
                    text = "${strings.todaysEventsTitle} & ${strings.upcomingRemindersTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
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
                        Text(strings.addEvent, fontWeight = FontWeight.SemiBold)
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
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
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
                    .height(36.dp)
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
