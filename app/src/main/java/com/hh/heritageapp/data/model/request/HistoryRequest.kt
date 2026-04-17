package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class HistoryRequest(
    @SerializedName("locationId") val locationId: Int,
    @SerializedName("score") val score: Double,
    @SerializedName("nameScore") val nameScore: Int,
    @SerializedName("ageScore") val ageScore: Int,
    @SerializedName("difficulty") val difficulty: Int? = 1
)
