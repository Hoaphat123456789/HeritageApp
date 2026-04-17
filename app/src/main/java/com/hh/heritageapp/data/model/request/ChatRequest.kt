package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    @SerializedName("message") val message: String,
    @SerializedName("locationId") val locationId: Int? = null
)
