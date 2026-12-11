package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AllahName
import com.example.data.NoorStaticData
import com.example.ui.theme.*

// ---------------------------------------------------------------------
// 1. Quran Section Layout (Preserved & Upgraded to Luxury Emerald-Gold)
// ---------------------------------------------------------------------

@Composable
fun QuranScreen(viewModel: NoorViewModel) {
    val activeSurah = viewModel.selectedSurahHeader
    val strings by viewModel.strings.collectAsStateWithLifecycle()

    if (activeSurah != null) {
        BackHandler { viewModel.selectSurah(null) }
    }

    AnimatedContent(
        targetState = activeSurah,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "QuranPanelAnimation"
    ) { targetSurah ->
        if (targetSurah == null) {
            Column(modifier = Modifier.fillMaxSize()) {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    cornerRadius = 20.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${strings.qaQuran} • القرآن الكريم",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryGold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.quranQuery,
                            onValueChange = { viewModel.quranQuery = it },
                            placeholder = { Text("Search Surah (English / Urdu)...", color = CreamMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_search_bar"),
                            leadingIcon = { Icon(Icons.Default.Search, "Search", tint = LuxuryGold) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedContainerColor = EmeraldMainBg.copy(alpha = 0.65f),
                                unfocusedContainerColor = EmeraldMainBg.copy(alpha = 0.45f),
                                focusedBorderColor = LuxuryGold,
                                unfocusedBorderColor = LuxuryGoldMuted
                            )
                        )
                    }
                }

                val query = viewModel.quranQuery.trim()
                val filteredSurahs = if (query.isEmpty()) {
                    NoorStaticData.surahsList
                } else {
                    NoorStaticData.surahsList.filter {
                        it.nameUrdu.contains(query) ||
                            it.nameEnglish.contains(query, ignoreCase = true) ||
                            it.nameArabic.contains(query)
                    }
                }

                if (filteredSurahs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No Surah found", style = MaterialTheme.typography.titleLarge, color = SoftCream)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredSurahs) { surah ->
                            LuxuryIslamicCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.selectSurah(surah) },
                                cornerRadius = 16.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .background(LuxuryGold.copy(alpha = 0.16f), CircleShape)
                                                .border(1.dp, LuxuryGold.copy(alpha = 0.5f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = surah.number.toString(),
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = LuxuryGold
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = surah.nameEnglish,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = PureWhite
                                                )
                                            )
                                            Text(
                                                text = "${surah.revelationType} • ${surah.verseCount} آیات",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CreamMuted
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = surah.nameArabic,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = LuxuryGoldSoft
                                            )
                                        )
                                        Text(
                                            text = surah.nameUrdu,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftCream
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val verses = NoorStaticData.surahVerses[targetSurah.number]
            val bookmarkList by viewModel.allBookmarks.collectAsStateWithLifecycle()

            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldSecondaryBg)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.selectSurah(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = LuxuryGold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = targetSurah.nameUrdu,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        )
                        Text(
                            text = "${targetSurah.nameEnglish} • ${targetSurah.revelationType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGoldSoft
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(LuxuryGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = targetSurah.number.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldMainBg
                        )
                    }
                }

                if (verses.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmiriFontFamily),
                                color = LuxuryGold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Text(
                                text = "جاری ورژن میں اس سورہ مبارکہ کا تلاوت ٹیکسٹ جلد دستیاب ہو گا۔ تب تک آپ الفاتحہ، العصر، الکوثر، الکافرون، الاخلاص، الفلق، الناس اور القدر پڑھ سکتے ہیں۔",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftCream,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (targetSurah.number != 1) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        color = LuxuryGold
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        items(verses) { verse ->
                            val isBookmarked = bookmarkList.any {
                                it.surahNumber == targetSurah.number && it.verseNumber == verse.number
                            }
                            LuxuryIslamicCard(cornerRadius = 16.dp) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = LuxuryGold.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = "${targetSurah.number}:${verse.number}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = LuxuryGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                viewModel.toggleBookmark(
                                                    surahNumber = targetSurah.number,
                                                    verseNumber = verse.number,
                                                    arabic = verse.textArabic,
                                                    urdu = verse.textUrdu,
                                                    nameUrdu = targetSurah.nameUrdu
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
                                                contentDescription = "Bookmark",
                                                tint = if (isBookmarked) LuxuryGold else CreamMuted
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = verse.textArabic,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            color = PureWhite,
                                            lineHeight = 42.sp
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = verse.textUrdu,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = SoftCream),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Right
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Audio Player
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    containerColor = EmeraldCardSurface,
                    borderColor = LuxuryGold.copy(alpha = 0.5f),
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {
                                viewModel.audioSpeed = when (viewModel.audioSpeed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    else -> 1.0f
                                }
                            }) {
                                Text("${viewModel.audioSpeed}x", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("صوتی تلاوت", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                                Text(viewModel.selectedReciter, style = MaterialTheme.typography.labelSmall, color = LuxuryGoldSoft)
                            }
                            IconButton(onClick = {
                                viewModel.selectedReciter = if (viewModel.selectedReciter.contains("السدیس")) {
                                    "قاری عبدالقادر المجد"
                                } else {
                                    "قاری عبدالرحمن السدیس"
                                }
                            }) {
                                Icon(Icons.Default.SwitchAccount, "Switch Reciter", tint = LuxuryGold)
                            }
                        }

                        Slider(
                            value = viewModel.audioProgress,
                            onValueChange = { viewModel.audioProgress = it },
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = LuxuryGold,
                                activeTrackColor = LuxuryGold,
                                inactiveTrackColor = EmeraldMainBg
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.audioProgress = 0f }) {
                                Icon(Icons.Default.SkipPrevious, "Restart", tint = PureWhite)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            IconButton(
                                onClick = { viewModel.toggleQuranAudio() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(LuxuryGold, CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (viewModel.isAudioPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = EmeraldMainBg
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            IconButton(onClick = { viewModel.audioProgress = 1.0f }) {
                                Icon(Icons.Default.SkipNext, "Forward End", tint = PureWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 2. Digital Tasbeeh Counter Layout (Preserved & Upgraded)
// ---------------------------------------------------------------------

@Composable
fun TasbeehScreen(viewModel: NoorViewModel) {
    val logsList by viewModel.allTasbeehs.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "${strings.qaTasbeeh} • ڈیجیٹل تسبیح",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    color = LuxuryGold,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        // Preset Zikrs
        item {
            val defaultZikrs = listOf("سبحان اللہ", "الحمد للہ", "اللہ اکبر", "استغفر اللہ", "لا إله إلا الله")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(defaultZikrs) { name ->
                    val isSelected = viewModel.activeZikrName == name
                    Surface(
                        onClick = { viewModel.selectZikr(name) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) LuxuryGold else EmeraldSecondaryBg,
                        border = BorderStroke(1.dp, if (isSelected) LuxuryGold else LuxuryGoldMuted)
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) EmeraldMainBg else PureWhite
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Custom Zikr Input
        item {
            LuxuryIslamicCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.customZikrInput,
                        onValueChange = { viewModel.customZikrInput = it },
                        placeholder = { Text("Custom Zikr...", color = CreamMuted) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_zikr_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = LuxuryGoldMuted
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.addCustomZikr() },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = EmeraldMainBg)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Central Tactile Dial
        item {
            var showCelebration by remember { mutableStateOf(false) }
            var previousCount by remember { mutableStateOf(0) }

            LaunchedEffect(viewModel.currentTasbeehCount) {
                if (viewModel.currentTasbeehCount == 0 && previousCount >= viewModel.tasbeehTarget - 1 && previousCount > 0) {
                    showCelebration = true
                }
                previousCount = viewModel.currentTasbeehCount
            }

            if (showCelebration) {
                AlertDialog(
                    onDismissRequest = { showCelebration = false },
                    containerColor = EmeraldSecondaryBg,
                    confirmButton = {
                        TextButton(onClick = { showCelebration = false }) {
                            Text("الحمد لله", color = LuxuryGold, fontWeight = FontWeight.Bold)
                        }
                    },
                    title = {
                        Text("ماشاء اللہ! ہدف مکمل ہوا", color = LuxuryGold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    },
                    text = {
                        Text(
                            text = "${viewModel.activeZikrName} (${viewModel.tasbeehTarget})",
                            color = PureWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                )
            }

            LuxuryIslamicCard(borderColor = LuxuryGold.copy(alpha = 0.45f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Vibration, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = settings.tasbeehVibrationEnabled,
                                onCheckedChange = { viewModel.setTasbeehVibration(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldMainBg, checkedTrackColor = LuxuryGold)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = settings.tasbeehSoundEnabled,
                                onCheckedChange = { viewModel.setTasbeehSound(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldMainBg, checkedTrackColor = LuxuryGold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = viewModel.activeZikrName,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = AmiriFontFamily,
                            color = LuxuryGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    val view = LocalView.current
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()
                    val dialScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.92f else 1f,
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f),
                        label = "dial_spring"
                    )
                    val progress = (viewModel.currentTasbeehCount.toFloat() / viewModel.tasbeehTarget.toFloat()).coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = spring(stiffness = 300f),
                        label = "ring_progress"
                    )

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = EmeraldMainBg,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = LuxuryGold,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(172.dp)
                                .graphicsLayer {
                                    scaleX = dialScale
                                    scaleY = dialScale
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(EmeraldLightSurface, EmeraldMainBg)
                                    )
                                )
                                .border(3.dp, LuxuryGold.copy(alpha = 0.65f), CircleShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        if (settings.tasbeehSoundEnabled) {
                                            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                        }
                                        viewModel.incrementTasbeeh()
                                    }
                                )
                                .testTag("tasbeeh_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = viewModel.currentTasbeehCount.toString(),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = PlusJakartaFontFamily,
                                        fontSize = 52.sp,
                                        color = PureWhite,
                                        fontWeight = FontWeight.Black
                                    )
                                )
                                Text(
                                    text = "/${viewModel.tasbeehTarget}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LuxuryGold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100).forEach { preset ->
                            FilterChip(
                                selected = viewModel.tasbeehTarget == preset,
                                onClick = {
                                    viewModel.tasbeehTarget = preset
                                    viewModel.currentTasbeehCount = 0
                                },
                                label = {
                                    Text(
                                        preset.toString(),
                                        color = if (viewModel.tasbeehTarget == preset) EmeraldMainBg else PureWhite
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LuxuryGold,
                                    containerColor = EmeraldMainBg
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.resetTasbeeh() },
                            border = BorderStroke(1.dp, LuxuryGoldMuted),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftCream)
                        ) {
                            Icon(Icons.Default.Refresh, "Reset", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset")
                        }
                        Button(
                            onClick = { viewModel.saveTasbeehLog() },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = EmeraldMainBg),
                            modifier = Modifier.testTag("save_tasbeeh_btn")
                        ) {
                            Icon(Icons.Default.Save, "Save", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Saved Logs History
        item {
            Text(
                text = "Zikr History",
                style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold, fontWeight = FontWeight.Bold)
            )
        }

        if (logsList.isEmpty()) {
            item {
                Text("No saved Tasbeeh logs yet.", color = CreamMuted, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(logsList) { log ->
                LuxuryIslamicCard(cornerRadius = 14.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(log.zikrName, style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, color = PureWhite, fontWeight = FontWeight.Bold))
                            Text("Total: ${log.totalDone}", style = MaterialTheme.typography.labelSmall, color = LuxuryGoldSoft)
                        }
                        IconButton(onClick = { viewModel.deleteTasbeehLog(log.id) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color(0xFFE57373))
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 3. Quiz Mode Layout (Preserved & Upgraded)
// ---------------------------------------------------------------------

@Composable
fun QuizScreen(viewModel: NoorViewModel) {
    val quizHistList by viewModel.quizHistory.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()

    if (viewModel.isQuizActive) {
        BackHandler { viewModel.isQuizActive = false }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "${strings.navQuiz} • اسلامی کوئز",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    color = LuxuryGold,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        if (!viewModel.isQuizActive) {
            item {
                val categoriesList = listOf(
                    "قرآن پاک" to Icons.Default.MenuBook,
                    "انبیاء کرام" to Icons.Default.AccountCircle,
                    "اسلامی تاریخ" to Icons.Default.Timeline
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoriesList.forEach { (cat, icon) ->
                        val selected = viewModel.quizCategory == cat
                        LuxuryIslamicCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.quizCategory = cat },
                            containerColor = if (selected) EmeraldLightSurface else EmeraldSecondaryBg,
                            borderColor = if (selected) LuxuryGold else LuxuryGoldMuted,
                            cornerRadius = 14.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(icon, cat, tint = LuxuryGold, modifier = Modifier.size(26.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(cat, style = MaterialTheme.typography.labelLarge, color = PureWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Easy", "Medium", "Hard").forEach { lvl ->
                        val selected = viewModel.quizLevel == lvl
                        Button(
                            onClick = { viewModel.quizLevel = lvl },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selected) LuxuryGold else EmeraldSecondaryBg,
                                contentColor = if (selected) EmeraldMainBg else PureWhite
                            )
                        ) {
                            Text(lvl, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { viewModel.startQuiz(viewModel.quizCategory, viewModel.quizLevel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_quiz_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = EmeraldMainBg)
                ) {
                    Text("Start Quiz", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
            }

            items(quizHistList.take(5)) { record ->
                LuxuryIslamicCard(cornerRadius = 14.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(record.category, color = PureWhite, fontWeight = FontWeight.Bold)
                            Text(record.level, color = CreamMuted, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("${record.score}/${record.totalQuestions}", color = LuxuryGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        } else {
            val question = viewModel.activeQuizQuestions.getOrNull(viewModel.currentQuestionIndex)
            if (question != null) {
                item {
                    LuxuryIslamicCard {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Q ${viewModel.currentQuestionIndex + 1}/${viewModel.activeQuizQuestions.size}", color = LuxuryGold, fontWeight = FontWeight.Bold)
                                Text("Score: ${viewModel.quizScore}", color = LuxuryGoldSoft, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.titleLarge.copy(color = PureWhite, fontWeight = FontWeight.Bold),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                }

                items(question.options.size) { optIdx ->
                    val optionLabel = question.options[optIdx]
                    val hasAnswered = viewModel.isAnswered
                    val userSelected = viewModel.selectedOptionIndex == optIdx
                    val isCorrect = viewModel.activeCorrectOptionIndex == optIdx
                    val borderCol = when {
                        hasAnswered && isCorrect -> LuxuryGold
                        hasAnswered && userSelected && !isCorrect -> Color(0xFFE57373)
                        else -> LuxuryGoldMuted
                    }
                    LuxuryIslamicCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.submitAnswer(optIdx) }
                            .testTag("quiz_option_$optIdx"),
                        borderColor = borderCol,
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasAnswered && isCorrect) {
                                Icon(Icons.Default.CheckCircle, "Correct", tint = LuxuryGold)
                            } else if (hasAnswered && userSelected) {
                                Icon(Icons.Default.Cancel, "Wrong", tint = Color(0xFFE57373))
                            } else {
                                Spacer(modifier = Modifier.size(20.dp))
                            }
                            Text(optionLabel, color = PureWhite, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (viewModel.isAnswered) {
                    item {
                        Button(
                            onClick = { viewModel.nextQuizStep() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_next_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = EmeraldMainBg)
                        ) {
                            Text(
                                text = if (viewModel.currentQuestionIndex == viewModel.activeQuizQuestions.lastIndex) "Finish Quiz" else "Next Question",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------
// 4. Islamic Knowledge Hub (99 Names, Prophets, Duas, Guides)
// ---------------------------------------------------------------------

@Composable
fun KnowledgeScreen(viewModel: NoorViewModel) {
    val activeTab = viewModel.knowledgeSubTab

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = when (activeTab) {
                "names" -> 0
                "prophets" -> 1
                "duas" -> 2
                else -> 3
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = LuxuryGold
        ) {
            Tab(selected = activeTab == "names", onClick = { viewModel.knowledgeSubTab = "names" }) {
                Text("99 Names", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Tab(selected = activeTab == "prophets", onClick = { viewModel.knowledgeSubTab = "prophets" }) {
                Text("Prophets", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Tab(selected = activeTab == "duas", onClick = { viewModel.knowledgeSubTab = "duas" }) {
                Text("Duas", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, maxLines = 1)
            }
            Tab(selected = activeTab == "guides", onClick = { viewModel.knowledgeSubTab = "guides" }) {
                Text("Guides", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        when (activeTab) {
            "names" -> AllahNamesGrid()
            "prophets" -> ProphetsListView(viewModel)
            "duas" -> DuasListView(viewModel)
            else -> GuidesListView()
        }
    }
}

@Composable
private fun AllahNamesGrid() {
    var detailDialogName by remember { mutableStateOf<AllahName?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(NoorStaticData.allahNames) { name ->
                LuxuryIslamicCard(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable { detailDialogName = name },
                    cornerRadius = 14.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${name.id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGold
                        )
                        Text(
                            text = name.nameArabic,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = name.nameUrdu,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        detailDialogName?.let { name ->
            Dialog(onDismissRequest = { detailDialogName = null }) {
                LuxuryIslamicCard(cornerRadius = 22.dp, borderColor = LuxuryGold) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = name.nameArabic,
                            style = MaterialTheme.typography.displayLarge.copy(fontFamily = AmiriFontFamily, fontSize = 44.sp),
                            color = LuxuryGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(name.nameUrdu, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(name.meaningUrdu, style = MaterialTheme.typography.bodyLarge, color = SoftCream, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { detailDialogName = null },
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = EmeraldMainBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Close", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProphetsListView(viewModel: NoorViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(NoorStaticData.prophetsList) { story ->
            val expanded = viewModel.selectedProphetName == story.name
            LuxuryIslamicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectedProphetName = story.name }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(story.name, style = MaterialTheme.typography.titleMedium.copy(color = LuxuryGold, fontWeight = FontWeight.Bold))
                        Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = LuxuryGold)
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(story.summary, style = MaterialTheme.typography.bodyMedium.copy(color = PureWhite))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(story.keyLesson, style = MaterialTheme.typography.bodySmall.copy(color = LuxuryGoldSoft))
                    }
                }
            }
        }
    }
}

@Composable
private fun DuasListView(viewModel: NoorViewModel) {
    val categories = listOf("روزمرہ", "قرآنی دعا", "علم و حکمت", "مغفرت", "مسجد")
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = viewModel.selectedDuaCategory == category
                Surface(
                    onClick = { viewModel.selectedDuaCategory = category },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) LuxuryGold else EmeraldSecondaryBg,
                    border = BorderStroke(1.dp, if (isSelected) LuxuryGold else LuxuryGoldMuted)
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) EmeraldMainBg else PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        val filtered = NoorStaticData.duasList.filter { it.category == viewModel.selectedDuaCategory }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered) { dua ->
                LuxuryIslamicCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(dua.title, style = MaterialTheme.typography.titleMedium.copy(color = LuxuryGold, fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dua.arabic,
                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = AmiriFontFamily, fontSize = 22.sp, color = PureWhite),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(dua.translation, style = MaterialTheme.typography.bodyMedium.copy(color = SoftCream), modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidesListView() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LuxuryIslamicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("عمرہ اور حج کا آسان طریقہ", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold, fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        "1. میقات سے احرام باندھنا اور تلبیہ کہنا۔",
                        "2. مسجد الحرام میں داخل ہونا اور کعبہ شریف کا طواف کرنا۔",
                        "3. مقامِ ابراہیم پر دو رکعت نماز طواف ادا کرنا۔",
                        "4. صفا اور مروہ پہاڑیوں کے درمیان سعی کرنا۔",
                        "5. حلق یا قصر کروانا۔"
                    ).forEach { step ->
                        Text(step, color = SoftCream, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }
        item {
            LuxuryIslamicCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("رمضان المبارک کے بنیادی ارکان", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold, fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        "1. سحری کرنا اور روزے کی نیت کرنا۔",
                        "2. تمام لایعنی کاموں اور غیبت سے پرہیز کرنا۔",
                        "3. وقتِ افطار پر دعا پڑھ کر روزہ افطار کرنا۔",
                        "4. نمازِ تراویح اور شبِ قدر میں قیام کرنا۔",
                        "5. عید الفطر سے قبل صدقہ فطر ادا کرنا۔"
                    ).forEach { step ->
                        Text(step, color = SoftCream, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }
    }
}
