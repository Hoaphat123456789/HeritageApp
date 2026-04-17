package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class UpdateLevelRequest(
    @SerializedName("levelGain") val levelGain: Int
)
