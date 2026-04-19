package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class HeritageCheckResponse(
    @SerializedName("location") val location: HeritageCheckLocationResponse?,
    @SerializedName("user_input") val userInput: String?,
    @SerializedName("translated_input") val translatedInput: String?,
    @SerializedName("expected") val expected: String?,
    @SerializedName("aliases") val aliases: List<String>?,
    @SerializedName("similarity") val similarity: Double?,
    @SerializedName("nameScore") val nameScore: Int?,
)

/**
 * Đạt khi **ít nhất một** điều kiện sau:
 * - [nameScore] ≥ [HeritageCheckPass.NAME_SCORE_MIN] (mặc định 3/5), **hoặc**
 * - [similarity] ≥ [HeritageCheckPass.SIMILARITY_MIN] (mặc định 0.7 = 70%).
 *
 * Hai chỉ số đo mức khớp tên so với đáp án server; không phải cộng dồn.
 */
fun HeritageCheckResponse.isNameAccepted(): Boolean {
    val ns = nameScore
    val sim = similarity
    if (ns != null && ns >= HeritageCheckPass.NAME_SCORE_MIN) return true
    if (sim != null && sim >= HeritageCheckPass.SIMILARITY_MIN) return true
    return false
}

object HeritageCheckPass {
    const val NAME_SCORE_MIN = 3
    const val SIMILARITY_MIN = 0.7
}
