package lk.dinadasuna.calendar.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import lk.dinadasuna.calendar.BuildConfig
import lk.dinadasuna.calendar.data.model.AccentPreset
import lk.dinadasuna.calendar.data.model.AppLanguage
import lk.dinadasuna.calendar.data.model.FirstDayOfWeekOption
import lk.dinadasuna.calendar.data.model.FontScaleOption
import lk.dinadasuna.calendar.data.model.HolidayClassification
import lk.dinadasuna.calendar.data.model.MonthlyThemeCatalog
import lk.dinadasuna.calendar.data.model.ThemeMode
import lk.dinadasuna.calendar.localization.LocalStrings
import lk.dinadasuna.calendar.ui.DinadasunaUiState
import lk.dinadasuna.calendar.ui.components.TintedIconBadge

private enum class SettingsDialogType {
    NONE, PREMIUM, PRIVACY, CREDITS, ABOUT
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: DinadasunaUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentPresetChange: (AccentPreset) -> Unit,
    onShowMonthlyPhotosChange: (Boolean) -> Unit,
    onFontScaleChange: (FontScaleOption) -> Unit,
    onFirstDayChange: (FirstDayOfWeekOption) -> Unit,
    onToggleHolidayFilter: (HolidayClassification) -> Unit,
    onOpenRemindersTab: () -> Unit,
    onPreviewMonthTheme: (Int) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onImportHolidayUpdate: (Uri) -> Unit
) {
    val strings = LocalStrings.current
    val prefs = uiState.preferences
    var activeDialog by remember { mutableStateOf(SettingsDialogType.NONE) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportBackup) }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportBackup) }

    val importHolidayLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportHolidayUpdate) }

    when (activeDialog) {
        SettingsDialogType.PREMIUM -> PremiumTierDialog(
            uiState = uiState,
            onDismiss = { activeDialog = SettingsDialogType.NONE }
        )
        SettingsDialogType.PRIVACY -> InfoTextDialog(
            title = strings.settingPrivacyPolicy,
            body = strings.privacyPolicyBody,
            onDismiss = { activeDialog = SettingsDialogType.NONE }
        )
        SettingsDialogType.CREDITS -> PhotoCreditsDialog(
            onDismiss = { activeDialog = SettingsDialogType.NONE }
        )
        SettingsDialogType.ABOUT -> AboutAndSourcesDialog(
            uiState = uiState,
            onDismiss = { activeDialog = SettingsDialogType.NONE }
        )
        SettingsDialogType.NONE -> Unit
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "settings_title") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.navSettings,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${strings.appName} • v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Interactive 12-Month Sri Lankan Photographic Themes Gallery Preview
        item(key = "monthly_theme_gallery") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(MonthlyThemeCatalog.themes, key = { it.monthNumber }) { theme ->
                    val isCurrentMonth = uiState.currentMonth.monthValue == theme.monthNumber
                    Surface(
                        modifier = Modifier
                            .width(146.dp)
                            .height(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onPreviewMonthTheme(theme.monthNumber) },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            if (isCurrentMonth) 2.dp else 1.dp,
                            if (isCurrentMonth) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = theme.photoRes),
                                contentDescription = theme.localizedTitle(strings.language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = strings.monthName(theme.monthNumber),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = theme.localizedLocation(strings.language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF7E4B4),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 1: Personalization & Appearance
        item(key = "sec_personalization") {
            SectionLabel(strings.sectionPersonalization)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.settingLanguage, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.nativeName) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(strings.settingAppearance, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(strings.themeModeLabel(mode)) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.settingMonthlyPhotos,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.settingMonthlyPhotosDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.showMonthlyPhotos,
                            onCheckedChange = onShowMonthlyPhotosChange
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(strings.settingAccentColor, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = prefs.accentPreset == preset,
                                onClick = { onAccentPresetChange(preset) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.lightHex))
                                    )
                                },
                                label = { Text(strings.accentLabel(preset)) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(strings.settingFontSize, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontScaleOption.entries.forEach { opt ->
                            FilterChip(
                                selected = prefs.fontScale == opt,
                                onClick = { onFontScaleChange(opt) },
                                label = { Text(strings.fontScaleLabel(opt)) }
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Calendar Settings & Holiday Filters
        item(key = "sec_calendar") {
            SectionLabel(strings.sectionCalendar)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(strings.settingFirstDayOfWeek, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FirstDayOfWeekOption.entries.forEach { opt ->
                            FilterChip(
                                selected = prefs.firstDayOfWeek == opt,
                                onClick = { onFirstDayChange(opt) },
                                label = { Text(strings.firstDayLabel(opt)) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.settingTimeZone, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Asia/Colombo (UTC+5:30)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(strings.settingHolidayFilters, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HolidayClassification.entries.forEach { cat ->
                            FilterChip(
                                selected = cat in prefs.visibleHolidayCategories,
                                onClick = { onToggleHolidayFilter(cat) },
                                label = { Text(strings.classificationLabel(cat)) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingsActionRow(
                        icon = Icons.Rounded.Notifications,
                        title = strings.settingNotifications,
                        onClick = onOpenRemindersTab
                    )
                }
            }
        }

        // Section 3: Data Backup, Versioned Holiday Updates, Premium Architecture & Privacy
        item(key = "sec_data_privacy") {
            SectionLabel(strings.sectionDataPrivacy)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.Backup,
                        title = strings.settingBackupExport,
                        onClick = { exportBackupLauncher.launch("dinadasuna_backup_v1.json") }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsActionRow(
                        icon = Icons.Rounded.Restore,
                        title = strings.settingBackupImport,
                        onClick = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsActionRow(
                        icon = Icons.Rounded.Update,
                        title = strings.settingHolidayUpdate,
                        subtitle = uiState.holidayMetadata?.let { "${it.datasetVersion} • ${it.lastUpdated}" },
                        onClick = { importHolidayLauncher.launch(arrayOf("application/json", "*/*")) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsActionRow(
                        icon = Icons.Rounded.WorkspacePremium,
                        tint = MaterialTheme.colorScheme.secondary,
                        title = strings.settingPremiumTier,
                        subtitle = uiState.billingState.currentTier.name,
                        onClick = { activeDialog = SettingsDialogType.PREMIUM }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsActionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = strings.settingPrivacyPolicy,
                        onClick = { activeDialog = SettingsDialogType.PRIVACY }
                    )
                }
            }
        }

        // Section 4: About, Credits & Official Sources
        item(key = "sec_about") {
            SectionLabel(strings.sectionAbout)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.PhotoLibrary,
                        title = strings.settingPhotoCredits,
                        onClick = { activeDialog = SettingsDialogType.CREDITS }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsActionRow(
                        icon = Icons.Rounded.Info,
                        title = strings.settingAbout,
                        subtitle = "v${BuildConfig.VERSION_NAME}",
                        onClick = { activeDialog = SettingsDialogType.ABOUT }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TintedIconBadge(icon = icon, tint = tint, size = 36.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PremiumTierDialog(
    uiState: DinadasunaUiState,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(strings.settingPremiumTier, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = strings.billingPreviewNotice,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Text(strings.freeTierTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                strings.freeFeatures.forEach { feat ->
                    Text("• $feat", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.premiumTierTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                strings.premiumFeatures.forEach { feat ->
                    Text("★ $feat", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Play Billing SKUs prepared: ${uiState.billingState.configuredProductIds.joinToString()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun InfoTextDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = body, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun PhotoCreditsDialog(onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(strings.settingPhotoCredits, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonthlyThemeCatalog.themes.forEach { theme ->
                    Text(
                        text = "${strings.monthName(theme.monthNumber)}: ${theme.localizedLocation(strings.language)}\nOriginal AI-generated offline asset for Dinadasuna",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                HorizontalDivider()
                Text(
                    text = "Typography:\n• Noto Sans Sinhala — SIL Open Font License 1.1\n• Noto Sans Tamil — SIL Open Font License 1.1",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun AboutAndSourcesDialog(
    uiState: DinadasunaUiState,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val meta = uiState.holidayMetadata
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("${strings.appName} — Dinadasuna V${BuildConfig.VERSION_NAME}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(strings.aboutDescription, style = MaterialTheme.typography.bodyMedium)
                if (meta != null) {
                    HorizontalDivider()
                    Text(strings.officialSourcesTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    meta.sources.forEach { s ->
                        Text("• ${s.name}\n  ${s.url}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        text = "${strings.datasetVersionLabel}: ${meta.datasetVersion}\n${strings.lastUpdatedLabel}: ${meta.lastUpdated}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}
