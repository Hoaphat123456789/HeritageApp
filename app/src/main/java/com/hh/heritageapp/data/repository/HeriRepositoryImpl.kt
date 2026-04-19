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

    override fun getPlayer(): Flow<BaseApiResponse<PlayerProfileResponse>> = flow {
        val profile = apiService.getPlayer()
        emit(
            BaseApiResponse(
                statusCode = profile.status,
                message = null,
                errorCode = null,
                data = profile,
            ),
        )
    }

    override fun refreshToken(): Flow<BaseApiResponse<Any>> = flow {
        emit(apiService.refreshToken())
    }

    override fun getLocations(): Flow<BaseApiResponse<List<LocationResponse>>> = flow {
        emit(apiService.getLocations())
    }

    override fun getRandomLocations(count: Int): Flow<BaseApiResponse<List<LocationResponse>>> = flow {
        val list = apiService.getRandomLocations(count)
        emit(
            BaseApiResponse(
                statusCode = "Success",
                message = null,
                errorCode = null,
                data = list,
            ),
        )
    }

    override fun checkHeritage(request: HeritageCheckRequest): Flow<BaseApiResponse<HeritageCheckResponse>> = flow {
        val body = apiService.checkHeritage(request)
        emit(
            BaseApiResponse(
                statusCode = "Success",
                message = null,
                errorCode = null,
                data = body,
            ),
        )
    }

    override fun getLeaderboard(): Flow<BaseApiResponse<List<UserResponse>>> = flow {
        val list = apiService.getLeaderboard()
        emit(
            BaseApiResponse(
                statusCode = "Success",
                message = null,
                errorCode = null,
                data = list,
            ),
        )
    }

    override fun chat(request: ChatRequest): Flow<BaseApiResponse<ChatResponse>> = flow {
        val body = apiService.chat(request)
        emit(
            BaseApiResponse(
                statusCode = "Success",
                message = null,
                errorCode = null,
                data = body,
            ),
        )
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
