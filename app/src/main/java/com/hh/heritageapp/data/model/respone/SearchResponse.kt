package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("place") val place: Place?,
    @SerializedName("remaining") val remaining: Int?
) {
    data class Place(
        @SerializedName("name") val name: String?,
        @SerializedName("lat") val lat: Double?,
        @SerializedName("lng") val lng: Double?
    )
}
