package com.hh.heritageapp.ui.screen.rank

object AnswerFeedbackKinds {
    const val FULL = "FULL"
    const val PARTIAL = "PARTIAL"
    const val MISSED = "MISSED"
    const val TIMEOUT = "TIMEOUT"
}

/**
 * Dữ liệu hiển thị bottom sheet sau mỗi lần trả lời (build từ API + spot).
 */
data class AnswerFeedbackPayload(
    val titleKind: String,
    val statusTitle: String,
    val subtitle: String,
    val description: String,
    val pointsEarned: Int,
    val nameScoreLine: String,
    val ageScoreLine: String,
    val similarity01: Float,
    val similarityPercentLabel: String,
    val timelineLabel: String,
)
