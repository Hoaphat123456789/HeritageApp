package com.hh.heritageapp.data.model.request

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("type") val type: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)
