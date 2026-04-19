package com.hh.heritageapp.ui.screen.rank

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hh.app.libbase.common.LocalizationHelper
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.request.HeritageCheckRequest
import com.hh.heritageapp.data.model.respone.HeritageCheckResponse
import com.hh.heritageapp.data.model.respone.LocationResponse
import com.hh.heritageapp.data.model.respone.isNameAccepted
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

@HiltViewModel
class GameViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val repository: HeriRepository,
) : BaseViewModelHerit() {

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 2)
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    init {
        loadSpots()
    }

    private fun loadSpots() {
        viewModelScope.launch {
            _gameState.update { it.copy(isLoading = true) }
            val locations = runCatching {
                justSubscribe(
                    source = repository.getRandomLocations(REQUESTED_RANDOM_COUNT),
                    progressType = ProgressType.ProgressDialog,
                ).first()
            }.getOrNull()

            val mapped = locations
                ?.mapIndexedNotNull { index, loc -> loc.toRankHeritageSpotOrNull(index) }
                .orEmpty()

            if (mapped.isNotEmpty()) {
                _gameState.update { it.copy(spots = mapped, isLoading = false) }
                startTimer()
            } else {
                loadSpotsFromAssetFallback()
            }
        }
    }

    private fun loadSpotsFromAssetFallback() {
        viewModelScope.launch {
            val spots = withContext(Dispatchers.IO) {
                val json = context.assets.open(ASSET).bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<RankHeritageSpot>>() {}.type
                val all: List<RankHeritageSpot> = Gson().fromJson(json, type)
                all.shuffled().take(all.size.coerceAtMost(FALLBACK_MAX_QUESTIONS))
            }
            _gameState.update { it.copy(spots = spots, isLoading = false) }
            startTimer()
        }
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

    /** Gọi sau khi user bấm Continue trên bottom sheet kết quả. */
    fun proceedAfterAnswerFeedback() {
        viewModelScope.launch {
            _events.emit(GameEvent.ShowNextCountdown)
        }
    }

    private fun handleSubmit(guessedName: String, guessedYears: Int) {
        val spot = _gameState.value.currentSpot ?: return
        viewModelScope.launch {
            val isTimeout = guessedName.isBlank()
            val (isCorrect, check) = resolveOutcome(guessedName, spot)
            val payload = buildAnswerFeedbackPayload(
                spot = spot,
                guessedName = guessedName,
                guessedYears = guessedYears,
                check = check,
                isCorrect = isCorrect,
                isTimeout = isTimeout,
            )
            val answer = GuessAnswer(
                spot = spot,
                guessedName = guessedName,
                guessedYears = guessedYears,
                isNameCorrect = isCorrect,
            )
            _gameState.update { it.copy(answers = it.answers + answer) }
            _events.emit(GameEvent.ShowAnswerFeedback(payload))
        }
    }

    /**
     * - Gọi [heritage/check] khi có [RankHeritageSpot.id] dạng số.
     * - [isNameAccepted]: đúng nếu **nameScore ≥ 3** hoặc **similarity ≥ 0.7** (xem [HeritageCheckPass]).
     */
    private suspend fun resolveOutcome(
        guess: String,
        spot: RankHeritageSpot,
    ): Pair<Boolean, HeritageCheckResponse?> {
        if (guess.isBlank()) {
            return Pair(false, null)
        }
        val locationId = spot.id.toIntOrNull()
        if (locationId != null) {
            val check = runCatching {
                justSubscribe(
                    source = repository.checkHeritage(
                        HeritageCheckRequest(answer = guess, locationId = locationId),
                    ),
                    progressType = ProgressType.NoProgress,
                ).first()
            }.getOrNull()
            if (check != null) {
                return Pair(check.isNameAccepted(), check)
            }
        }
        val localOk = guess.isNotBlank() && checkNameMatch(guess, spot)
        return Pair(localOk, null)
    }

    private fun localizedAppContext(): Context =
        LocalizationHelper.wrapWithSavedLanguage(context)

    private fun buildAnswerFeedbackPayload(
        spot: RankHeritageSpot,
        guessedName: String,
        guessedYears: Int,
        check: HeritageCheckResponse?,
        isCorrect: Boolean,
        isTimeout: Boolean,
    ): AnswerFeedbackPayload {
        val resCtx = localizedAppContext()
        val titleKind = when {
            isTimeout -> AnswerFeedbackKinds.TIMEOUT
            isCorrect -> AnswerFeedbackKinds.FULL
            else -> {
                val sim = check?.similarity ?: 0.0
                val ns = check?.nameScore ?: 0
                if (sim >= 0.35 || ns >= 2) AnswerFeedbackKinds.PARTIAL
                else AnswerFeedbackKinds.MISSED
            }
        }
        val statusTitle = when (titleKind) {
            AnswerFeedbackKinds.FULL -> resCtx.getString(R.string.game_feedback_title_full)
            AnswerFeedbackKinds.PARTIAL -> resCtx.getString(R.string.game_feedback_title_partial)
            AnswerFeedbackKinds.MISSED -> resCtx.getString(R.string.game_feedback_title_missed)
            AnswerFeedbackKinds.TIMEOUT -> resCtx.getString(R.string.game_feedback_title_timeout)
            else -> resCtx.getString(R.string.game_feedback_title_missed)
        }
        val actualAge = (check?.location?.yearsOld ?: spot.spotAgeYears).coerceAtLeast(0)
        val displayName = check?.location?.name?.takeIf { it.isNotBlank() } ?: spot.name
        val subtitle = resCtx.getString(R.string.game_feedback_subtitle_fmt, displayName, actualAge)
        val description = (check?.location?.description?.takeIf { it.isNotBlank() } ?: spot.note)
            .orEmpty()
            .ifBlank { resCtx.getString(R.string.spot_detail_value_empty) }

        val nsDisplay = (check?.nameScore ?: 0).coerceIn(0, 5)
        val ageS = ageScore05(guessedYears, actualAge)
        val sim01 = (check?.similarity ?: 0.0).toFloat().coerceIn(0f, 1f)
        val pts = (sim01 * 2200f + nsDisplay * 220 + ageS * 180f).roundToInt().coerceAtLeast(0)

        val nameLine = resCtx.getString(R.string.game_feedback_name_line, nsDisplay)
        val ageLine = resCtx.getString(R.string.game_feedback_age_line, ageS)

        val pctInt = (sim01 * 100f).roundToInt().coerceIn(0, 100)
        val simLabel = resCtx.getString(R.string.game_feedback_similarity_fmt, pctInt)
        val diffYears = abs(guessedYears - actualAge)
        val timeline = resCtx.getString(R.string.game_feedback_timeline_fmt, diffYears)

        return AnswerFeedbackPayload(
            titleKind = titleKind,
            statusTitle = statusTitle,
            subtitle = subtitle,
            description = description,
            pointsEarned = pts,
            nameScoreLine = nameLine,
            ageScoreLine = ageLine,
            similarity01 = sim01,
            similarityPercentLabel = simLabel,
            timelineLabel = timeline,
        )
    }

    private fun ageScore05(guessedYears: Int, actualAge: Int): Int {
        val diff = abs(guessedYears - actualAge)
        return when {
            diff <= 30 -> 5
            diff <= 80 -> 4
            diff <= 150 -> 3
            diff <= 300 -> 2
            diff <= 500 -> 1
            else -> 0
        }
    }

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
        const val REQUESTED_RANDOM_COUNT = 10
        private const val FALLBACK_MAX_QUESTIONS = 10
        const val QUESTION_TIME_SECONDS = 120
        const val WARNING_SECONDS = 10
        const val MIN_YEARS = 50
        const val MAX_YEARS = 2000
        const val STEP_YEARS = 50
    }
}

private fun LocationResponse.toRankHeritageSpotOrNull(index: Int): RankHeritageSpot? {
    val la = lat ?: return null
    val ln = lng ?: return null
    return RankHeritageSpot(
        id = id?.toString() ?: "loc_$index",
        rank = difficulty ?: (index + 1),
        name = name.orEmpty(),
        province = region.orEmpty(),
        latitude = la,
        longitude = ln,
        streetViewSearchRadiusMeters = 200,
        note = description,
        spotAgeYears = yearsOld ?: 0,
        alternativeNames = aliases.orEmpty(),
    )
}
