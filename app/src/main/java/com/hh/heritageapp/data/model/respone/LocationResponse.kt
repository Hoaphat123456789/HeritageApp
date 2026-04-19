package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.JsonAdapter
import com.google.gson.annotations.SerializedName

data class LocationResponse(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("difficulty") val difficulty: Int?,
    @SerializedName("description") val description: String?,
    @SerializedName("lat") val lat: Double?,
    @SerializedName("lng") val lng: Double?,
    @SerializedName("pano_id") val panoId: String?,
    @SerializedName("pano_lat") val panoLat: Double?,
    @SerializedName("pano_lng") val panoLng: Double?,
    @SerializedName("pano_heading") val panoHeading: Double?,
    @SerializedName("pano_status") val panoStatus: String?,
    @SerializedName("pano_verified_at") val panoVerifiedAt: String?,
    @SerializedName("built_year") val builtYear: Int?,
    @JsonAdapter(AliasesDeserializer::class)
    @SerializedName("aliases") val aliases: List<String>?,
    @SerializedName("region") val region: String?,
    @SerializedName("era") val era: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("years_old") val yearsOld: Int?,
    @SerializedName("image_url") val imageUrl: String?,
)
