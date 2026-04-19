package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    @SerializedName("type") val type: String,
    @SerializedName("message") val message: String,
    @SerializedName("locationId") val locationId: Int? = null
)
