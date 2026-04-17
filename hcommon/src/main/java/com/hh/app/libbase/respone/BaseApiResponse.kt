package com.hh.app.libbase.respone

import com.google.gson.annotations.SerializedName

data class BaseApiResponse<T>(
    @SerializedName("status", alternate = ["statusCode", "Status"])
    val statusCode: String?,
    val message: String?,
    val errorCode: Int?,
    @SerializedName("data", alternate = ["user", "locations", "history", "personalize", "search", "contributions", "leaderboard"])
    val data: T?
)
