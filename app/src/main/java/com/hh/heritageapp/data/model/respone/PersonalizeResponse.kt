package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class PersonalizeResponse(
    @SerializedName("strategy") val strategy: String?,
    @SerializedName("reason") val reason: String?,
    @SerializedName("locations") val locations: List<LocationResponse>?
)
