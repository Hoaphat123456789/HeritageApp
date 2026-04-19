package com.hh.heritageapp.data.model.respone

import com.google.gson.annotations.SerializedName

data class RefreshTokenResponse(
    @SerializedName("status") val status: String?,
    @SerializedName("accessToken") val accessToken: String?
)
