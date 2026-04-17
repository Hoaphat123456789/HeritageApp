package com.hh.app.libbase.common.manager

import android.content.Context
import com.google.gson.GsonBuilder
import com.hh.app.libbase.R
import com.hh.app.libbase.common.extension.isNetworkAvailable
import com.hh.app.libbase.common.type.ViewState
import com.hh.app.libbase.respone.ApiException
import com.hh.app.libbase.respone.BaseApiResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.cert.CertificateException
import javax.inject.Inject
import javax.net.ssl.SSLHandshakeException

class AppErrorManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : IErrorManager {

    companion object {
        const val ERROR_CODE_OFFLINE = "offline"
        const val ERROR_CODE_TIMEOUT = "timeout"
    }

    override fun handleError(throwable: Throwable): ViewState.Error {
        when (throwable) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException,
            is SSLHandshakeException,
            is CertificateException,
            is IOException
                -> {
                return if (context.isNetworkAvailable()) {
                    ViewState.Error(
                        ERROR_CODE_TIMEOUT, 
                        context.getString(R.string.server_connection_error)
                    )
                } else {
                    ViewState.Error(
                        ERROR_CODE_OFFLINE,
                        context.getString(R.string.check_your_internet_connection_and_try_again),
                        isOffline = true
                    )
                }
            }

            is HttpException -> {
                return parseHttpException(throwable)
            }

            is ApiException -> {
                return ViewState.Error(error = throwable.message ?: "")
            }

            else -> {
                return ViewState.Error(error = context.getString(R.string.unknown_error))
            }
        }
    }

    private fun parseHttpException(
        throwable: HttpException,
    ): ViewState.Error {
        val errJson = throwable.response()?.errorBody()?.string()

        if (errJson.isNullOrEmpty()) {
            return ViewState.Error(error = context.getString(R.string.unknown_error))
        }
        val errorCode = parseErrorCode(errJson)

        val errorMessage = parseErrorMessage(errJson) ?: context.getString(R.string.unknown_error)

        return ViewState.Error(errorCode.toString(), errorMessage)
    }

    private fun parseErrorCode(errJson: String?): String? {
        return try {
            GsonBuilder().create().fromJson(errJson, BaseApiResponse::class.java).statusCode?.toString()
        } catch (e: Exception) {
            Timber.w(e)
            null
        }
    }

    private fun parseErrorMessage(errJson: String?): String? {
        return try {
            GsonBuilder().create().fromJson(errJson, BaseApiResponse::class.java).message
        } catch (e: Exception) {
            Timber.w(e)
            null
        }
    }

    private fun parseErrorMessage(errJson: ApiException?): String? {
        return try {
            errJson?.message
        } catch (e: Exception) {
            Timber.w(e)
            null
        }
    }
}

interface IErrorManager {
    fun handleError(throwable: Throwable): ViewState.Error
}
