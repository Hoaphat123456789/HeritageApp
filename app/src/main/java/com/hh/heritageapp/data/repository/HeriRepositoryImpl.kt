package com.hh.heritageapp.data.repository

import com.hh.app.libbase.respone.BaseApiResponse
import com.hh.heritageapp.data.ApiService
import com.hh.heritageapp.data.model.request.*
import com.hh.heritageapp.data.model.respone.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class HeriRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : HeriRepository {

    override fun register(request: RegisterRequest): Flow<BaseApiResponse<UserResponse>> = flow {
        emit(apiService.register(request))
    }

    override fun login(request: LoginRequest): Flow<BaseApiResponse<UserResponse>> = flow {
        emit(apiService.login(request))
    }

    override fun logout(): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.logout())
    }

    override fun getPlayer(): Flow<BaseApiResponse<UserResponse>> = flow {
        emit(apiService.getPlayer())
    }

    override fun refreshToken(): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.refreshToken())
    }

    override fun getLocations(): Flow<BaseApiResponse<List<LocationResponse>>> = flow {
        emit(apiService.getLocations())
    }

    override fun getRandomLocations(count: Int): Flow<BaseApiResponse<List<LocationResponse>>> = flow {
        emit(apiService.getRandomLocations(count))
    }

    override fun checkHeritage(request: HeritageCheckRequest): Flow<BaseApiResponse<HeritageCheckResponse>> = flow {
        emit(apiService.checkHeritage(request))
    }

    override fun getLeaderboard(): Flow<BaseApiResponse<List<UserResponse>>> = flow {
        emit(apiService.getLeaderboard())
    }

    override fun chat(request: ChatRequest): Flow<BaseApiResponse<ChatResponse>> = flow {
        emit(apiService.chat(request))
    }

    override fun updateLevel(request: UpdateLevelRequest): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.updateLevel(request))
    }

    override fun updateRank(request: UpdateRankRequest): Flow<BaseApiResponse<UpdateRankResponse>> = flow {
        emit(apiService.updateRank(request))
    }

    override fun saveHistory(request: HistoryRequest): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.saveHistory(request))
    }

    override fun getNextSet(): Flow<BaseApiResponse<PersonalizeResponse>> = flow {
        emit(apiService.getNextSet())
    }

    override fun searchDiscover(query: String): Flow<BaseApiResponse<SearchResponse>> = flow {
        emit(apiService.searchDiscover(query))
    }

    override fun contribute(request: ContributeRequest): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.contribute(request))
    }

    override fun getContributions(): Flow<BaseApiResponse<List<ContributionResponse>>> = flow {
        emit(apiService.getContributions())
    }
}
