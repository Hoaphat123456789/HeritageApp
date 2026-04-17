package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class HeritageCheckRequest(
    @SerializedName("answer") val answer: String,
    @SerializedName("locationId") val locationId: Int
)
