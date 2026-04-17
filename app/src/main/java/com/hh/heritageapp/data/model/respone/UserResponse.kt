package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("level") val level: Int?,
    @SerializedName("rank") val rank: Int?,
    @SerializedName("rank_progress") val rankProgress: Int?,
    @SerializedName("accessToken") val accessToken: String?,
    @SerializedName("refreshToken") val refreshToken: String?
)
