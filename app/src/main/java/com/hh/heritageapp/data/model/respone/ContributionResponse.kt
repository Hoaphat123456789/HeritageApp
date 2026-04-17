package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class ContributionResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("lat") val lat: Double?,
    @SerializedName("lng") val lng: Double?,
    @SerializedName("built_year") val builtYear: Int?,
    @SerializedName("aliases") val aliases: String?,
    @SerializedName("region") val region: String?,
    @SerializedName("era") val era: String?,
    @SerializedName("difficulty") val difficulty: Int?,
    @SerializedName("status") val status: String?,
    @SerializedName("created_at") val createdAt: String?
)
