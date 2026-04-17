package com.hh.heritageapp.data

import com.hh.app.libbase.respone.BaseApiResponse
import com.hh.heritageapp.data.model.request.*
import com.hh.heritageapp.data.model.respone.*
import retrofit2.http.*

interface ApiService {

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): BaseApiResponse<UserResponse>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): BaseApiResponse<UserResponse>

    @GET("logout")
    suspend fun logout(): BaseApiResponse<Any>

    @GET("player")
    suspend fun getPlayer(): BaseApiResponse<UserResponse>

    @POST("refresh-token")
    suspend fun refreshToken(): BaseApiResponse<Any>

    @GET("locations")
    suspend fun getLocations(): BaseApiResponse<List<LocationResponse>>

    @GET("locations/random")
    suspend fun getRandomLocations(@Query("count") count: Int): BaseApiResponse<List<LocationResponse>>

    @POST("heritage/check")
    suspend fun checkHeritage(@Body request: HeritageCheckRequest): BaseApiResponse<HeritageCheckResponse>

    @GET("leaderboard")
    suspend fun getLeaderboard(): BaseApiResponse<List<UserResponse>>

    @POST("chat")
    suspend fun chat(@Body request: ChatRequest): BaseApiResponse<ChatResponse>

    @POST("player/update-level")
    suspend fun updateLevel(@Body request: UpdateLevelRequest): BaseApiResponse<Any>

    @POST("player/update-rank")
    suspend fun updateRank(@Body request: UpdateRankRequest): BaseApiResponse<UpdateRankResponse>

    @POST("player/history")
    suspend fun saveHistory(@Body request: HistoryRequest): BaseApiResponse<Any>

    @GET("personalize/next-set")
    suspend fun getNextSet(): BaseApiResponse<PersonalizeResponse>

    @GET("discover/search")
    suspend fun searchDiscover(@Query("query") query: String): BaseApiResponse<SearchResponse>

    @POST("contribute")
    suspend fun contribute(@Body request: ContributeRequest): BaseApiResponse<Any>

    @GET("contribute")
    suspend fun getContributions(): BaseApiResponse<List<ContributionResponse>>
}
