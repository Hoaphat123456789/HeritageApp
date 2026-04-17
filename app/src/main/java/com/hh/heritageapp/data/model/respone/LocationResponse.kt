package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class LocationResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("lat") val lat: Double?,
    @SerializedName("lng") val lng: Double?,
    @SerializedName("years_old") val yearsOld: Int?,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("region") val region: String?,
    @SerializedName("era") val era: String?,
    @SerializedName("difficulty") val difficulty: Int?
)
