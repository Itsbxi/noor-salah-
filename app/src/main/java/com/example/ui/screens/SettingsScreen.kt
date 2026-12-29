package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineAudioEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AsrSchool
import com.example.data.model.AzanSoundStyle
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerName
import com.example.data.quran.ALL_SURAHS
import com.example.sound.RetroSfx
import com.example.sound.SoundPack
import com.example.ui.components.BouncyCard
import com.example.ui.components.CutePillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoundPackBadge
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.LocalSalahColors
import com.example.ui.theme.ThemeMode
import com.example.widget.SalahWidgetProvider

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    offlineAudio: List<OfflineAudioEntity>,
    isFetchingLocation: Boolean,
    locationFeedback: String?,
    onSelectPalette: (AppThemePalette) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleSoundEnabled: () -> Unit,
    onSelectSoundPack: (SoundPack) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onPreviewSfx: (RetroSfx) -> Unit,
    onFetchGps: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onSelectCalcMethod: (CalculationMethod) -> Unit,
    onSelectAsrSchool: (AsrSchool) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleAzanPrayer: (PrayerName) -> Unit,
    onSelectAzanStyle: (AzanSoundStyle) -> Unit,
    onSelectAzanLead: (Int) -> Unit,
    onTestAzan: () -> Unit,
    onDeleteOfflineAudio: (OfflineAudioEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val salahColors = LocalSalahColors.current

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) onTestAzan()
        else Toast.makeText(context, "Enable notifications in settings to hear Azan alerts", Toast.LENGTH_SHORT).show()
    }

    val totalBytes = offlineAudio.sumOf { it.sizeBytes }
    val totalMb = totalBytes / (1024.0 * 1024.0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            SectionHeader(
                title = "Customize",
                subtitle = "Themes, retro game tap sounds, azan & widgets",
                modifier = Modifier.widthIn(max = 600.dp),
            )
        }

        // Cute Retro Game Sound Studio Card
        item {
            SettingsCard(
                icon = Icons.Rounded.GraphicEq,
                title = "Cute Retro Sound Effects",
                trailing = { SoundPackBadge(prefs.soundPack.displayName) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Button & Tap Sounds", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Play adorable retro bloops, sparkles & victory chimes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = prefs.soundEnabled,
                        onCheckedChange = { onToggleSoundEnabled() },
                        modifier = Modifier.testTag("settings_sound_switch"),
                    )
                }

                Text("Sound Pack", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SoundPack.entries.forEach { pack ->
                        CutePillChip(
                            label = pack.displayName,
                            selected = prefs.soundPack == pack,
                            onClick = { onSelectSoundPack(pack) },
                            modifier = Modifier.testTag("sound_pack_${pack.id}"),
                        )
                    }
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Sound Volume", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${(prefs.soundVolume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Slider(
                        value = prefs.soundVolume,
                        onValueChange = onSoundVolumeChange,
                        valueRange = 0f..1f,
                        onValueChangeFinished = { onPreviewSfx(RetroSfx.TAP) },
                        modifier = Modifier.testTag("sound_volume_slider"),
                    )
                }

                Text(
                    "Preview Soundboard",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        RetroSfx.TAP,
                        RetroSfx.TAB,
                        RetroSfx.PRAYER_CHECK,
                        RetroSfx.ALL_COMPLETE,
                        RetroSfx.QIBLA_LOCK,
                        RetroSfx.THEME_CHANGE,
                    ).forEach { sfx ->
                        BouncyCard(
                            onClick = { onPreviewSfx(sfx) },
                            shape = RoundedCornerShape(14.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.testTag("preview_sfx_${sfx.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(sfx.label, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Theme Gallery Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Palette,
                title = "Appearance & Themes",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        CutePillChip(
                            label = mode.label,
                            selected = prefs.themeMode == mode,
                            onClick = { onSelectThemeMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemePalette.entries.forEach { pal ->
                        val selected = prefs.palette == pal
                        BouncyCard(
                            onClick = { onSelectPalette(pal) },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("theme_card_${pal.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(pal.previewPrimary)
                                            .border(2.dp, Color.White, CircleShape),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(pal.previewAccent)
                                            .border(2.dp, Color.White, CircleShape),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(pal.previewSurface)
                                            .border(1.dp, Color.Gray.copy(alpha = 0.3f), CircleShape),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pal.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        pal.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected theme",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Location & Calculation Method Card
        item {
            SettingsCard(
                icon = Icons.Rounded.LocationOn,
                title = "Location & Calculation",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prefs.cityName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "%.3f°, %.3f°".format(prefs.latitude, prefs.longitude),
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenLocationPicker) { Text("Cities") }
                        Button(onClick = onFetchGps, enabled = !isFetchingLocation) {
                            if (isFetchingLocation) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("GPS")
                            }
                        }
                    }
                }
                if (locationFeedback != null) {
                    Text(
                        text = locationFeedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("Calculation Method", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CalculationMethod.entries.forEach { method ->
                        CutePillChip(
                            label = method.displayName.substringBefore(" ("),
                            selected = prefs.calcMethod == method,
                            onClick = { onSelectCalcMethod(method) },
                        )
                    }
                }

                Text("Asr Juristic School", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrSchool.entries.forEach { school ->
                        CutePillChip(
                            label = if (school == AsrSchool.STANDARD) "Standard (Shafi'i)" else "Hanafi",
                            selected = prefs.asrSchool == school,
                            onClick = { onSelectAsrSchool(school) },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Use 24-hour clock format", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = prefs.use24Hour, onCheckedChange = onToggle24Hour)
                }
            }
        }

        // Azan Reminders Card
        item {
            SettingsCard(
                icon = Icons.Rounded.NotificationsActive,
                title = "Azan Notifications",
            ) {
                Text("Notification Sound Style", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AzanSoundStyle.entries.forEach { style ->
                        CutePillChip(
                            label = style.displayName,
                            selected = prefs.azanSoundStyle == style,
                            onClick = { onSelectAzanStyle(style) },
                        )
                    }
                }

                Text("Remind me", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0 to "At prayer time", 5 to "5 min early", 10 to "10 min early", 15 to "15 min early").forEach { (mins, lbl) ->
                        CutePillChip(
                            label = lbl,
                            icon = Icons.Rounded.Schedule,
                            selected = prefs.azanLeadMinutes == mins,
                            onClick = { onSelectAzanLead(mins) },
                        )
                    }
                }

                PrayerName.obligatory.forEach { prayer ->
                    val enabled = prayer in prefs.enabledAzanPrayers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${prayer.displayName} reminder", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = enabled, onCheckedChange = { onToggleAzanPrayer(prayer) })
                    }
                }

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestAzan()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_azan_button"),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Test Azan Notification")
                }
            }
        }

        // Home Screen Widget Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Widgets,
                title = "Home Screen Widget",
            ) {
                // Visual preview matching real RemoteViews widget
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F5132), Color(0xFF0B3B24)),
                            ),
                        )
                        .border(1.dp, salahColors.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("NEXT PRAYER", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE2C16B))
                                Text("Dhuhr • 12:18 PM", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(prefs.cityName, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                Text("Salah Tracker", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE2C16B))
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEachIndexed { idx, p ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (idx == 1) Color(0x33E2C16B) else Color.Transparent)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(p, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onPreviewSfx(RetroSfx.TAP)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val awm = context.getSystemService(AppWidgetManager::class.java)
                            val provider = ComponentName(context, SalahWidgetProvider::class.java)
                            if (awm != null && awm.isRequestPinAppWidgetSupported) {
                                awm.requestPinAppWidget(provider, null, null)
                            } else {
                                Toast.makeText(
                                    context,
                                    "Long-press your home screen -> Widgets -> Noor Salah Times",
                                    Toast.LENGTH_LONG,
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                context,
                                "Long-press your home screen -> Widgets -> Noor Salah Times",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_widget_button"),
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Widget to Home Screen")
                }
            }
        }

        // Offline Quran Audio Storage Card
        item {
            SettingsCard(
                icon = Icons.Rounded.Storage,
                title = "Offline Recitations",
                trailing = {
                    Text(
                        String.format("%.1f MB", totalMb),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            ) {
                if (offlineAudio.isEmpty()) {
                    Text(
                        "No downloaded audio files yet. Tap the download icon in the Quran tab to save recitations for offline playback.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    offlineAudio.forEach { entry ->
                        val name = ALL_SURAHS.firstOrNull { it.number == entry.surahNumber }?.nameEnglish ?: "Surah ${entry.surahNumber}"
                        val sizeMb = entry.sizeBytes / (1024.0 * 1024.0)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${entry.reciterId} • ${String.format("%.1f MB", sizeMb)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onDeleteOfflineAudio(entry) }) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete offline recitation",
                                    tint = salahColors.missedCoral,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsCard(
    icon: ImageVector,
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                if (trailing != null) trailing()
            }
            content()
        }
    }
}
