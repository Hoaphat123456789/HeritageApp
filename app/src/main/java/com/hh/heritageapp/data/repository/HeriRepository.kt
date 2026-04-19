package com.hh.heritageapp.data.repository

import com.hh.app.libbase.respone.BaseApiResponse
import com.hh.heritageapp.data.model.request.*
import com.hh.heritageapp.data.model.respone.*
import kotlinx.coroutines.flow.Flow

interface HeriRepository {
    fun register(request: RegisterRequest): Flow<BaseApiResponse<UserResponse>>
    fun login(request: LoginRequest): Flow<BaseApiResponse<UserResponse>>
    fun logout(): Flow<BaseApiResponse<Any>>
    fun getPlayer(): Flow<BaseApiResponse<PlayerProfileResponse>>
    fun refreshToken(): Flow<BaseApiResponse<Any>>
    fun getLocations(): Flow<BaseApiResponse<List<LocationResponse>>>
    fun getRandomLocations(count: Int): Flow<BaseApiResponse<List<LocationResponse>>>
    fun checkHeritage(request: HeritageCheckRequest): Flow<BaseApiResponse<HeritageCheckResponse>>
    fun getLeaderboard(): Flow<BaseApiResponse<List<UserResponse>>>
    fun chat(request: ChatRequest): Flow<BaseApiResponse<ChatResponse>>
    fun updateLevel(request: UpdateLevelRequest): Flow<BaseApiResponse<Any>>
    fun updateRank(request: UpdateRankRequest): Flow<BaseApiResponse<UpdateRankResponse>>
    fun saveHistory(request: HistoryRequest): Flow<BaseApiResponse<Any>>
    fun getNextSet(): Flow<BaseApiResponse<PersonalizeResponse>>
    fun searchDiscover(query: String): Flow<BaseApiResponse<SearchResponse>>
    fun contribute(request: ContributeRequest): Flow<BaseApiResponse<Any>>
    fun getContributions(): Flow<BaseApiResponse<List<ContributionResponse>>>
}
