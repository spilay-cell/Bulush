package com.example.bulu

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import com.example.bulu.util.SoundManagerProvider

class GameViewModel {
    private val _uiState = MutableStateFlow(GameState())
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    private val viewModelScope = CoroutineScope(Dispatchers.Default)
    private var timerJob: Job? = null
    private var adjustmentResetJob: Job? = null
    private var lastScoreCalculationTime: Long = 0

    init {
        loadTimerConfig()
        loadClassRooms()
        loadMarqueeText()
        checkSavedGame(isStartup = true)
    }

    private fun loadMarqueeText() {
        val text = com.example.bulu.util.StorageManagerProvider.instance.loadMarquee()
        if (text != null) {
            _uiState.update { it.copy(marqueeText = text) }
        }
    }

    private fun loadTimerConfig() {
        val seconds = com.example.bulu.util.StorageManagerProvider.instance.loadTimerConfig()
        if (seconds != null) {
            _uiState.update { it.copy(timerAdjustmentValue = seconds) }
        }
    }

    fun checkSavedGame(isStartup: Boolean = false) {
        val savedGameIds = com.example.bulu.util.StorageManagerProvider.instance.listSavedContinuityGames()
        val summaries = mutableMapOf<String, SavedGameSummary>()
        
        savedGameIds.forEach { id ->
            val data = if (id == "Genel Kayıt") {
                com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData()
            } else {
                com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData(id)
            }
            
            if (!data.isNullOrEmpty()) {
                val tempState = deserializeGameState(data, _uiState.value.classRooms)
                if (tempState != null && tempState.selectedUnit != null) { // Sadece Ünite seçilmişse geçerli say
                    val date = extractDateFromData(data) ?: com.example.bulu.util.StorageManagerProvider.instance.getCurrentDateString()
                    val roomName = tempState.selectedClassRoom?.name ?: id
                    val summary = SavedGameSummary(
                        date = date,
                        questionIndex = tempState.currentQuestionIndex + 1,
                        unit = tempState.selectedUnit,
                        groupScores = tempState.groups.associate { it.name to it.totalScore }
                    )
                    
                    // Sadece ilerleme varsa (harf tahmini, puan değişimi vb.) listeye ekle
                    if (hasProgress(tempState)) {
                        summaries[id] = summary
                    }
                }
            }
        }

        if (summaries.isEmpty()) {
            _uiState.update { it.copy(
                showInitialWarning = isStartup, // Açılışta kayıt yoksa hatırlatıcıyı göster
                savedGameSummaries = emptyMap(),
                showRestoreSelection = false,
                hasSavedGame = false,
                selectedGrade = null,
                selectedUnit = null
            ) }
        } else {
            val orderedIds = sortSavedGameIds(summaries.keys.toList())
            _uiState.update { 
                it.copy(
                    hasSavedGame = isStartup && summaries.size == 1,
                    showRestoreSelection = isStartup && summaries.size > 1, // Sadece 1'den fazlaysa listele
                    savedGames = orderedIds,
                    savedGameSummaries = summaries,
                    showInitialWarning = false
                ) 
            }
        }
    }

    private fun sortSavedGameIds(ids: List<String>): List<String> {
        val comparator = Comparator<String> { s1, s2 ->
            // Genel Kayıt her zaman en sonda olsun
            if (s1 == "Genel Kayıt") return@Comparator 1
            if (s2 == "Genel Kayıt") return@Comparator -1

            // Sayı ve metin kısımlarını ayır (Örn: "10-C" -> 10 ve "-C")
            fun splitString(s: String): Pair<Int, String> {
                val numPart = s.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
                val textPart = s.dropWhile { it.isDigit() }
                return Pair(numPart, textPart)
            }

            val p1 = splitString(s1)
            val p2 = splitString(s2)

            if (p1.first != p2.first) {
                p1.first.compareTo(p2.first)
            } else {
                p1.second.compareTo(p2.second)
            }
        }
        return ids.sortedWith(comparator)
    }

    private fun extractDateFromData(data: String): String? {
        return data.lines().find { it.startsWith("DATE|") }?.split("|")?.getOrNull(1)
    }

    private fun loadClassRooms() {
        val data = com.example.bulu.util.StorageManagerProvider.instance.loadClassRoomsData()
        if (!data.isNullOrEmpty()) {
            _uiState.update { it.copy(classRooms = deserializeClassRooms(data)) }
        }
    }

    private fun saveClassRooms(classes: List<ClassRoom>) {
        com.example.bulu.util.StorageManagerProvider.instance.saveClassRoomsData(serializeClassRooms(classes))
    }

    fun addClassRoom(name: String) {
        if (name.isBlank()) return
        // Format Kontrolü: Daha esnek (Harf, Sayı, /, -, _)
        val regex = Regex("^[0-9a-zA-ZÇŞĞÜÖİçşğüöı/\\-_ ]+$")
        if (!regex.matches(name)) return

        _uiState.update { state ->
            if (state.classRooms.any { it.name == name }) return@update state
            val newClasses = state.classRooms + ClassRoom(name)
            saveClassRooms(newClasses)
            state.copy(classRooms = newClasses)
        }
    }

    fun deleteClassRoom(classRoom: ClassRoom) {
        _uiState.update { state ->
            val newClasses = state.classRooms.filter { it.name != classRoom.name }
            saveClassRooms(newClasses)
            val newSelected = if (state.selectedClassRoom == classRoom) null else state.selectedClassRoom
            state.copy(classRooms = newClasses, selectedClassRoom = newSelected)
        }
        checkSavedGame()
    }

    fun renameClassRoom(oldClass: ClassRoom, newName: String) {
        val regex = Regex("^[0-9a-zA-ZÇŞĞÜÖİçşğüöı/\\-_ ]+$")
        if (!regex.matches(newName)) return

        _uiState.update { state ->
            if (state.classRooms.any { it.name == newName }) return@update state
            
            val newClasses = state.classRooms.map { 
                if (it.name == oldClass.name) it.copy(name = newName) else it 
            }
            saveClassRooms(newClasses)
            
            // Eğer sistemde devam eden bir yarışı varsa onun ismini de değiştir
            com.example.bulu.util.StorageManagerProvider.instance.renameContinuityData(oldClass.name, newName)
            
            val newSelected = if (state.selectedClassRoom?.name == oldClass.name) {
                newClasses.find { it.name == newName }
            } else {
                state.selectedClassRoom
            }
            state.copy(classRooms = newClasses, selectedClassRoom = newSelected)
        }
        checkSavedGame()
    }

    fun selectClassRoom(room: com.example.bulu.ClassRoom) {
        _uiState.update { state ->
            if (state.selectedClassRoom?.name != room.name) {
                // Şube DEĞİŞTİ ise her şeyi sıfırla (Yarışmaya yeni başlansın)
                val resetGroups = state.groups.map { it.copy(score = 0, totalScore = 0, roundHistory = emptyList(), warnings = 0, isCrossedOut = false) }
                com.example.bulu.util.StorageManagerProvider.instance.saveContinuityData("") // Geçici kaydı temizle
                
                state.copy(
                    selectedClassRoom = room,
                    selectedUnit = null,
                    currentQuestionIndex = 0,
                    currentQuestion = null,
                    groups = resetGroups,
                    revealedLetters = emptySet(),
                    wrongLetters = emptySet(),
                    activeBubbles = emptyList(),
                    isQuestionActive = false,
                    isTimerRunning = false,
                    timerRemainingSeconds = 0
                )
            } else {
                // Aynı şube seçildiyse mevcut durumu koru ama üniteyi sıfırla
                state.copy(selectedClassRoom = room, selectedUnit = null)
            }
        }
    }

    fun deleteMatchRecord(room: ClassRoom, record: MatchRecord) {
        _uiState.update { state ->
            val updatedRoom = room.copy(history = room.history.filter { it != record })
            val newClasses = state.classRooms.map { if (it.name == updatedRoom.name) updatedRoom else it }
            saveClassRooms(newClasses)
            state.copy(classRooms = newClasses, selectedClassRoom = updatedRoom)
        }
    }

    fun clearClassHistory(room: ClassRoom) {
        _uiState.update { state ->
            val updatedRoom = room.copy(history = emptyList())
            val newClasses = state.classRooms.map { if (it.name == updatedRoom.name) updatedRoom else it }
            saveClassRooms(newClasses)
            state.copy(classRooms = newClasses, selectedClassRoom = updatedRoom)
        }
    }

    fun endMatch() {
        _uiState.update { it.copy(showEndMatchConfirmation = true) }
    }

    fun cancelEndMatch() {
        _uiState.update { it.copy(showEndMatchConfirmation = false) }
    }

    fun confirmEndMatch() {
        // Otomatik olarak puanları topla (henüz commit edilmemişse)
        commitTpPuan()

        _uiState.update { state ->
            val currentRoom = state.selectedClassRoom ?: return@update state
            
            // Collect scores
            val finalScores = state.groups.associate { it.name to it.totalScore }
            val record = MatchRecord(
                date = com.example.bulu.util.StorageManagerProvider.instance.getCurrentDateString(),
                unit = state.selectedUnit ?: "Bilinmeyen Ünite",
                questionCount = state.currentQuestionIndex + 1,
                groupScores = finalScores
            )

            // Append to room history
            val updatedRoom = currentRoom.copy(history = currentRoom.history + record)
            val newClasses = state.classRooms.map { if (it.name == updatedRoom.name) updatedRoom else it }
            
            saveClassRooms(newClasses)

            // Play ending sound
            SoundManagerProvider.instance.playMatchEnd()

            // Update state
            state.copy(
                classRooms = newClasses, 
                selectedClassRoom = null, 
                selectedUnit = null,
                selectedGrade = null, 
                currentScreen = "Ana Sayfa",
                matchEndMessage = "Yarışma sona erdi",
                isQuestionActive = false,
                currentQuestion = null,
                showEndMatchConfirmation = false,
                revealedLetters = emptySet(),
                wrongLetters = emptySet(),
                activeGroupIndex = 0,
                currentQuestionIndex = 0,
                groups = listOf(
                    GameGroup("A Grubu"),
                    GameGroup("B Grubu"),
                    GameGroup("C Grubu")
                )
            )
        }
        
        // Yarışma bittiği için devamlılık kaydını sil
        val selectedName = _uiState.value.selectedClassRoom?.name
        if (selectedName != null) {
            com.example.bulu.util.StorageManagerProvider.instance.deleteContinuityData(selectedName)
        }
        com.example.bulu.util.StorageManagerProvider.instance.deleteContinuityData("Genel Kayıt")
        
        // Auto-clear the message after 3 seconds
        viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(matchEndMessage = null) }
        }
    }

    fun setQuestionActive(active: Boolean) {
        _uiState.update { it.copy(isQuestionActive = active) }
    }

    fun navigate(route: String) {
        _uiState.update { it.copy(currentScreen = route) }
    }

    fun getQuestion(index: Int): Question {
        val state = _uiState.value
        return QuestionsRepository.getQuestionAt(state.selectedGrade, state.selectedUnit, index)
    }

    fun selectGrade(grade: String) {
        _uiState.update { it.copy(selectedGrade = grade, selectedClassRoom = null, selectedUnit = null) }
    }

    fun selectUnit(unit: String) {
        _uiState.update { it.copy(selectedUnit = unit, currentScreen = "Ana Sayfa") }
        val newQuestion = getQuestion(0)
        startNewQuestion(newQuestion)
        // selectUnit'te saveContinuity() YAPMIYORUZ (Sadece ünite seçmek hayalet kayıt oluşturmamalı)
    }

    fun startGame(): Boolean {
        val state = _uiState.value
        if (state.selectedClassRoom == null || state.selectedUnit == null) {
            return false
        }
        _uiState.update { s -> 
            val resetGroups = s.groups.map { it.copy(totalScore = 0, score = 0, roundHistory = emptyList(), isCrossedOut = false) }
            s.copy(currentQuestionIndex = 0, groups = resetGroups, isQuestionActive = true) 
        }
        val newQuestion = getQuestion(0)
        startNewQuestion(newQuestion)
        return true
    }

    fun nextQuestion() {
        commitTpPuan() // Puanlar toplanmamışsa otomatik topla
        val nextIndex = _uiState.value.currentQuestionIndex + 1
        _uiState.update { it.copy(currentQuestionIndex = nextIndex, isQuestionActive = true) }
        startNewQuestion(getQuestion(nextIndex))
    }


    fun calculateScore(groupIndex: Int, isCorrect: Boolean) {
        val now = com.example.bulu.util.StorageManagerProvider.instance.getCurrentTimeMillis()
        if (now - lastScoreCalculationTime < 2000) return // 2 saniyelik koruma
        lastScoreCalculationTime = now

        _uiState.update { state ->
            val highestScore = state.groups.maxOfOrNull { it.score } ?: 0
            val amountBase = highestScore / 2
            val amountSecondary = amountBase / 2
            
            var currentGlobal = state.globalUpdateCounter
            val newGroups = state.groups.toMutableList()
            for (i in newGroups.indices) {
                val oldGroup = newGroups[i]
                currentGlobal++
                val delta = if (isCorrect) {
                    if (i == groupIndex) amountBase else -amountSecondary
                } else {
                    if (i == groupIndex) -amountBase else amountSecondary
                }

                val newHistory = if (i == groupIndex) {
                    val marker = if (isCorrect) SC_D else SC_Y
                    oldGroup.roundHistory + marker + delta
                } else {
                    oldGroup.roundHistory + delta
                }

                newGroups[i] = oldGroup.copy(
                    score = oldGroup.score + delta,
                    roundHistory = newHistory,
                    updateCounter = currentGlobal
                )
            }
            val nextActiveIndex = calculateNextGroupIndex(state.activeGroupIndex, newGroups)
            state.copy(
                groups = newGroups, 
                globalUpdateCounter = currentGlobal, 
                activeGroupIndex = nextActiveIndex,
                isQuestionActive = if (isCorrect) false else state.isQuestionActive
            )
        }
    }

    // Helper Turkish Uppercase map (since default uppercase might not handle TR correctly)
    private fun Char.toTurkishUpperCase(): Char {
        return when (this) {
            'i' -> 'İ'
            'ı' -> 'I'
            'ş' -> 'Ş'
            'ğ' -> 'Ğ'
            'ç' -> 'Ç'
            'ö' -> 'Ö'
            'ü' -> 'Ü'
            else -> this.uppercaseChar()
        }
    }

    fun startNewQuestion(question: Question) {
        lastScoreCalculationTime = 0 // Her yeni soruda tıklama korumasını sıfırla
        _uiState.update { state ->
            val nextActiveIndex = state.currentQuestionIndex % state.groups.size
            val newGroups = state.groups.mapIndexed { index, group -> 
                val pasList = if (index < nextActiveIndex) listOf(-999) else emptyList()
                group.copy(
                    score = 0,
                    roundHistory = pasList
                )
            }
            state.copy(
                currentQuestion = question,
                revealedLetters = emptySet(),
                wrongLetters = emptySet(),
                groups = newGroups,
                activeGroupIndex = nextActiveIndex,
                isQuestionActive = state.isQuestionActive
            )
        }
    }

    fun revealAll() {
        val q = _uiState.value.currentQuestion ?: return
        val allLetters = q.text.map { it.toTurkishUpperCase() }.filter { it.isLetter() }.toSet()
        _uiState.update { it.copy(revealedLetters = allLetters) }
    }

    fun guessLetter(char: Char, x: Float = 0f, y: Float = 0f) {
        stopTimer()
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        
        val upperChar = char.toTurkishUpperCase()
        if (state.revealedLetters.contains(upperChar) || state.wrongLetters.contains(upperChar)) return

        val phraseUpper = q.text.map { it.toTurkishUpperCase() }
        val charOccurrences = phraseUpper.count { it == upperChar }

        if (charOccurrences > 0) {
            // Correct guess
            val bonus = charOccurrences * 10
            updateGroupScore(state.activeGroupIndex, bonus)
            _uiState.update {
                it.copy(
                    revealedLetters = it.revealedLetters + upperChar,
                    activeGroupIndex = calculateNextGroupIndex(it.activeGroupIndex, it.groups)
                )
            }
            // Play ding sound
            SoundManagerProvider.instance.playCorrectAnswer()
        } else {
            // Wrong guess
            updateGroupScore(state.activeGroupIndex, -10)
            _uiState.update {
                it.copy(
                    wrongLetters = it.wrongLetters + upperChar,
                    activeGroupIndex = calculateNextGroupIndex(it.activeGroupIndex, it.groups)
                )
            }
            // Play wrong sound
            SoundManagerProvider.instance.playWrongAnswer()
        }

        // Sabun köpüğü efektini tetikle
        triggerBubbleEffect(upperChar, charOccurrences, x, y)
        saveContinuity()
    }

    private fun triggerBubbleEffect(char: Char, count: Int, x: Float, y: Float) {
        val bubbleId = kotlin.random.Random.nextLong()
        _uiState.update { it.copy(activeBubbles = it.activeBubbles + BubbleEffect(bubbleId, char, count, x, y)) }
        
        viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(activeBubbles = it.activeBubbles.filter { b -> b.id != bubbleId }) }
        }
    }

    private fun calculateNextGroupIndex(current: Int, groups: List<GameGroup>): Int {
        if (groups.isEmpty()) return 0
        var next = (current + 1) % groups.size
        repeat(groups.size) {
            if (!groups[next].isCrossedOut) return next
            next = (next + 1) % groups.size
        }
        return current
    }

    fun updateGroupScore(groupIndex: Int, scoreDelta: Int) {
        _uiState.update { state ->
            val newGlobalCounter = state.globalUpdateCounter + 1
            val newGroups = state.groups.toMutableList()
            val oldGroup = newGroups[groupIndex]
            
            newGroups[groupIndex] = oldGroup.copy(
                score = oldGroup.score + scoreDelta,
                roundHistory = oldGroup.roundHistory + scoreDelta,
                updateCounter = oldGroup.updateCounter + 1
            )
            state.copy(groups = newGroups, globalUpdateCounter = newGlobalCounter)
        }
        saveContinuity()
    }

    fun addWarning(groupIndex: Int) {
        _uiState.update { state ->
            val newGroups = state.groups.toMutableList()
            val oldGroup = newGroups[groupIndex]
            
            // 0 -> 1 -> 2 -> 0 döngüsü
            val newWarnings = (oldGroup.warnings + 1) % 3
            
            // Eğer 3. basış yapıldıysa (yani 2'den 0'a geçildiyse) 50 puan ceza kes
            val scorePenalty = if (oldGroup.warnings == 2 && newWarnings == 0) -50 else 0
            
            newGroups[groupIndex] = oldGroup.copy(
                warnings = newWarnings,
                totalScore = oldGroup.totalScore + scorePenalty
            )
            state.copy(groups = newGroups)
        }
        saveContinuity()
    }

    fun toggleGroupCrossedOut(groupIndex: Int) {
        _uiState.update { state ->
            val newGroups = state.groups.toMutableList()
            val oldGroup = newGroups[groupIndex]
            newGroups[groupIndex] = oldGroup.copy(isCrossedOut = !oldGroup.isCrossedOut)
            state.copy(groups = newGroups)
        }
    }

    fun startAttack(sourceGroupIndex: Int, targetGroupIndex: Int) {
        if (sourceGroupIndex == targetGroupIndex) return
        _uiState.update { it.copy(pendingAttack = AttackCommand(sourceGroupIndex, targetGroupIndex)) }
    }

    fun cancelAttack() {
        _uiState.update { it.copy(pendingAttack = null) }
    }

    fun executeAttack(letter: Char, x: Float = 0f, y: Float = 0f) {
        stopTimer()
        val state = _uiState.value
        val pendingAttack = state.pendingAttack ?: return
        val q = state.currentQuestion ?: return
        
        val sourceIndex = pendingAttack.sourceGroupIndex
        val targetIndex = pendingAttack.targetGroupIndex
        val upperChar = letter.toTurkishUpperCase()
        
        if (state.revealedLetters.contains(upperChar) || state.wrongLetters.contains(upperChar)) return

        val phraseUpper = q.text.map { it.toTurkishUpperCase() }
        val charOccurrences = phraseUpper.count { it == upperChar }
        
        // Atış sonucunu belirle (Harf YOKSA başarılıdır - Rakibe hasar verir)
        val isSuccess = charOccurrences == 0

        _uiState.update { currentState ->
            val newGroups = currentState.groups.toMutableList()
            var currentGlobal = currentState.globalUpdateCounter

            // ADIM 1: ATIŞ PUANLAMA MANTIĞI (+/- İlgili Gruba Göre)
            val finalSrcScore: Int
            val targetDelta: Int
            
            if (isSuccess) {
                finalSrcScore = 20
                targetDelta = -20
            } else {
                finalSrcScore = charOccurrences * -20
                targetDelta = charOccurrences * 20
            }

            // ADIM 2: Atış Yapan Gruba (Kaynak) YENİ kutu ekle
            val srcGroup = newGroups[sourceIndex]
            currentGlobal++
            newGroups[sourceIndex] = srcGroup.copy(
                score = srcGroup.score + finalSrcScore,
                roundHistory = srcGroup.roundHistory + finalSrcScore,
                updateCounter = currentGlobal
            )

            // ADIM 3: Hedef Gruba (Atış Yapılan) MEVCUT SON KUTU üzerinden müdahale et
            val tgtGroup = newGroups[targetIndex]
            currentGlobal++
            if (tgtGroup.roundHistory.isNotEmpty() && tgtGroup.roundHistory.last() != -999) {
                val lastIdx = tgtGroup.roundHistory.lastIndex
                val oldInBoxVal = tgtGroup.roundHistory[lastIdx]
                val newHistory = tgtGroup.roundHistory.toMutableList()
                newHistory[lastIdx] = oldInBoxVal + targetDelta
                
                newGroups[targetIndex] = tgtGroup.copy(
                    score = tgtGroup.score + targetDelta,
                    roundHistory = newHistory,
                    updateCounter = currentGlobal
                )
            } else {
                newGroups[targetIndex] = tgtGroup.copy(
                    score = tgtGroup.score + targetDelta,
                    roundHistory = tgtGroup.roundHistory + targetDelta,
                    updateCounter = currentGlobal
                )
            }

            // ADIM 4: Harf Durumu ve Sıra Geçişi
            val newRevealed = if (charOccurrences > 0) currentState.revealedLetters + upperChar else currentState.revealedLetters
            val newWrong = if (charOccurrences == 0) currentState.wrongLetters + upperChar else currentState.wrongLetters
            
            val nextActiveIndex = calculateNextGroupIndex(currentState.activeGroupIndex, newGroups)

            currentState.copy(
                groups = newGroups,
                pendingAttack = null,
                revealedLetters = newRevealed,
                wrongLetters = newWrong,
                activeGroupIndex = nextActiveIndex,
                globalUpdateCounter = currentGlobal,
                attackNotification = AttackNotification(upperChar, isSuccess, sourceIndex, targetIndex)
            )
        }

        // 3 saniye sonra bildirimi temizle
        viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(attackNotification = null) }
        }

        // Sabun köpüğü efektini tetikle
        triggerBubbleEffect(upperChar, charOccurrences, x, y)
        saveContinuity()
    }

    fun commitTpPuan() {
        _uiState.update { state ->
            val newGroups = state.groups.map { group ->
                group.copy(
                    totalScore = group.totalScore + group.score,
                    score = 0,
                    roundHistory = emptyList()
                )
            }
            state.copy(groups = newGroups)
        }
    }

    fun doGuessSentence(isCorrect: Boolean, guessingGroupIndex: Int) {
        _uiState.update { state ->
            val highestScore = state.groups.maxOfOrNull { it.score } ?: 0
            val amount = highestScore / 2
            
            val newGroups = state.groups.toMutableList()
            if (isCorrect) {
                // Tahmin edene +, diğerlerine - yarısı
                for (i in newGroups.indices) {
                    val g = newGroups[i]
                    if (i == guessingGroupIndex) {
                        newGroups[i] = g.copy(score = g.score + amount)
                    } else {
                        newGroups[i] = g.copy(score = g.score - amount)
                    }
                }
            } else {
                // Cümle tahmini yanlışsa basılır. Tahmin eden gruba en yüksek puanın yarısı kadar ceza puanı.
                val g = newGroups[guessingGroupIndex]
                newGroups[guessingGroupIndex] = g.copy(score = g.score - amount)
            }
            
            state.copy(groups = newGroups)
        }
    }

    fun adjustTimer(delta: Int) {
        adjustmentResetJob?.cancel()
        _uiState.update { state ->
            val newValue = (state.timerAdjustmentValue + delta).coerceAtLeast(0)
            state.copy(
                timerAdjustmentValue = newValue,
                isShowingTimerAdjustment = true
            )
        }
        // Süreyi kaydet
        com.example.bulu.util.StorageManagerProvider.instance.saveTimerConfig(_uiState.value.timerAdjustmentValue)
        
        adjustmentResetJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(isShowingTimerAdjustment = false) }
        }
    }

    fun setTimer(seconds: Int) {
        _uiState.update { it.copy(timerRemainingSeconds = seconds) }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = false, isShowingTimerAdjustment = false) }
    }

    fun startStopTimer() {
        val state = _uiState.value
        if (state.isTimerRunning) {
            // Stop it
            timerJob?.cancel()
            _uiState.update { it.copy(isTimerRunning = false) }
        } else {
            // Start it
            var initialSeconds = state.timerRemainingSeconds
            
            // Eğer süre 0 ise veya süre ayarı yapılıyorsa, ayar değerini kullan
            if (initialSeconds <= 0 || state.isShowingTimerAdjustment) {
                initialSeconds = state.timerAdjustmentValue
                _uiState.update { it.copy(timerRemainingSeconds = initialSeconds, isShowingTimerAdjustment = false) }
                adjustmentResetJob?.cancel()
            }

            if (initialSeconds > 0) {
                _uiState.update { it.copy(isTimerRunning = true) }
                timerJob = viewModelScope.launch {
                    while (_uiState.value.timerRemainingSeconds > 0) {
                        delay(1000)
                        _uiState.update { it.copy(timerRemainingSeconds = it.timerRemainingSeconds - 1) }
                    }
                    _uiState.update { it.copy(isTimerRunning = false) }
                    SoundManagerProvider.instance.playTimerEnd()
                }
            }
        }
    }

    fun resetGame() {
        timerJob?.cancel()
        com.example.bulu.util.StorageManagerProvider.instance.saveContinuityData("") // Kaydı sil
        _uiState.update { GameState() }
    }

    fun requestExit() {
        _uiState.update { it.copy(showExitConfirmation = true) }
    }

    fun cancelExit() {
        _uiState.update { it.copy(showExitConfirmation = false) }
    }

    fun confirmExit() {
        saveContinuity()
        kotlin.system.exitProcess(0)
    }

    fun exitProgram() {
        requestExit()
    }

    fun dismissInitialWarning() {
        _uiState.update { it.copy(showInitialWarning = false) }
    }

    fun updateMarquee(text: String) {
        _uiState.update { it.copy(marqueeText = text) }
        com.example.bulu.util.StorageManagerProvider.instance.saveMarquee(text)
    }

    fun setShowMarqueeDialog(show: Boolean) {
        _uiState.update { it.copy(showMarqueeDialog = show) }
    }

    fun cancelRestore() {
        _uiState.update { it.copy(
            showRestoreSelection = false, 
            hasSavedGame = false, 
            showInitialWarning = true,
            selectedGrade = null, // Seçimleri temizle
            selectedUnit = null
        ) }
    }

    fun saveContinuity() {
        val state = _uiState.value
        // Eğer hiçbir seçim yapılmamışsa kaydetmeye gerek yok
        if (state.selectedGrade == null && state.selectedUnit == null) return
        
        val data = serializeGameState(state)
        val identifier = state.selectedClassRoom?.name ?: "Genel Kayıt"
        com.example.bulu.util.StorageManagerProvider.instance.saveContinuityData(identifier, data)
        
        // Eğer sınıf bazlı kayıt yapıldıysa, Genel Kayıt dosyasını temizle (zombie kayıtları önlemek için)
        if (identifier != "Genel Kayıt") {
            com.example.bulu.util.StorageManagerProvider.instance.deleteContinuityData("Genel Kayıt")
        }
        
        checkSavedGame()
    }

    fun restoreSavedGame(identifier: String? = null) {
        val finalId = identifier ?: _uiState.value.savedGames.firstOrNull() ?: "Genel Kayıt"
        val data = if (finalId == "Genel Kayıt") {
            com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData()
        } else {
            com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData(finalId)
        }

        if (!data.isNullOrEmpty()) {
            val restoredState = deserializeGameState(data, _uiState.value.classRooms)
            if (restoredState != null) {
                _uiState.update { 
                    restoredState.copy(
                        hasSavedGame = false, 
                        showRestoreSelection = false, 
                        showInitialWarning = false,
                        currentScreen = "Ana Sayfa"
                    ) 
                }
                // Soruyu tekrar yükle (Eğer soru indeksi varsa)
                if (restoredState.selectedGrade != null && restoredState.selectedUnit != null) {
                    val q = getQuestion(restoredState.currentQuestionIndex)
                    _uiState.update { it.copy(currentQuestion = q, isQuestionActive = true) }
                }
            }
        }
    }

    fun discardSavedGame(identifier: String? = null) {
        val finalId = identifier ?: _uiState.value.savedGames.firstOrNull() ?: "Genel Kayıt"
        com.example.bulu.util.StorageManagerProvider.instance.deleteContinuityData(finalId)
        checkSavedGame()
    }

    fun finishSavedGame(identifier: String) {
        val data = if (identifier == "Genel Kayıt") {
            com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData()
        } else {
            com.example.bulu.util.StorageManagerProvider.instance.loadContinuityData(identifier)
        }

        if (!data.isNullOrEmpty()) {
            val restoredState = deserializeGameState(data, _uiState.value.classRooms)
            if (restoredState != null) {
                // Geçici olarak bu state'e geçip bitir
                _uiState.update { restoredState }
                confirmEndMatch()
            }
        }
        
        // GÜVENLİK ÖNLEMİ: Eğer sınıf silinmişse confirmEndMatch dosyayı silemeyebilir.
        // Bu yüzden identifier ile doğrudan silme çağrısı yapıyoruz.
        discardSavedGame(identifier)

        // Bitirdikten sonra (veya hata durumunda) listeyi tazele
        // isStartup = true diyerek Yarışma Seç ekranında kalmasını sağlıyoruz
        checkSavedGame(isStartup = true)
    }

    private fun hasProgress(state: GameState): Boolean {
        // Şu durumlarda ilerleme var sayılır:
        // 1. En az bir harf açılmışsa
        // 2. En az bir yanlış harf tahmini yapılmışsa
        // 3. İlk sorudan sonrakine geçilmişse
        // 4. Grup puanlarında veya uyarılarında değişiklik varsa
        return state.revealedLetters.isNotEmpty() || 
               state.wrongLetters.isNotEmpty() || 
               state.currentQuestionIndex > 0 || 
               state.groups.any { it.score != 0 || it.totalScore != 0 || it.warnings != 0 }
    }

    private fun serializeGameState(state: GameState): String = buildString {
        appendLine("DATE|${com.example.bulu.util.StorageManagerProvider.instance.getCurrentDateString()}")
        appendLine("GRADE|${state.selectedGrade ?: ""}")
        appendLine("UNIT|${state.selectedUnit ?: ""}")
        appendLine("CLASSROOM|${state.selectedClassRoom?.name ?: ""}")
        appendLine("Q_INDEX|${state.currentQuestionIndex}")
        appendLine("REVEALED|${state.revealedLetters.joinToString(",")}")
        appendLine("WRONG|${state.wrongLetters.joinToString(",")}")
        appendLine("ACTIVE_GROUP|${state.activeGroupIndex}")
        state.groups.forEach { g ->
            val history = g.roundHistory.joinToString(",")
            appendLine("GROUP|${g.name}|${g.score}|${g.totalScore}|${g.warnings}|${g.isCrossedOut}|${history}")
        }
    }

    private fun deserializeGameState(data: String, allClassRooms: List<ClassRoom>): GameState? {
        var state = GameState(classRooms = allClassRooms)
        val newGroups = mutableListOf<GameGroup>()
        
        try {
            data.lines().forEach { line ->
                val p = line.split("|")
                if (p.size < 2) return@forEach
                when (p[0]) {
                    "GRADE" -> state = state.copy(selectedGrade = p[1].ifEmpty { null })
                    "UNIT" -> state = state.copy(selectedUnit = p[1].ifEmpty { null })
                    "CLASSROOM" -> {
                        val roomName = p[1]
                        state = state.copy(selectedClassRoom = allClassRooms.find { it.name == roomName })
                    }
                    "Q_INDEX" -> state = state.copy(currentQuestionIndex = p[1].toIntOrNull() ?: 0)
                    "REVEALED" -> state = state.copy(revealedLetters = p[1].split(",").filter { it.isNotEmpty() }.map { it[0] }.toSet())
                    "WRONG" -> state = state.copy(wrongLetters = p[1].split(",").filter { it.isNotEmpty() }.map { it[0] }.toSet())
                    "ACTIVE_GROUP" -> state = state.copy(activeGroupIndex = p[1].toIntOrNull() ?: 0)
                    "GROUP" -> if (p.size >= 6) {
                        val historyStr = if (p.size >= 7) p[6] else ""
                        val history = historyStr.split(",").filter { it.isNotEmpty() }.map { it.toIntOrNull() ?: 0 }
                        newGroups.add(GameGroup(
                            name = p[1],
                            score = p[2].toIntOrNull() ?: 0,
                            totalScore = p[3].toIntOrNull() ?: 0,
                            warnings = p[4].toIntOrNull() ?: 0,
                            isCrossedOut = p[5].toBoolean(),
                            roundHistory = history
                        ))
                    }
                }
            }
            if (newGroups.isNotEmpty()) state = state.copy(groups = newGroups)
            return state
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    companion object {
        const val SC_PAS = -999
        const val SC_D = -888
        const val SC_Y = -777

        fun serializeClassRooms(classRooms: List<ClassRoom>): String {
            return buildString {
                for (c in classRooms) {
                    appendLine("CLASS|${c.name}")
                    for (h in c.history) {
                        val scores = h.groupScores.entries.joinToString(",") { "${it.key}:${it.value}" }
                        appendLine("MATCH|${h.date}|${h.unit}|${h.questionCount}|${scores}")
                    }
                }
            }
        }

        fun deserializeClassRooms(data: String): List<ClassRoom> {
            val classes = mutableListOf<ClassRoom>()
            var currentClass: ClassRoom? = null
            var currentHistory = mutableListOf<MatchRecord>()

            data.lines().forEach { line ->
                val p = line.split("|")
                if (p.isNotEmpty()) {
                    if (p[0] == "CLASS" && p.size >= 2) {
                        currentClass?.let { classes.add(it.copy(history = currentHistory)) }
                        currentClass = ClassRoom(p[1])
                        currentHistory = mutableListOf()
                    } else if (p[0] == "MATCH" && p.size >= 5) {
                        val scores = p[4].split(",").filter { it.contains(":") }.associate { 
                            val kv = it.split(":")
                            kv[0] to (kv[1].toIntOrNull() ?: 0)
                        }
                        currentHistory.add(MatchRecord(p[1], p[2], p[3].toIntOrNull() ?: 0, scores))
                    }
                }
            }
            currentClass?.let { classes.add(it.copy(history = currentHistory)) }
            return classes
        }
    }
}
