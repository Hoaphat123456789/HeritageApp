package com.hh.heritageapp.ui.screen.rank

data class GuessAnswer(
    val spot: RankHeritageSpot,
    val guessedName: String,
    val guessedYears: Int,
    val isNameCorrect: Boolean,
)

data class GameState(
    val spots: List<RankHeritageSpot> = emptyList(),
    val currentIndex: Int = 0,
    val timeRemainingSeconds: Int = GameViewModel.QUESTION_TIME_SECONDS,
    val answers: List<GuessAnswer> = emptyList(),
    val isLoading: Boolean = true,
) {
    val currentSpot: RankHeritageSpot? get() = spots.getOrNull(currentIndex)
    val progressText: String get() = "${answers.size}/${spots.size}"
    val totalQuestions: Int get() = spots.size
    val isAllAnswered: Boolean get() = answers.size >= spots.size && spots.isNotEmpty()
    val correctCount: Int get() = answers.count { it.isNameCorrect }

    val timerText: String
        get() {
            val m = timeRemainingSeconds / 60
            val s = timeRemainingSeconds % 60
            return "%02d:%02d".format(m, s)
        }
}

sealed class GameEvent {
    data class ShowAnswerFeedback(val payload: AnswerFeedbackPayload) : GameEvent()
    data object ShowNextCountdown : GameEvent()
    data object TimerWarning : GameEvent()
}
