package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class UpdateRankResponse(
    @SerializedName("rank") val rank: Int?,
    @SerializedName("rank_progress") val rankProgress: Int?,
    @SerializedName("level") val level: Int?
)
