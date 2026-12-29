package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserPreferences
import com.example.data.model.PrayerName
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTimeEntry
import com.example.ui.PrayerDashboardState
import com.example.ui.components.BouncyCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoundToggleButton
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.LocalSalahColors
import com.example.ui.theme.PlayfairDisplayFontFamily

@Composable
fun PrayerHomeScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    todayLogs: Map<PrayerName, PrayerStatus>,
    onToggleSound: () -> Unit,
    onToggleAzan: (PrayerName) -> Unit,
    onTogglePrayerDone: (PrayerName) -> Unit,
    onSelectPalette: (AppThemePalette) -> Unit,
    onNavigateTo: (String) -> Unit,
    onOpenLocationPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val salahColors = LocalSalahColors.current
    val completedCount = PrayerName.obligatory.count { p ->
        val s = todayLogs[p]
        s == PrayerStatus.ON_TIME || s == PrayerStatus.LATE
    }
    val progressAnim by animateFloatAsState(
        targetValue = dashboard.progressFraction,
        animationSpec = spring(),
        label = "prayer_arc_progress",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dashboard.hijriDate.ifEmpty { "Noor Salah" },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenLocationPicker)
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                            .testTag("location_chip"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${prefs.cityName}  •  ${dashboard.gregorianDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                SoundToggleButton(
                    enabled = prefs.soundEnabled,
                    onToggle = onToggleSound,
                )
            }
        }

        // Hero Banner Card with Mosque Art & Live Countdown
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_hero_mosque_1798572573151)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .aspectRatio(16f / 9.2f)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, salahColors.goldAccent.copy(alpha = 0.28f), RoundedCornerShape(26.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_mosque_1798572573151,
                    contentDescription = stringResource(R.string.cd_hero_mosque),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    salahColors.heroScrimEnd,
                                    salahColors.heroScrimStart,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        ) {
                            Text(
                                text = "NEXT PRAYER",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = Color(0xFFF6E3AE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (completedCount == 5) salahColors.goldAccent else Color.Black.copy(alpha = 0.38f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (completedCount == 5) salahColors.onGoldAccent else Color(0xFFF6E3AE),
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$completedCount/5 today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (completedCount == 5) salahColors.onGoldAccent else Color.White,
                                )
                            }
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                Text(
                                    text = dashboard.nextPrayer?.prayer?.displayName ?: "Fajr",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = dashboard.nextPrayer?.formattedTime ?: "--:--",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFF6E3AE),
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = dashboard.countdownText,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = Color.White,
                                )
                                Text(
                                    text = "remaining",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progressAnim },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFFEBD084),
                            trackColor = Color.White.copy(alpha = 0.24f),
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }
            }
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionPill(
                    icon = Icons.Rounded.Explore,
                    label = "Qibla ${dashboard.qiblaBearing.toInt()}°",
                    onClick = { onNavigateTo("qibla") },
                    testTag = "quick_qibla_button",
                )
                QuickActionPill(
                    icon = Icons.Rounded.MenuBook,
                    label = "Read Quran",
                    onClick = { onNavigateTo("quran") },
                    testTag = "quick_quran_button",
                )
                QuickActionPill(
                    icon = Icons.Rounded.AutoGraph,
                    label = "Monthly Stats",
                    onClick = { onNavigateTo("tracker") },
                    testTag = "quick_tracker_button",
                )
                QuickActionPill(
                    icon = Icons.Rounded.Widgets,
                    label = "Themes & Widget",
                    onClick = { onNavigateTo("settings") },
                    testTag = "quick_widget_button",
                )
            }
        }

        // Schedule Section Header
        item {
            SectionHeader(
                title = "Today's Prayers",
                subtitle = "${prefs.calcMethod.displayName} • Tap check to log",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppThemePalette.entries.forEach { pal ->
                            val selected = pal == prefs.palette
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(pal.previewPrimary)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) salahColors.goldAccent else Color.White.copy(alpha = 0.6f),
                                        shape = CircleShape,
                                    )
                                    .clickable { onSelectPalette(pal) }
                                    .testTag("theme_swatch_${pal.id}"),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .padding(top = 4.dp),
            )
        }

        // Prayer Time Rows
        items(dashboard.entries, key = { it.prayer.name }) { entry ->
            PrayerRowCard(
                entry = entry,
                status = todayLogs[entry.prayer] ?: PrayerStatus.UNLOGGED,
                azanEnabled = entry.prayer in prefs.enabledAzanPrayers,
                onToggleDone = {
                    if (entry.prayer.isObligatory) onTogglePrayerDone(entry.prayer)
                },
                onToggleAzan = {
                    if (entry.prayer.isObligatory) onToggleAzan(entry.prayer)
                },
                modifier = Modifier.widthIn(max = 600.dp),
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    BouncyCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PrayerRowCard(
    entry: PrayerTimeEntry,
    status: PrayerStatus,
    azanEnabled: Boolean,
    onToggleDone: () -> Unit,
    onToggleAzan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val salahColors = LocalSalahColors.current
    val isCompleted = status == PrayerStatus.ON_TIME || status == PrayerStatus.LATE
    val bgColor by animateColorAsState(
        targetValue = when {
            entry.isNext -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            isCompleted -> salahColors.onTimeGreen.copy(alpha = 0.08f)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        label = "prayer_row_bg",
    )
    val borderColor = when {
        entry.isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        isCompleted -> salahColors.onTimeGreen.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val icon = when (entry.prayer) {
        PrayerName.FAJR -> Icons.Rounded.WbTwilight
        PrayerName.SUNRISE -> Icons.Rounded.Brightness5
        PrayerName.DHUHR -> Icons.Rounded.WbSunny
        PrayerName.ASR -> Icons.Rounded.WbSunny
        PrayerName.MAGHRIB -> Icons.Rounded.WbTwilight
        PrayerName.ISHA -> Icons.Rounded.NightsStay
    }

    BouncyCard(
        onClick = onToggleDone,
        containerColor = bgColor,
        border = BorderStroke(if (entry.isNext) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_row_${entry.prayer.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            isCompleted -> salahColors.onTimeGreen
                            entry.isNext -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.Check else icon,
                    contentDescription = null,
                    tint = when {
                        isCompleted -> Color.White
                        entry.isNext -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.prayer.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry.prayer.arabicName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (entry.isNext) {
                    Text(
                        text = "Upcoming prayer",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (isCompleted) {
                    Text(
                        text = if (status == PrayerStatus.ON_TIME) "Completed on time" else "Logged late / Qada",
                        style = MaterialTheme.typography.labelSmall,
                        color = salahColors.onTimeGreen,
                    )
                } else if (!entry.prayer.isObligatory) {
                    Text(
                        text = "Dawn end / sunrise",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = entry.formattedTime,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold,
                ),
                color = if (entry.isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )

            if (entry.prayer.isObligatory) {
                val azanCd = stringResource(R.string.cd_toggle_azan)
                IconButton(
                    onClick = onToggleAzan,
                    modifier = Modifier
                        .testTag("azan_toggle_${entry.prayer.name.lowercase()}")
                        .semantics { contentDescription = "$azanCd ${entry.prayer.displayName}" },
                ) {
                    Icon(
                        imageVector = if (azanEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = if (azanEnabled) salahColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
    }
}
