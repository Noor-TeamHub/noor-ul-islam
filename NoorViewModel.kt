package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.*

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val database = NoorDatabase.getDatabase(application)
    private val repository = NoorRepository(database)
    private val prefsRepo = NoorPreferencesRepository(application)
    private val qiblaSensor = QiblaCompassSensor(application)

    // Room Persistence Flows (Preserved)
    val allBookmarks: StateFlow<List<BookmarkedVerse>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasbeehs: StateFlow<List<TasbeehLog>> = repository.allTasbeehs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizHistory: StateFlow<List<QuizRecord>> = repository.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topScores: StateFlow<List<QuizRecord>> = repository.topScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Persisted Settings Flow
    val settings: StateFlow<NoorUserSettings> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, NoorUserSettings())

    val strings: StateFlow<LocalizedStrings> = settings
        .map { AppStrings.forCode(it.languageCode) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppStrings.forCode("en"))

    // Real-time Prayer, Hijri, and Countdown Flows
    private val _prayerTimesDay = MutableStateFlow(computePrayerTimes(NoorUserSettings()))
    val prayerTimesDay: StateFlow<PrayerTimesDay> = _prayerTimesDay.asStateFlow()

    private val _countdownText = MutableStateFlow("00:00:00")
    val countdownText: StateFlow<String> = _countdownText.asStateFlow()

    private val _hijriToday = MutableStateFlow(HijriCalendarService.getHijriDate())
    val hijriToday: StateFlow<HijriDateInfo> = _hijriToday.asStateFlow()

    private val _gregorianToday = MutableStateFlow(PrayerTimeCalculator.formatGregorianDate(Calendar.getInstance(), "en"))
    val gregorianToday: StateFlow<String> = _gregorianToday.asStateFlow()

    private val _ramadanStatus = MutableStateFlow(HijriCalendarService.getRamadanStatus(0))
    val ramadanStatus: StateFlow<Pair<Boolean, Int>> = _ramadanStatus.asStateFlow()

    private val _upcomingEvents = MutableStateFlow(HijriCalendarService.getUpcomingEvents(0))
    val upcomingEvents: StateFlow<List<UpcomingIslamicEvent>> = _upcomingEvents.asStateFlow()

    // Qibla Compass & GPS State
    val compassReading: StateFlow<CompassReading> = qiblaSensor.reading

    private val _isFetchingGps = MutableStateFlow(false)
    val isFetchingGps: StateFlow<Boolean> = _isFetchingGps.asStateFlow()

    private val _gpsMessage = MutableStateFlow<String?>(null)
    val gpsMessage: StateFlow<String?> = _gpsMessage.asStateFlow()

    // Navigation & Sub-Tab State
    var activeRoute by mutableStateOf("home") // home, quran, tasbeeh, namaz, calendar, quiz, knowledge, settings
    var namazSubTab by mutableStateOf(0) // 0 = Timings, 1 = Qibla, 2 = Guide
    var knowledgeSubTab by mutableStateOf("names") // names, prophets, duas, guides

    // Home screen daily content
    var dailyQuote by mutableStateOf("")
    var dailyVerse by mutableStateOf(NoorStaticData.ayatulKursi)
    var dailyHadith by mutableStateOf(NoorStaticData.hadithsList.first())

    var prayerTrackerStateByDay = mutableStateOf(
        mapOf(
            "Fajr" to false,
            "Dhuhr" to false,
            "Asr" to false,
            "Maghrib" to false,
            "Isha" to false
        )
    )

    // Quran Section States (Preserved)
    var selectedSurahHeader by mutableStateOf<SurahHeader?>(null)
    var quranQuery by mutableStateOf("")
    var isAudioPlaying by mutableStateOf(false)
    var audioProgress by mutableStateOf(0f)
    var selectedReciter by mutableStateOf("قاری عبدالرحمن السدیس")
    var audioSpeed by mutableStateOf(1.0f)
    private var audioJob: Job? = null

    // Quiz Mode States (Preserved)
    var quizCategory by mutableStateOf("قرآن پاک")
    var quizLevel by mutableStateOf("Easy")
    var isQuizActive by mutableStateOf(false)
    var currentQuestionIndex by mutableStateOf(0)
    var activeQuizQuestions by mutableStateOf<List<QuizQuestion>>(emptyList())
    var selectedOptionIndex by mutableStateOf<Int?>(null)
    var isAnswered by mutableStateOf(false)
    var quizScore by mutableStateOf(0)
    var recentSavedScore by mutableStateOf(0)
    var activeCorrectOptionIndex by mutableStateOf<Int?>(null)

    // Digital Tasbeeh Counter States (Preserved)
    var activeZikrName by mutableStateOf("سبحان اللہ")
    var currentTasbeehCount by mutableStateOf(0)
    var customZikrInput by mutableStateOf("")
    var tasbeehTarget by mutableStateOf(33)

    // Knowledge Hub States (Preserved)
    var selectedAllahNameId by mutableStateOf<Int?>(null)
    var selectedDuaCategory by mutableStateOf("روزمرہ")
    var selectedProphetName by mutableStateOf("حضرت محمد مصطفیٰ ﷺ")

    init {
        generateDailyContent()

        viewModelScope.launch {
            settings.collect { current ->
                recalculateAllDateAndPrayerData(current)
                qiblaSensor.updateCoordinates(
                    _prayerTimesDay.value.location.latitude,
                    _prayerTimesDay.value.location.longitude
                )
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(appContext, current)
            }
        }

        // Live 1-second countdown and midnight auto-rollover loop
        viewModelScope.launch {
            var lastDateKey = PrayerAlarmScheduler.formatDateKey(Calendar.getInstance())
            while (isActive) {
                val now = Calendar.getInstance()
                val currentSettings = settings.value
                val currentDateKey = PrayerAlarmScheduler.formatDateKey(now)
                val currentDayTimes = _prayerTimesDay.value

                if (currentDateKey != lastDateKey || now.timeInMillis >= currentDayTimes.nextPrayerTriggerMillis) {
                    lastDateKey = currentDateKey
                    recalculateAllDateAndPrayerData(currentSettings)
                }

                val remaining = _prayerTimesDay.value.nextPrayerTriggerMillis - System.currentTimeMillis()
                _countdownText.value = PrayerTimeCalculator.formatCountdown(remaining)
                delay(1000L)
            }
        }
    }

    private fun computePrayerTimes(current: NoorUserSettings): PrayerTimesDay {
        val location = PrayerAlarmScheduler.resolveLocation(current)
        val method = CalculationMethod.fromId(current.calculationMethodId)
        val juristic = AsrJuristicMethod.fromId(current.juristicMethodId)
        return PrayerTimeCalculator.calculateForDate(location, Calendar.getInstance(), method, juristic)
    }

    private fun recalculateAllDateAndPrayerData(current: NoorUserSettings) {
        _prayerTimesDay.value = computePrayerTimes(current)
        val now = Calendar.getInstance()
        _hijriToday.value = HijriCalendarService.getHijriDate(now, current.hijriAdjustmentDays)
        _gregorianToday.value = PrayerTimeCalculator.formatGregorianDate(now, current.languageCode)
        _ramadanStatus.value = HijriCalendarService.getRamadanStatus(current.hijriAdjustmentDays)
        _upcomingEvents.value = HijriCalendarService.getUpcomingEvents(current.hijriAdjustmentDays)
        val remaining = _prayerTimesDay.value.nextPrayerTriggerMillis - System.currentTimeMillis()
        _countdownText.value = PrayerTimeCalculator.formatCountdown(remaining)
    }

    private fun generateDailyContent() {
        dailyQuote = NoorStaticData.dailyQuotes.random()
        val randomSurahId = listOf(1, 103, 108, 109, 112, 113, 114).random()
        val verses = NoorStaticData.surahVerses[randomSurahId]
        dailyVerse = if (!verses.isNullOrEmpty()) verses.random() else NoorStaticData.ayatulKursi
        dailyHadith = NoorStaticData.hadithsList.random()
    }

    fun nextHadith() {
        val idx = NoorStaticData.hadithsList.indexOf(dailyHadith)
        dailyHadith = NoorStaticData.hadithsList[(idx + 1) % NoorStaticData.hadithsList.size]
        hapticFeedback()
    }

    // Compass lifecycle
    fun startCompass() {
        qiblaSensor.updateCoordinates(
            _prayerTimesDay.value.location.latitude,
            _prayerTimesDay.value.location.longitude
        )
        qiblaSensor.start()
    }

    fun stopCompass() {
        qiblaSensor.stop()
    }

    // GPS Location
    fun refreshGpsLocation() {
        if (!LocationHelper.hasLocationPermission(appContext)) return
        viewModelScope.launch {
            _isFetchingGps.value = true
            _gpsMessage.value = null
            val res = LocationHelper.fetchCurrentLocation(appContext)
            if (res != null) {
                prefsRepo.setGpsLocation(res.latitude, res.longitude, res.displayLabel)
                _gpsMessage.value = res.displayLabel
            } else {
                _gpsMessage.value = "Unable to acquire GPS fix. Using selected Rajasthan city."
            }
            _isFetchingGps.value = false
        }
    }

    fun clearGpsMessage() {
        _gpsMessage.value = null
    }

    // Settings Mutators (Persisted in DataStore)
    fun setLanguage(code: String) = viewModelScope.launch { prefsRepo.setLanguage(code) }
    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    fun selectCity(cityId: String) = viewModelScope.launch { prefsRepo.setSelectedCity(cityId) }
    fun setUseGps(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setUseGps(enabled)
        if (enabled && LocationHelper.hasLocationPermission(appContext)) {
            refreshGpsLocation()
        }
    }
    fun setCalculationMethod(methodId: String) = viewModelScope.launch { prefsRepo.setCalculationMethod(methodId) }
    fun setJuristicMethod(methodId: String) = viewModelScope.launch { prefsRepo.setJuristicMethod(methodId) }
    fun setHijriAdjustment(days: Int) = viewModelScope.launch { prefsRepo.setHijriAdjustment(days) }
    fun togglePrayerNotify(prayerKey: String) = viewModelScope.launch {
        val current = settings.value.isPrayerNotifyEnabled(prayerKey)
        prefsRepo.setPrayerNotify(prayerKey, !current)
        hapticFeedback()
    }
    fun setNotificationSound(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotificationSound(enabled) }
    fun setAdhanAudio(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAdhanAudio(enabled) }
    fun setNotificationVibration(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotificationVibration(enabled) }
    fun setTasbeehVibration(enabled: Boolean) = viewModelScope.launch { prefsRepo.setTasbeehVibration(enabled) }
    fun setTasbeehSound(enabled: Boolean) = viewModelScope.launch { prefsRepo.setTasbeehSound(enabled) }

    fun sendTestPrayerNotification() {
        val current = settings.value
        val nextKey = _prayerTimesDay.value.nextPrayerKey
        PrayerNotificationHelper.showPrayerNotification(
            context = appContext,
            prayerKey = nextKey,
            settings = current,
            isTest = true
        )
    }

    fun previewNotificationSound() {
        PrayerNotificationHelper.previewSound(appContext, settings.value.adhanAudioEnabled)
    }

    // Daily Prayer Check List
    fun togglePrayerChecked(prayerName: String) {
        val currentTracker = prayerTrackerStateByDay.value.toMutableMap()
        currentTracker[prayerName] = !(currentTracker[prayerName] ?: false)
        prayerTrackerStateByDay.value = currentTracker
        hapticFeedback()
    }

    // Quran Audio Player Simulation (Preserved)
    fun toggleQuranAudio() {
        if (isAudioPlaying) {
            isAudioPlaying = false
            audioJob?.cancel()
        } else {
            isAudioPlaying = true
            audioJob = viewModelScope.launch {
                while (audioProgress < 1.0f) {
                    delay((200 / audioSpeed).toLong())
                    audioProgress += 0.01f
                }
                isAudioPlaying = false
                audioProgress = 0f
            }
        }
    }

    fun selectSurah(header: SurahHeader?) {
        selectedSurahHeader = header
        if (isAudioPlaying) toggleQuranAudio()
        audioProgress = 0f
    }

    fun toggleBookmark(surahNumber: Int, verseNumber: Int, arabic: String, urdu: String, nameUrdu: String) {
        viewModelScope.launch {
            val list = allBookmarks.value
            val alreadyBookmarked = list.any { it.surahNumber == surahNumber && it.verseNumber == verseNumber }
            if (alreadyBookmarked) {
                repository.deleteBookmark(surahNumber, verseNumber)
            } else {
                repository.insertBookmark(
                    BookmarkedVerse(
                        surahNumber = surahNumber,
                        verseNumber = verseNumber,
                        surahNameUrdu = nameUrdu,
                        arabicText = arabic,
                        urduTranslation = urdu
                    )
                )
            }
            hapticFeedback()
        }
    }

    // Quiz Mode Flow (Preserved)
    fun startQuiz(category: String, level: String) {
        quizCategory = category
        quizLevel = level
        val pool = NoorStaticData.quizQuestions.filter {
            it.level.equals(level, ignoreCase = true) && it.category == category
        }
        activeQuizQuestions = if (pool.isNotEmpty()) pool.shuffled() else NoorStaticData.quizQuestions.shuffled().take(5)
        currentQuestionIndex = 0
        quizScore = 0
        selectedOptionIndex = null
        isAnswered = false
        isQuizActive = true
    }

    fun submitAnswer(optionIndex: Int) {
        if (isAnswered) return
        selectedOptionIndex = optionIndex
        val currentQuestion = activeQuizQuestions.getOrNull(currentQuestionIndex) ?: return
        isAnswered = true
        activeCorrectOptionIndex = currentQuestion.correctIndex
        if (optionIndex == currentQuestion.correctIndex) quizScore++
        hapticFeedback()
    }

    fun nextQuizStep() {
        if (currentQuestionIndex < activeQuizQuestions.lastIndex) {
            currentQuestionIndex++
            selectedOptionIndex = null
            isAnswered = false
            activeCorrectOptionIndex = null
        } else {
            viewModelScope.launch {
                val record = QuizRecord(
                    category = quizCategory,
                    level = quizLevel,
                    score = quizScore,
                    totalQuestions = activeQuizQuestions.size
                )
                repository.insertQuizRecord(record)
                recentSavedScore = quizScore
                isQuizActive = false
            }
        }
    }

    // Tasbeeh Controls (Preserved)
    fun incrementTasbeeh() {
        currentTasbeehCount++
        hapticFeedback()
        if (currentTasbeehCount >= tasbeehTarget) {
            hapticFeedbackLong()
            currentTasbeehCount = 0
            viewModelScope.launch {
                val existingLog = allTasbeehs.value.find { it.zikrName == activeZikrName }
                if (existingLog != null) {
                    repository.updateTasbeeh(
                        existingLog.copy(
                            currentCount = currentTasbeehCount,
                            totalDone = existingLog.totalDone + existingLog.targetCount,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                } else {
                    repository.insertTasbeeh(
                        TasbeehLog(
                            zikrName = activeZikrName,
                            currentCount = currentTasbeehCount,
                            targetCount = tasbeehTarget,
                            totalDone = tasbeehTarget
                        )
                    )
                }
            }
        }
    }

    fun resetTasbeeh() {
        currentTasbeehCount = 0
        hapticFeedback()
    }

    fun saveTasbeehLog() {
        if (currentTasbeehCount > 0) {
            viewModelScope.launch {
                val existingLog = allTasbeehs.value.find { it.zikrName == activeZikrName }
                if (existingLog != null) {
                    repository.updateTasbeeh(
                        existingLog.copy(
                            totalDone = existingLog.totalDone + currentTasbeehCount,
                            currentCount = 0,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                } else {
                    repository.insertTasbeeh(
                        TasbeehLog(
                            zikrName = activeZikrName,
                            currentCount = 0,
                            targetCount = tasbeehTarget,
                            totalDone = currentTasbeehCount
                        )
                    )
                }
                currentTasbeehCount = 0
                hapticFeedbackLong()
            }
        }
    }

    fun addCustomZikr() {
        if (customZikrInput.isNotBlank()) {
            activeZikrName = customZikrInput
            currentTasbeehCount = 0
            customZikrInput = ""
            hapticFeedback()
        }
    }

    fun selectZikr(name: String) {
        activeZikrName = name
        currentTasbeehCount = 0
        hapticFeedback()
    }

    fun deleteTasbeehLog(id: Int) {
        viewModelScope.launch {
            repository.deleteTasbeeh(id)
            hapticFeedback()
        }
    }

    private fun hapticFeedback() {
        if (!settings.value.tasbeehVibrationEnabled) return
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(50)
            }
        }
    }

    private fun hapticFeedbackLong() {
        if (!settings.value.tasbeehVibrationEnabled) return
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                it.vibrate(200)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        qiblaSensor.stop()
        PrayerNotificationHelper.stopPreview()
    }
}
