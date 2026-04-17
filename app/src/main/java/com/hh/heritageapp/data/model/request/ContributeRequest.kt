package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class ContributeRequest(
    @SerializedName("name") val name: String,
    @SerializedName("mapsUrl") val mapsUrl: String,
    @SerializedName("userDescription") val userDescription: String? = null
)
