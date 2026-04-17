package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class HeritageCheckResponse(
    @SerializedName("location") val location: LocationResponse?,
    @SerializedName("user_input") val userInput: String?,
    @SerializedName("translated_input") val translatedInput: String?,
    @SerializedName("expected") val expected: String?,
    @SerializedName("similarity") val similarity: Double?,
    @SerializedName("nameScore") val nameScore: Int?
)
