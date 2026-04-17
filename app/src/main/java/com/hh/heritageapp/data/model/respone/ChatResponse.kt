package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    @SerializedName("reply") val reply: String?
)
