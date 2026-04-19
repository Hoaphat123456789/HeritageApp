package com.hh.heritageapp.di

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 401 trên request đã gắn Bearer → coi như access hết hạn/không hợp lệ: xóa token và báo UI về Login.
 * Không áp dụng cho login/register (401 do sai mật khẩu, không có Bearer).
 */
@Singleton
class UnauthorizedInterceptor @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val sessionExpiredNotifier: SessionExpiredNotifier,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.code != 401) return response

        val hadBearer = request.header("Authorization")?.startsWith("Bearer ", ignoreCase = true) == true
        if (!hadBearer) return response

        val path = request.url.encodedPath
        if (path.contains("login", ignoreCase = true) ||
            path.contains("register", ignoreCase = true)
        ) {
            return response
        }

        tokenProvider.clearToken()
        sessionExpiredNotifier.notifySessionExpired()
        return response
    }
}
