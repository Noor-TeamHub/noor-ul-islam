package com.example.ui

import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.NoorStaticData
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(viewModel: NoorViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val strings by viewModel.strings.collectAsStateWithLifecycle()
    val prayerDay by viewModel.prayerTimesDay.collectAsStateWithLifecycle()
    val countdown by viewModel.countdownText.collectAsStateWithLifecycle()
    val hijriToday by viewModel.hijriToday.collectAsStateWithLifecycle()
    val gregorianToday by viewModel.gregorianToday.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showHadithModal by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Luxury Header with Logo, Salam Greeting & Quick Settings
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_noor_logo_1796960066694),
                                contentDescription = "Noor-ul-Islam Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, LuxuryGold, CircleShape)
                                    .testTag("app_brand_logo")
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryGold,
                                        fontSize = 22.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.salamGreeting,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = SoftCream,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.activeRoute = "settings" },
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                )
                                .border(1.dp, LuxuryGoldMuted, CircleShape)
                                .testTag("home_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = strings.navSettings,
                                tint = LuxuryGold
                            )
                        }
                    }
                }
            }

            // 2. Hero Mosque & Crescent Banner with Dates + Live Next Prayer Countdown
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 24.dp,
                    borderColor = LuxuryGold.copy(alpha = 0.45f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 215.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mosque_crescent_hero_1796960069910),
                            contentDescription = "Mosque and Crescent Illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            EmeraldSecondaryBg.copy(alpha = 0.72f),
                                            EmeraldMainBg.copy(alpha = 0.65f),
                                            EmeraldSecondaryBg.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Row: Location & Dates
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hijriToday.formatted(settings.languageCode),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = LuxuryGoldSoft
                                        )
                                    )
                                    Text(
                                        text = gregorianToday,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = SoftCream.copy(alpha = 0.9f)
                                        )
                                    )
                                }

                                Surface(
                                    onClick = {
                                        viewModel.namazSubTab = 0
                                        viewModel.activeRoute = "namaz"
                                    },
                                    shape = RoundedCornerShape(50.dp),
                                    color = EmeraldSecondaryBg.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Location",
                                            tint = LuxuryGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = prayerDay.location.displayName(settings.languageCode),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = PureWhite,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Bottom Row: Next Prayer & Live Countdown
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = EmeraldSecondaryBg.copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .border(1.dp, LuxuryGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.nextPrayer.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CreamMuted,
                                            letterSpacing = 0.8.sp
                                        )
                                    )
                                    Text(
                                        text = "${strings.prayerName(prayerDay.nextPrayerKey)} • ${prayerDay.nextPrayerFormatted}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = PureWhite
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = strings.timeRemaining,
                                        style = MaterialTheme.typography.labelSmall.copy(color = CreamMuted)
                                    )
                                    Text(
                                        text = countdown,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = LuxuryGold
                                        ),
                                        modifier = Modifier.testTag("home_next_prayer_countdown")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Rajasthan Prayer Timings Strip
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable {
                            viewModel.namazSubTab = 0
                            viewModel.activeRoute = "namaz"
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.rajasthanTimings} • ${prayerDay.location.displayName(settings.languageCode)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = LuxuryGold,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = strings.rajasthanTimings,
                                tint = LuxuryGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val fivePrayers = prayerDay.slots.filter { it.isMandatoryPrayer }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fivePrayers.forEach { slot ->
                                val isNext = slot.key == prayerDay.nextPrayerKey
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            color = if (isNext) LuxuryGold.copy(alpha = 0.18f) else EmeraldMainBg.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isNext) LuxuryGold else LuxuryGold.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = strings.prayerName(slot.key),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) LuxuryGoldSoft else SoftCream
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = slot.formattedTime.replace(" AM", "a").replace(" PM", "p"),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaFontFamily,
                                            color = if (isNext) PureWhite else CreamMuted,
                                            fontSize = 10.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Quick Access 8-Card Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = strings.quickAccess,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = LuxuryGold
                        ),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    val quickItems = listOf(
                        QuickAccessSpec(strings.qaQuran, Icons.Default.MenuBook, "qa_quran") {
                            viewModel.activeRoute = "quran"
                        },
                        QuickAccessSpec(strings.qaTasbeeh, Icons.Default.Fingerprint, "qa_tasbeeh") {
                            viewModel.activeRoute = "tasbeeh"
                        },
                        QuickAccessSpec(strings.qaNamazGuide, Icons.Default.Mosque, "qa_namaz_guide") {
                            viewModel.namazSubTab = 2
                            viewModel.activeRoute = "namaz"
                        },
                        QuickAccessSpec(strings.qaQibla, Icons.Default.Explore, "qa_qibla") {
                            viewModel.namazSubTab = 1
                            viewModel.activeRoute = "namaz"
                        },
                        QuickAccessSpec(strings.qaCalendar, Icons.Default.CalendarMonth, "qa_calendar") {
                            viewModel.activeRoute = "calendar"
                        },
                        QuickAccessSpec(strings.qaDailyDuas, Icons.Default.VolunteerActivism, "qa_duas") {
                            viewModel.knowledgeSubTab = "duas"
                            viewModel.activeRoute = "knowledge"
                        },
                        QuickAccessSpec(strings.qaNames99, Icons.Default.AutoAwesome, "qa_names99") {
                            viewModel.knowledgeSubTab = "names"
                            viewModel.activeRoute = "knowledge"
                        },
                        QuickAccessSpec(strings.qaHadith, Icons.Default.FormatQuote, "qa_hadith") {
                            showHadithModal = true
                        }
                    )

                    quickItems.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { item ->
                                QuickAccessTile(
                                    title = item.title,
                                    icon = item.icon,
                                    testTag = item.tag,
                                    modifier = Modifier.weight(1f),
                                    onClick = item.onClick
                                )
                            }
                        }
                    }
                }
            }

            // 5. Today's Prayer Tracker (Preserved)
            item {
                val tracker = viewModel.prayerTrackerStateByDay.value
                val prayedCount = tracker.values.count { it }
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .animateContentSize()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.dailyPrayerTracker} ($prayedCount/5)",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryGold
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = strings.dailyPrayerTracker,
                                tint = LuxuryGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { prayedCount / 5f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = LuxuryGold,
                            trackColor = EmeraldMainBg
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha").forEach { key ->
                                val isChecked = tracker[key] ?: false
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isChecked) LuxuryGold.copy(alpha = 0.22f) else EmeraldMainBg.copy(alpha = 0.55f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isChecked) LuxuryGold else LuxuryGoldMuted,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.togglePrayerChecked(key) }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = strings.prayerName(key),
                                        tint = if (isChecked) LuxuryGold else CreamMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.prayerName(key),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isChecked) PureWhite else SoftCream,
                                            fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Verse of the Day Card (Preserved with Luxury Styling)
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.verseOfTheDay,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryGold
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = strings.verseOfTheDay,
                                tint = LuxuryGold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = viewModel.dailyVerse.textArabic,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = AmiriFontFamily,
                                color = PureWhite,
                                textAlign = TextAlign.Center,
                                lineHeight = 40.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = viewModel.dailyVerse.textUrdu,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SoftCream,
                                textAlign = TextAlign.Right
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(
                                        AnnotatedString("${viewModel.dailyVerse.textArabic}\n${viewModel.dailyVerse.textUrdu}")
                                    )
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Verse copied to clipboard")
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, "Copy Verse", tint = LuxuryGold)
                            }
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${viewModel.dailyVerse.textArabic}\n${viewModel.dailyVerse.textUrdu}\n(Noor-ul-Islam)"
                                        )
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share"))
                                }
                            ) {
                                Icon(Icons.Default.Share, "Share Verse", tint = LuxuryGold)
                            }
                        }
                    }
                }
            }

            // 7. Hadith of the Day Card
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.hadithOfTheDay,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryGold
                                )
                            )
                            IconButton(onClick = { viewModel.nextHadith() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Next Hadith",
                                    tint = LuxuryGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = viewModel.dailyHadith.narration,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AmiriFontFamily,
                                color = PureWhite,
                                lineHeight = 28.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = viewModel.dailyHadith.reference,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = LuxuryGoldSoft,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // 8. Islamic Quiz Challenge Shortcut (Preserved Feature)
            item {
                LuxuryIslamicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { viewModel.activeRoute = "quiz" }
                        .testTag("home_quiz_shortcut"),
                    borderColor = LuxuryGold.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(LuxuryGold.copy(alpha = 0.16f), CircleShape)
                                    .border(1.dp, LuxuryGold.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EmojiEvents, strings.navQuiz, tint = LuxuryGold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${strings.navQuiz} • اسلامی کوئز",
                                    style = MaterialTheme.typography.titleMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Test your Islamic knowledge & earn badges",
                                    style = MaterialTheme.typography.bodySmall.copy(color = CreamMuted)
                                )
                            }
                        }
                        Icon(Icons.Default.ChevronRight, strings.navQuiz, tint = LuxuryGold)
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }

    if (showHadithModal) {
        Dialog(onDismissRequest = { showHadithModal = false }) {
            LuxuryIslamicCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                borderColor = LuxuryGold
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.hadithOfTheDay,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = LuxuryGold
                            )
                        )
                        IconButton(onClick = { viewModel.nextHadith() }) {
                            Icon(Icons.Default.Refresh, "Next Hadith", tint = LuxuryGold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = viewModel.dailyHadith.narration,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            color = PureWhite,
                            lineHeight = 30.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = viewModel.dailyHadith.reference,
                        style = MaterialTheme.typography.labelLarge.copy(color = LuxuryGoldSoft)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showHadithModal = false },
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

private data class QuickAccessSpec(
    val title: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickAccessTile(
    title: String,
    icon: ImageVector,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LuxuryIslamicCard(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        cornerRadius = 16.dp,
        borderColor = LuxuryGold.copy(alpha = 0.28f),
        elevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(LuxuryGold.copy(alpha = 0.16f), CircleShape)
                    .border(1.dp, LuxuryGold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = LuxuryGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
