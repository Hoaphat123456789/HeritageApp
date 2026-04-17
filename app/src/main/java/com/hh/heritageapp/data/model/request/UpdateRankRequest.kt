package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class UpdateRankRequest(
    @SerializedName("levelGain") val levelGain: Int,
    @SerializedName("result") val result: String
)
