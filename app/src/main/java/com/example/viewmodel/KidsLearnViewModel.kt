package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.db.AppDatabase
import com.example.data.db.LearningProfile
import com.example.data.repository.LearningRepository
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    HOME,
    ALPHABET,
    WORDS,
    NUMBERS,
    GAMES_QUIZ,
    STICKER_ALBUM,
    PARENT_CORNER
}

enum class QuizType {
    FIND_LETTER,
    PICTURE_TO_WORD,
    COUNT_OBJECTS,
    BALLOON_POP_SPELLING
}

data class BalloonItem(
    val id: Int,
    val char: Char,
    val color: Long,
    val isPopped: Boolean = false,
    val floatOffsetX: Float = 0f,
    val floatOffsetY: Float = 0f
)

data class UiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val profile: LearningProfile = LearningProfile(),
    val totalStars: Int = 10,
    val unlockedStickers: Set<String> = setOf("star_novice", "happy_lion"),
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,

    // Mascot & Celebrations
    val mascotState: MascotState = MascotState.IDLE,
    val mascotSpeech: String = "Hi buddy! Tap a lesson to start having fun!",
    val showConfetti: Boolean = false,
    val starRewardAnimation: Int? = null,

    // Alphabet Section
    val currentAlphabetIndex: Int = 0,
    val isUppercaseMode: Boolean = true,
    val isTracingMode: Boolean = false,

    // Words Section
    val selectedCategory: WordCategory = WordCategory.ANIMALS,
    val currentWordIndex: Int = 0,
    val scrambledLetters: List<Char> = emptyList(),
    val placedLetters: List<Char?> = emptyList(),
    val isWordCompleted: Boolean = false,

    // Numbers Section
    val currentNumberIndex: Int = 0,
    val tappedCountItems: Set<Int> = emptySet(),

    // Quiz & Games Section
    val activeQuizType: QuizType = QuizType.FIND_LETTER,
    val currentQuizIndex: Int = 0,
    val quizSelectedOption: String? = null,
    val quizIsCorrect: Boolean? = null,
    val hadCorrectionInCurrentQuiz: Boolean = false,
    val quizStreak: Int = 0,

    // Balloon Pop Game
    val balloonWordTarget: WordItem = LearningData.wordsList[0],
    val currentBalloons: List<BalloonItem> = emptyList(),
    val balloonSpelledProgress: String = ""
)

class KidsLearnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LearningRepository
    val soundEngine: SoundEngine = SoundEngine(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var mascotResetJob: Job? = null
    private var confettiResetJob: Job? = null

    init {
        val dao = AppDatabase.getDatabase(application).learningDao()
        repository = LearningRepository(dao)

        viewModelScope.launch {
            repository.profileFlow.collect { prof ->
                if (prof != null) {
                    val stickers = prof.unlockedStickers.split(",").filter { it.isNotBlank() }.toSet()
                    _uiState.update {
                        it.copy(
                            profile = prof,
                            totalStars = prof.totalStars,
                            unlockedStickers = stickers,
                            soundEnabled = prof.soundEffectsEnabled,
                            musicEnabled = prof.backgroundMusicEnabled
                        )
                    }
                    soundEngine.isSoundEnabled = prof.soundEffectsEnabled
                    soundEngine.isMusicEnabled = prof.backgroundMusicEnabled
                } else {
                    // Seed initial profile
                    val initial = LearningProfile()
                    repository.saveProfile(initial)
                }
            }
        }

        initWordScramble(0, WordCategory.ANIMALS)
        initBalloonGame(LearningData.wordsList[0])
    }

    fun navigateTo(screen: AppScreen) {
        soundEngine.playButtonClick()
        _uiState.update { it.copy(currentScreen = screen) }

        when (screen) {
            AppScreen.HOME -> setMascot(MascotState.IDLE, "What do you want to learn today? Tap any box!")
            AppScreen.ALPHABET -> {
                val item = LearningData.alphabetList[_uiState.value.currentAlphabetIndex]
                speakAlphabet(item)
            }
            AppScreen.WORDS -> {
                val word = getFilteredWords()[_uiState.value.currentWordIndex.coerceAtMost(getFilteredWords().lastIndex)]
                speakWord(word)
            }
            AppScreen.NUMBERS -> {
                val num = LearningData.numbersList[_uiState.value.currentNumberIndex]
                speakNumber(num)
            }
            AppScreen.GAMES_QUIZ -> {
                setMascot(MascotState.HAPPY, "Let's play quiz! Look carefully and tap the right answer!")
                soundEngine.speak("Let's play fun quiz games!")
            }
            AppScreen.STICKER_ALBUM -> {
                setMascot(MascotState.HAPPY, "Look at your awesome sticker collection!")
                soundEngine.speak("Welcome to your sticker album! Earn stars to unlock more!")
            }
            AppScreen.PARENT_CORNER -> {
                soundEngine.speak("Parent Information and child-safe settings.")
            }
        }
    }

    fun toggleSound() {
        val newSound = !_uiState.value.soundEnabled
        soundEngine.isSoundEnabled = newSound
        _uiState.update { it.copy(soundEnabled = newSound) }
        viewModelScope.launch {
            repository.updateAudioSettings(newSound, _uiState.value.musicEnabled)
        }
    }

    fun toggleMusic() {
        val newMusic = !_uiState.value.musicEnabled
        soundEngine.isMusicEnabled = newMusic
        _uiState.update { it.copy(musicEnabled = newMusic) }
        viewModelScope.launch {
            repository.updateAudioSettings(_uiState.value.soundEnabled, newMusic)
        }
    }

    // ================= ALPHABET =================
    fun selectAlphabet(index: Int) {
        val clamped = index.coerceIn(0, LearningData.alphabetList.lastIndex)
        _uiState.update { it.copy(currentAlphabetIndex = clamped) }
        val item = LearningData.alphabetList[clamped]
        speakAlphabet(item)
    }

    fun nextAlphabet() {
        val next = (_uiState.value.currentAlphabetIndex + 1) % LearningData.alphabetList.size
        selectAlphabet(next)
    }

    fun prevAlphabet() {
        val prev = if (_uiState.value.currentAlphabetIndex > 0) _uiState.value.currentAlphabetIndex - 1 else LearningData.alphabetList.lastIndex
        selectAlphabet(prev)
    }

    fun toggleUppercaseMode() {
        soundEngine.playButtonClick()
        _uiState.update { it.copy(isUppercaseMode = !it.isUppercaseMode) }
    }

    fun toggleTracingMode() {
        soundEngine.playButtonClick()
        val newTracing = !_uiState.value.isTracingMode
        _uiState.update { it.copy(isTracingMode = newTracing) }
        if (newTracing) {
            val letter = LearningData.alphabetList[_uiState.value.currentAlphabetIndex].letter
            soundEngine.speak("Trace letter $letter! Follow the smooth lines with your finger!")
            setMascot(MascotState.ENCOURAGING, "Follow the strokes to draw $letter!")
        }
    }

    fun onLetterTracingCompleted() {
        val letter = LearningData.alphabetList[_uiState.value.currentAlphabetIndex].letter
        soundEngine.playCorrectChime()
        triggerCelebration(5, "Magnificent drawing! You traced letter $letter perfectly!")
        soundEngine.speak("Super duper! You traced letter $letter!")
    }

    fun speakAlphabet(item: AlphabetItem) {
        val letterCase = if (_uiState.value.isUppercaseMode) item.letter.uppercaseChar() else item.letter.lowercaseChar()
        soundEngine.playButtonClick()
        soundEngine.speak("$letterCase. ${item.phonicsSound}. ${item.exampleSentence}.")
        setMascot(MascotState.HAPPY, "${item.letter} is for ${item.word}! ${item.emoji}")
    }

    // ================= WORDS =================
    fun selectWordCategory(category: WordCategory) {
        soundEngine.playButtonClick()
        _uiState.update { it.copy(selectedCategory = category, currentWordIndex = 0) }
        initWordScramble(0, category)
        val word = getFilteredWords()[0]
        speakWord(word)
    }

    fun getFilteredWords(): List<WordItem> {
        return LearningData.wordsList.filter { it.category == _uiState.value.selectedCategory }
    }

    fun selectWord(index: Int) {
        val list = getFilteredWords()
        if (list.isEmpty()) return
        val clamped = index.coerceIn(0, list.lastIndex)
        _uiState.update { it.copy(currentWordIndex = clamped) }
        initWordScramble(clamped, _uiState.value.selectedCategory)
        speakWord(list[clamped])
    }

    fun nextWord() {
        val list = getFilteredWords()
        if (list.isEmpty()) return
        val next = (_uiState.value.currentWordIndex + 1) % list.size
        selectWord(next)
    }

    fun prevWord() {
        val list = getFilteredWords()
        if (list.isEmpty()) return
        val prev = if (_uiState.value.currentWordIndex > 0) _uiState.value.currentWordIndex - 1 else list.lastIndex
        selectWord(prev)
    }

    fun speakWord(word: WordItem) {
        soundEngine.speak("${word.word}! ${word.emoji}. ${word.hint}")
        setMascot(MascotState.HAPPY, "Can you spell ${word.word}? ${word.emoji}")
    }

    private fun initWordScramble(index: Int, category: WordCategory) {
        val list = LearningData.wordsList.filter { it.category == category }
        if (list.isEmpty()) return
        val word = list[index.coerceIn(0, list.lastIndex)].word.uppercase()
        val letters = word.toList().shuffled()
        _uiState.update {
            it.copy(
                scrambledLetters = letters,
                placedLetters = List(word.length) { null },
                isWordCompleted = false
            )
        }
    }

    fun tapScrambledLetter(char: Char, letterIndexInPool: Int) {
        val state = _uiState.value
        val word = getFilteredWords()[state.currentWordIndex].word.uppercase()
        val firstEmptyIndex = state.placedLetters.indexOfFirst { it == null }

        if (firstEmptyIndex == -1) return // all filled

        soundEngine.playButtonClick()
        val newPlaced = state.placedLetters.toMutableList()
        newPlaced[firstEmptyIndex] = char

        val newScrambled = state.scrambledLetters.toMutableList()
        newScrambled.removeAt(letterIndexInPool)

        val isFilled = newPlaced.none { it == null }
        var isSuccess = false

        if (isFilled) {
            val constructed = newPlaced.filterNotNull().joinToString("")
            if (constructed == word) {
                isSuccess = true
                soundEngine.playCorrectChime()
                triggerCelebration(5, "Hooray! You spelled $word!")
                soundEngine.speak("Awesome job! You spelled $word!")
            } else {
                soundEngine.playEncouragingBoop()
                val encouragement = LearningData.gentleEncouragements.random()
                setMascot(MascotState.ENCOURAGING, "$encouragement Tap tiles to reset!")
                soundEngine.speak("Nice try! Let's check the letters again!")
            }
        }

        _uiState.update {
            it.copy(
                placedLetters = newPlaced,
                scrambledLetters = newScrambled,
                isWordCompleted = isSuccess
            )
        }
    }

    fun resetWordPuzzle() {
        soundEngine.playButtonClick()
        initWordScramble(_uiState.value.currentWordIndex, _uiState.value.selectedCategory)
    }

    // ================= NUMBERS =================
    fun selectNumber(index: Int) {
        val clamped = index.coerceIn(0, LearningData.numbersList.lastIndex)
        _uiState.update { it.copy(currentNumberIndex = clamped, tappedCountItems = emptySet()) }
        val num = LearningData.numbersList[clamped]
        speakNumber(num)
    }

    fun nextNumber() {
        val next = (_uiState.value.currentNumberIndex + 1) % LearningData.numbersList.size
        selectNumber(next)
    }

    fun prevNumber() {
        val prev = if (_uiState.value.currentNumberIndex > 0) _uiState.value.currentNumberIndex - 1 else LearningData.numbersList.lastIndex
        selectNumber(prev)
    }

    fun speakNumber(num: NumberItem) {
        soundEngine.playButtonClick()
        soundEngine.speak("${num.number}! ${num.word}. Let's count ${num.number} ${num.itemName}!")
        setMascot(MascotState.HAPPY, "Tap each ${num.emoji} to count along to ${num.number}!")
    }

    fun tapCountItem(index: Int) {
        val state = _uiState.value
        val num = LearningData.numbersList[state.currentNumberIndex]
        val newSet = state.tappedCountItems + index
        soundEngine.playStarCollect()
        soundEngine.speak("${newSet.size}")

        if (newSet.size == num.number) {
            soundEngine.playCorrectChime()
            triggerCelebration(5, "Hooray! You counted all ${num.number} ${num.itemName}!")
            soundEngine.speak("Great counting! That makes ${num.number}!")
        } else {
            setMascot(MascotState.HAPPY, "Counted: ${newSet.size} of ${num.number}!")
        }

        _uiState.update { it.copy(tappedCountItems = newSet) }
    }

    // ================= QUIZ & CORRECTION ENCOURAGEMENT =================
    fun selectQuizType(type: QuizType) {
        soundEngine.playButtonClick()
        _uiState.update {
            it.copy(
                activeQuizType = type,
                currentQuizIndex = 0,
                quizSelectedOption = null,
                quizIsCorrect = null,
                hadCorrectionInCurrentQuiz = false
            )
        }
        if (type == QuizType.BALLOON_POP_SPELLING) {
            initBalloonGame(LearningData.wordsList.random())
        } else {
            speakCurrentQuiz()
        }
    }

    fun speakCurrentQuiz() {
        val q = getCurrentQuizQuestion()
        soundEngine.speak(q.speakPrompt)
        setMascot(MascotState.IDLE, q.prompt)
    }

    fun getCurrentQuizQuestion(): QuizQuestion {
        val state = _uiState.value
        val idx = state.currentQuizIndex

        return when (state.activeQuizType) {
            QuizType.FIND_LETTER -> {
                val target = LearningData.alphabetList[idx % LearningData.alphabetList.size]
                val distractors = LearningData.alphabetList.filter { it.letter != target.letter }.shuffled().take(3).map { it.letter.toString() }
                val options = (distractors + target.letter.toString()).shuffled()
                QuizQuestion(
                    id = "q_letter_$idx",
                    prompt = "Which letter is for ${target.word} ${target.emoji}?",
                    speakPrompt = "Which letter starts ${target.word}?",
                    targetAnswer = target.letter.toString(),
                    options = options,
                    emojiHint = target.emoji,
                    encouragementHint = "Think of ${target.word}! ${target.phonicsSound}"
                )
            }
            QuizType.PICTURE_TO_WORD -> {
                val target = LearningData.wordsList[idx % LearningData.wordsList.size]
                val distractors = LearningData.wordsList.filter { it.word != target.word }.shuffled().take(3).map { it.word }
                val options = (distractors + target.word).shuffled()
                QuizQuestion(
                    id = "q_word_$idx",
                    prompt = "What is this? ${target.emoji}",
                    speakPrompt = "Can you find the word for this picture ${target.emoji}?",
                    targetAnswer = target.word,
                    options = options,
                    emojiHint = target.emoji,
                    encouragementHint = "It is a ${target.hint}!"
                )
            }
            QuizType.COUNT_OBJECTS -> {
                val targetNum = (1..10).random()
                val targetItem = LearningData.numbersList[targetNum - 1]
                val distractors = (1..10).filter { it != targetNum }.shuffled().take(3).map { it.toString() }
                val options = (distractors + targetNum.toString()).shuffled()
                val repeatedEmoji = List(targetNum) { targetItem.emoji }.joinToString(" ")
                QuizQuestion(
                    id = "q_count_$idx",
                    prompt = "How many items do you see? $repeatedEmoji",
                    speakPrompt = "Count the items on screen! How many are there?",
                    targetAnswer = targetNum.toString(),
                    options = options,
                    emojiHint = repeatedEmoji,
                    encouragementHint = "Touch and count them one by one!"
                )
            }
            QuizType.BALLOON_POP_SPELLING -> {
                QuizQuestion(
                    id = "q_balloon",
                    prompt = "Pop balloons to spell: ${state.balloonWordTarget.word}",
                    speakPrompt = "Pop balloons in order to spell ${state.balloonWordTarget.word}",
                    targetAnswer = state.balloonWordTarget.word,
                    options = emptyList(),
                    emojiHint = state.balloonWordTarget.emoji,
                    encouragementHint = "Look for the next letter in ${state.balloonWordTarget.word}!"
                )
            }
        }
    }

    fun submitQuizAnswer(selected: String) {
        val q = getCurrentQuizQuestion()
        val isCorrect = selected.equals(q.targetAnswer, ignoreCase = true)
        val hadPreviousMistake = _uiState.value.hadCorrectionInCurrentQuiz

        if (isCorrect) {
            soundEngine.playCorrectChime()
            val newStreak = _uiState.value.quizStreak + 1

            if (hadPreviousMistake) {
                // SPECIAL CORRECTION ENCOURAGEMENT: Child tried again and fixed it!
                val praise = LearningData.correctionPraisePhrases.random()
                triggerCelebration(5, "🌟 $praise You corrected it brilliantly!")
                soundEngine.speak("Terrific job! You fixed it and got it right! $praise")
            } else {
                // First try correct
                val celebration = LearningData.victoryCelebrations.random()
                triggerCelebration(3, "🎉 $celebration You found the right answer!")
                soundEngine.speak("Correct! $celebration!")
            }

            _uiState.update {
                it.copy(
                    quizSelectedOption = selected,
                    quizIsCorrect = true,
                    quizStreak = newStreak
                )
            }

            viewModelScope.launch {
                delay(2000)
                nextQuizQuestion()
            }
        } else {
            // GENTLE ENCOURAGEMENT & PROMPT CORRECTION: Positive tone!
            soundEngine.playEncouragingBoop()
            val gentleHint = LearningData.gentleEncouragements.random()
            setMascot(MascotState.ENCOURAGING, "Almost there! ${q.encouragementHint} $gentleHint")
            soundEngine.speak("Almost there! Try once more, you can do it!")

            _uiState.update {
                it.copy(
                    quizSelectedOption = selected,
                    quizIsCorrect = false,
                    hadCorrectionInCurrentQuiz = true // Flag that next correct answer will be a praised correction!
                )
            }
        }
    }

    fun nextQuizQuestion() {
        val nextIdx = _uiState.value.currentQuizIndex + 1
        _uiState.update {
            it.copy(
                currentQuizIndex = nextIdx,
                quizSelectedOption = null,
                quizIsCorrect = null,
                hadCorrectionInCurrentQuiz = false
            )
        }
        speakCurrentQuiz()
    }

    // ================= BALLOON POP GAME =================
    fun initBalloonGame(targetWord: WordItem) {
        val word = targetWord.word.uppercase()
        val neededLetters = word.toList()
        val distractorLetters = ('A'..'Z').filter { it !in neededLetters }.shuffled().take(4)
        val allChars = (neededLetters + distractorLetters).shuffled()

        val balloonColors = listOf(
            0xFFFF6B6B, 0xFF4D96FF, 0xFFFFD93D, 0xFF6BCB77, 0xFF9D4EDD,
            0xFF00C9A7, 0xFFFF9F45, 0xFFFF6584, 0xFF06D6A0, 0xFFFF85A1
        )

        val balloons = allChars.mapIndexed { idx, char ->
            BalloonItem(
                id = idx,
                char = char,
                color = balloonColors[idx % balloonColors.size],
                isPopped = false,
                floatOffsetX = (Random.nextFloat() - 0.5f) * 40f,
                floatOffsetY = (Random.nextFloat() - 0.5f) * 30f
            )
        }

        _uiState.update {
            it.copy(
                balloonWordTarget = targetWord,
                currentBalloons = balloons,
                balloonSpelledProgress = ""
            )
        }
    }

    fun popBalloon(balloon: BalloonItem) {
        if (balloon.isPopped) return

        soundEngine.playBalloonPop()
        val target = _uiState.value.balloonWordTarget.word.uppercase()
        val currentProgress = _uiState.value.balloonSpelledProgress
        val expectedNextChar = target.getOrNull(currentProgress.length)

        if (expectedNextChar != null && balloon.char == expectedNextChar) {
            // Correct letter popped!
            val newProgress = currentProgress + balloon.char
            val updatedBalloons = _uiState.value.currentBalloons.map {
                if (it.id == balloon.id) it.copy(isPopped = true) else it
            }

            soundEngine.speak("${balloon.char}!")

            if (newProgress == target) {
                // Word completed!
                soundEngine.playCorrectChime()
                triggerCelebration(8, "🎈 Pop-tastic! You popped all letters for $target!")
                soundEngine.speak("Super pop! You spelled $target!")
            } else {
                setMascot(MascotState.HAPPY, "Great pop! Next letter: ${target[newProgress.length]}")
            }

            _uiState.update {
                it.copy(
                    balloonSpelledProgress = newProgress,
                    currentBalloons = updatedBalloons
                )
            }
        } else {
            // Gentle correction: wrong balloon popped
            soundEngine.playEncouragingBoop()
            val expected = expectedNextChar ?: target.first()
            setMascot(MascotState.ENCOURAGING, "Oops! Look for letter '$expected' next! You can do it!")
            soundEngine.speak("Look for letter $expected!")
        }
    }

    // ================= MASCOT, CELEBRATION & REWARDS =================
    fun setMascot(state: MascotState, speech: String) {
        _uiState.update { it.copy(mascotState = state, mascotSpeech = speech) }
        mascotResetJob?.cancel()
        if (state != MascotState.IDLE) {
            mascotResetJob = viewModelScope.launch {
                delay(5000)
                _uiState.update { it.copy(mascotState = MascotState.IDLE) }
            }
        }
    }

    fun triggerCelebration(earnedStars: Int, message: String) {
        setMascot(MascotState.CELEBRATING, message)
        soundEngine.playStarCollect()

        _uiState.update {
            it.copy(
                showConfetti = true,
                starRewardAnimation = earnedStars,
                totalStars = it.totalStars + earnedStars
            )
        }

        viewModelScope.launch {
            repository.addStars(earnedStars)
            checkStickerUnlocks(_uiState.value.totalStars)
        }

        confettiResetJob?.cancel()
        confettiResetJob = viewModelScope.launch {
            delay(3500)
            _uiState.update { it.copy(showConfetti = false, starRewardAnimation = null) }
        }
    }

    private suspend fun checkStickerUnlocks(stars: Int) {
        val currentStickers = _uiState.value.unlockedStickers.toMutableSet()
        var newlyUnlocked = false

        LearningData.stickerRewards.forEach { sticker ->
            if (stars >= sticker.requiredStars && !currentStickers.contains(sticker.id)) {
                currentStickers.add(sticker.id)
                newlyUnlocked = true
            }
        }

        if (newlyUnlocked) {
            _uiState.update { it.copy(unlockedStickers = currentStickers) }
            val updatedProfile = _uiState.value.profile.copy(
                totalStars = stars,
                unlockedStickers = currentStickers.joinToString(",")
            )
            repository.saveProfile(updatedProfile)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
