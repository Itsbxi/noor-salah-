package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.AudioPlayerState
import com.example.data.local.BookmarkEntity
import com.example.data.local.OfflineAudioEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AyahItem
import com.example.data.model.QuranReciter
import com.example.data.model.QuranTranslation
import com.example.data.model.SurahSummary
import com.example.data.quran.ALL_SURAHS
import com.example.ui.ReaderState
import com.example.ui.components.BouncyCard
import com.example.ui.components.CutePillChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalSalahColors
import com.example.ui.theme.PlayfairDisplayFontFamily

private enum class QuranTab(val label: String) {
    ALL("All 114"),
    OFFLINE_TEXT("Ready Offline"),
    BOOKMARKS("Bookmarks"),
    DOWNLOADED("Audio Files"),
}

@Composable
fun QuranScreen(
    prefs: UserPreferences,
    readerState: ReaderState,
    audioState: AudioPlayerState,
    bookmarks: List<BookmarkEntity>,
    offlineAudio: List<OfflineAudioEntity>,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onPlayOrToggleSurah: (Int) -> Unit,
    onDownloadSurah: (Int) -> Unit,
    onDeleteOfflineAudio: (OfflineAudioEntity) -> Unit,
    onSelectTranslation: (QuranTranslation) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onToggleBookmark: (Int, AyahItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (readerState.surahNumber != null) {
        BackHandler(onBack = onCloseSurah)
        SurahReaderView(
            surahNumber = readerState.surahNumber,
            prefs = prefs,
            readerState = readerState,
            audioState = audioState,
            bookmarks = bookmarks,
            offlineAudio = offlineAudio,
            onBack = onCloseSurah,
            onPlayOrToggle = { onPlayOrToggleSurah(readerState.surahNumber) },
            onDownload = { onDownloadSurah(readerState.surahNumber) },
            onSelectTranslation = onSelectTranslation,
            onArabicFontSizeChange = onArabicFontSizeChange,
            onToggleTransliteration = onToggleTransliteration,
            onToggleTranslation = onToggleTranslation,
            onToggleBookmark = { ayah -> onToggleBookmark(readerState.surahNumber, ayah) },
            modifier = modifier,
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(QuranTab.ALL) }
    val salahColors = LocalSalahColors.current

    val downloadedForReciter = remember(offlineAudio, prefs.selectedReciter) {
        offlineAudio.filter { it.reciterId == prefs.selectedReciter.id }.associateBy { it.surahNumber }
    }

    val filteredSurahs = remember(searchQuery, selectedTab, downloadedForReciter) {
        ALL_SURAHS.filter { s ->
            val matchesQuery = searchQuery.isBlank() ||
                s.nameEnglish.contains(searchQuery, ignoreCase = true) ||
                s.meaningEnglish.contains(searchQuery, ignoreCase = true) ||
                s.number.toString() == searchQuery.trim()
            val matchesTab = when (selectedTab) {
                QuranTab.ALL -> true
                QuranTab.OFFLINE_TEXT -> s.hasBundledText
                QuranTab.DOWNLOADED -> downloadedForReciter.containsKey(s.number)
                QuranTab.BOOKMARKS -> false
            }
            matchesQuery && matchesTab
        }
    }

    val lastRead = remember(prefs.lastReadSurah) {
        ALL_SURAHS.firstOrNull { it.number == prefs.lastReadSurah } ?: ALL_SURAHS.first()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            SectionHeader(
                title = "Quran & Audio",
                subtitle = "Read with translations & download for offline listening",
                modifier = Modifier.widthIn(max = 600.dp),
            )
        }

        // Featured Banner Card
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_quran_banner_1798572574120)
            } else null

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onOpenSurah(lastRead.number) }
                    .testTag("continue_reading_card"),
            ) {
                AsyncImage(
                    model = R.drawable.img_quran_banner_1798572574120,
                    contentDescription = stringResource(R.string.cd_quran_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(salahColors.heroScrimStart, salahColors.heroScrimEnd),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.35f),
                    ) {
                        Text(
                            text = "CONTINUE READING",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = Color(0xFFF6E3AE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column {
                            Text(
                                text = lastRead.nameEnglish,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "Surah ${lastRead.number} • ${lastRead.meaningEnglish}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                        Text(
                            text = lastRead.nameArabic,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily,
                            ),
                            color = Color(0xFFF6E3AE),
                        )
                    }
                }
            }
        }

        // Reciter Selector Strip
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Reciter",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuranReciter.entries.forEach { reciter ->
                        CutePillChip(
                            label = reciter.displayName,
                            icon = Icons.Rounded.Headphones,
                            selected = prefs.selectedReciter == reciter,
                            onClick = { onSelectReciter(reciter) },
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Surah by name, meaning, or number") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("quran_search_input"),
            )
        }

        // Filter Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuranTab.entries.forEach { tab ->
                    CutePillChip(
                        label = when (tab) {
                            QuranTab.BOOKMARKS -> "Bookmarks (${bookmarks.size})"
                            QuranTab.DOWNLOADED -> "Offline (${downloadedForReciter.size})"
                            else -> tab.label
                        },
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                    )
                }
            }
        }

        if (selectedTab == QuranTab.BOOKMARKS) {
            if (bookmarks.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = "No saved bookmarks yet",
                        message = "Open any Surah and tap the bookmark icon on a verse to save it here for reflection.",
                    )
                }
            } else {
                items(bookmarks, key = { "${it.surahNumber}:${it.ayahNumber}" }) { bm ->
                    BouncyCard(
                        onClick = { onOpenSurah(bm.surahNumber) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    "${bm.surahName} • Ayah ${bm.ayahNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = salahColors.goldAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = bm.arabicSnippet,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    textDirection = TextDirection.Rtl,
                                    lineHeight = 36.sp,
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = bm.translationSnippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        } else if (selectedTab == QuranTab.DOWNLOADED && filteredSurahs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.OfflinePin,
                    title = "No offline recitations yet",
                    message = "Tap the download icon next to any Surah to save its MP3 recitation for offline playback.",
                )
            }
        } else {
            items(filteredSurahs, key = { it.number }) { surah ->
                val dlKey = "${prefs.selectedReciter.id}:${surah.number}"
                val dlProgress = audioState.downloadingProgress[dlKey]
                val offlineEntry = downloadedForReciter[surah.number]
                val isPlayingThis = audioState.activeSurahNumber == surah.number &&
                    audioState.activeReciter == prefs.selectedReciter &&
                    audioState.isPlaying

                SurahListRow(
                    surah = surah,
                    isPlaying = isPlayingThis,
                    isOfflineReady = offlineEntry != null,
                    downloadProgress = dlProgress,
                    onOpen = { onOpenSurah(surah.number) },
                    onPlayPause = { onPlayOrToggleSurah(surah.number) },
                    onDownload = { onDownloadSurah(surah.number) },
                    onDeleteOffline = { offlineEntry?.let(onDeleteOfflineAudio) },
                    modifier = Modifier.widthIn(max = 600.dp),
                )
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun SurahListRow(
    surah: SurahSummary,
    isPlaying: Boolean,
    isOfflineReady: Boolean,
    downloadProgress: Float?,
    onOpen: () -> Unit,
    onPlayPause: () -> Unit,
    onDownload: () -> Unit,
    onDeleteOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val salahColors = LocalSalahColors.current
    BouncyCard(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("surah_row_${surah.number}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${surah.number}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.nameEnglish,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (surah.hasBundledText) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = salahColors.goldContainer,
                        ) {
                            Text(
                                text = "Offline",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = salahColors.onGoldAccent,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "${surah.meaningEnglish} • ${surah.ayahCount} ayahs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = surah.nameArabic,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 2.dp),
            )

            // Play button
            val playCd = stringResource(R.string.cd_play_pause)
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.semantics { contentDescription = "$playCd ${surah.nameEnglish}" },
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Download / Offline status
            if (downloadProgress != null) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                    )
                }
            } else if (isOfflineReady) {
                val delCd = stringResource(R.string.cd_delete_offline)
                IconButton(
                    onClick = onDeleteOffline,
                    modifier = Modifier.semantics { contentDescription = delCd },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = salahColors.onTimeGreen,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                val dlCd = stringResource(R.string.cd_download_offline)
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.semantics { contentDescription = "$dlCd ${surah.nameEnglish}" },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SurahReaderView(
    surahNumber: Int,
    prefs: UserPreferences,
    readerState: ReaderState,
    audioState: AudioPlayerState,
    bookmarks: List<BookmarkEntity>,
    offlineAudio: List<OfflineAudioEntity>,
    onBack: () -> Unit,
    onPlayOrToggle: () -> Unit,
    onDownload: () -> Unit,
    onSelectTranslation: (QuranTranslation) -> Unit,
    onArabicFontSizeChange: (Float) -> Unit,
    onToggleTransliteration: (Boolean) -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onToggleBookmark: (AyahItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val salahColors = LocalSalahColors.current
    val surah = remember(surahNumber) { ALL_SURAHS.firstOrNull { it.number == surahNumber } }
    var showReadingTools by remember { mutableStateOf(false) }

    val isDownloaded = offlineAudio.any {
        it.surahNumber == surahNumber && it.reciterId == prefs.selectedReciter.id
    }
    val dlProgress = audioState.downloadingProgress["${prefs.selectedReciter.id}:$surahNumber"]
    val isPlayingThis = audioState.activeSurahNumber == surahNumber && audioState.isPlaying

    Column(modifier = modifier.fillMaxSize()) {
        // Reader Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val backCd = stringResource(R.string.cd_back)
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.semantics { contentDescription = backCd },
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = surah?.nameEnglish ?: "Surah $surahNumber",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = "${surah?.revelationType ?: ""} • ${surah?.ayahCount ?: 0} verses",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { showReadingTools = !showReadingTools }) {
                        Icon(
                            Icons.Rounded.Tune,
                            contentDescription = "Reading tools",
                            tint = if (showReadingTools) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (dlProgress != null) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(progress = { dlProgress }, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                    } else if (!isDownloaded) {
                        IconButton(onClick = onDownload) {
                            Icon(Icons.Rounded.Download, contentDescription = "Download offline")
                        }
                    } else {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.OfflinePin, contentDescription = "Saved offline", tint = salahColors.onTimeGreen)
                        }
                    }
                    IconButton(onClick = onPlayOrToggle) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play recitation",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                // Expandable Reading Tools Panel
                AnimatedVisibility(visible = showReadingTools) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("Translation", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuranTranslation.entries.forEach { t ->
                                CutePillChip(
                                    label = t.label,
                                    selected = prefs.selectedTranslation == t,
                                    onClick = { onSelectTranslation(t) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Arabic size (${prefs.arabicFontSizeSp.toInt()}sp)", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = prefs.arabicFontSizeSp,
                                onValueChange = onArabicFontSizeChange,
                                valueRange = 20f..40f,
                                modifier = Modifier.width(180.dp),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Show transliteration", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.showTransliteration, onCheckedChange = onToggleTransliteration)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Show translation", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.showTranslation, onCheckedChange = onToggleTranslation)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        when {
            readerState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Loading Surah...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            readerState.error != null -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "Text needs internet once",
                        message = readerState.error,
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Bismillah Header
                    if (surahNumber != 1 && surahNumber != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                            )
                        }
                    }

                    items(readerState.ayahs, key = { it.numberInSurah }) { ayah ->
                        val bookmarked = bookmarks.any {
                            it.surahNumber == surahNumber && it.ayahNumber == ayah.numberInSurah
                        }
                        val transText = ayah.translations[prefs.selectedTranslation]
                            ?: ayah.translations.values.firstOrNull().orEmpty()

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleBookmark(ayah) }) {
                                            Icon(
                                                imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = stringResource(R.string.cd_bookmark_verse),
                                                tint = if (bookmarked) salahColors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val shareBody = "${ayah.arabic}\n\n$transText\n— ${surah?.nameEnglish ?: "Quran"} ${surahNumber}:${ayah.numberInSurah}"
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share Ayah"))
                                            },
                                        ) {
                                            Icon(
                                                Icons.Rounded.Share,
                                                contentDescription = stringResource(R.string.cd_share_verse),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = ayah.arabic,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = prefs.arabicFontSizeSp.sp,
                                        lineHeight = (prefs.arabicFontSizeSp * 1.85f).sp,
                                        textDirection = TextDirection.Rtl,
                                    ),
                                    textAlign = TextAlign.End,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                if (prefs.showTransliteration && ayah.transliteration.isNotBlank()) {
                                    Text(
                                        text = ayah.transliteration,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                if (prefs.showTranslation && transText.isNotBlank()) {
                                    Text(
                                        text = transText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(84.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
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
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
