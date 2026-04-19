package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class PlayerProfileResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("level") val level: Int?,
    @SerializedName("rank") val rank: Int?,
    @SerializedName("rank_progress") val rankProgress: Int?,
    @SerializedName("avatar_url") val avatarUrl: String?,
    @SerializedName("points") val points: Int?,
    @SerializedName("max_play") val maxPlay: Int?,
    @SerializedName("subscription_plan") val subscriptionPlan: String?,
)
