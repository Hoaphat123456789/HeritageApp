package com.hh.heritageapp.ui.screen.rank

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hh.heritageapp.common.base.BaseViewModelHerit
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : BaseViewModelHerit() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        loadSpots()
    }

    private fun loadSpots() {
        executeWithCallback(
            action = {
                val json = context.assets.open(ASSET).bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<RankHeritageSpot>>() {}.type
                val all: List<RankHeritageSpot> = Gson().fromJson(json, type)
                all.shuffled().take(TOTAL_QUESTIONS)
            },
            onSuccess = { spots ->
                _gameState.update { it.copy(spots = spots, isLoading = false) }
                startTimer()
            },
        )
    }

    // ──────────────────────────────────────────────
    // Timer
    // ──────────────────────────────────────────────

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val remaining = _gameState.value.timeRemainingSeconds
                if (remaining <= 1) {
                    _gameState.update { it.copy(timeRemainingSeconds = 0) }
                    if (!_gameState.value.isAllAnswered) {
                        handleSubmit(guessedName = "", guessedYears = MIN_YEARS)
                    }
                    break
                }
                // Cảnh báo khi đồng hồ vừa chạm mốc WARNING_SECONDS
                if (remaining == WARNING_SECONDS) {
                    _events.emit(GameEvent.TimerWarning)
                }
                _gameState.update { it.copy(timeRemainingSeconds = remaining - 1) }
            }
        }
    }

    // ──────────────────────────────────────────────
    // Game logic
    // ──────────────────────────────────────────────

    fun submitGuess(guessedName: String, guessedYears: Int) {
        if (_gameState.value.isAllAnswered) return
        timerJob?.cancel()
        handleSubmit(guessedName, guessedYears)
    }

    private fun handleSubmit(guessedName: String, guessedYears: Int) {
        val spot = _gameState.value.currentSpot ?: return
        val isCorrect = checkNameMatch(guessedName, spot)
        val answer = GuessAnswer(
            spot = spot,
            guessedName = guessedName,
            guessedYears = guessedYears,
            isNameCorrect = isCorrect,
        )
        _gameState.update { it.copy(answers = it.answers + answer) }
        viewModelScope.launch { _events.emit(GameEvent.ShowNextCountdown) }
    }

    /** Called by GameFragment after the 3s countdown dialog ends. */
    fun moveToNextQuestion() {
        val nextIndex = _gameState.value.answers.size
        _gameState.update {
            it.copy(
                currentIndex = nextIndex,
                timeRemainingSeconds = QUESTION_TIME_SECONDS,
            )
        }
        startTimer()
    }

    // ──────────────────────────────────────────────
    // Name matching (normalise + flexible contains)
    // ──────────────────────────────────────────────

    private fun checkNameMatch(guess: String, spot: RankHeritageSpot): Boolean {
        if (guess.isBlank()) return false
        val normGuess = guess.normalize()
        val allNames = (listOf(spot.name) + spot.alternativeNames).map { it.normalize() }
        return allNames.any { it.contains(normGuess) || normGuess.contains(it) }
    }

    private fun String.normalize(): String =
        Normalizer.normalize(this.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val ASSET = "rank_heritage_spots.json"
        private const val TOTAL_QUESTIONS = 5
        const val QUESTION_TIME_SECONDS = 120
        const val WARNING_SECONDS = 10
        const val MIN_YEARS = 50
        const val MAX_YEARS = 2000
        const val STEP_YEARS = 50
    }
}
