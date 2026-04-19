package com.hh.heritageapp.ui.screen.login

import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.request.LoginRequest
import com.hh.heritageapp.data.model.respone.UserResponse
import com.hh.heritageapp.data.repository.HeriRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: HeriRepository
) : BaseViewModelHerit() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<LoginUiEvent>()
    val uiEvent: SharedFlow<LoginUiEvent> = _uiEvent.asSharedFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { current ->
            val normalized = value.trim()
            current.copy(
                email = normalized,
                emailErrorRes = null
            ).withComputedEnabled()
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { current ->
            current.copy(
                password = value,
                passwordErrorRes = null
            ).withComputedEnabled()
        }
    }

    fun loadSavedCredentials() {
        val remember = sharedPrefHelper.getBoolean(KEY_LOGIN_REMEMBER, false)
        val email = sharedPrefHelper.getString(KEY_LOGIN_EMAIL).orEmpty().trim()
        val password = sharedPrefHelper.getString(KEY_LOGIN_PASSWORD).orEmpty()
        _uiState.update {
            LoginUiState(
                email = email,
                password = password,
                rememberCredentials = remember
            ).withComputedEnabled()
        }
    }

    fun onRememberMeChanged(checked: Boolean) {
        _uiState.update { it.copy(rememberCredentials = checked).withComputedEnabled() }
        if (!checked) {
            sharedPrefHelper.putShareBoolean(KEY_LOGIN_REMEMBER, false)
            sharedPrefHelper.removeKey(KEY_LOGIN_EMAIL)
            sharedPrefHelper.removeKey(KEY_LOGIN_PASSWORD)
        }
    }

    fun onLoginClicked() {
        val current = _uiState.value
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailErrorRes = emailError,
                    passwordErrorRes = passwordError
                ).withComputedEnabled()
            }
            return
        }

        viewModelScope.launch {
            val request = LoginRequest(
                type = "mobile",
                email = current.email,
                password = current.password
            )

            justSubscribe(
                source = repository.login(request),
                progressType = ProgressType.ProgressDialog,
                onLoading = { loading ->
                    _uiState.update { it.copy(isLoading = loading).withComputedEnabled() }
                }
            ).collect { userResponse ->
                persistCredentialsForRememberMe(
                    email = current.email,
                    password = current.password,
                    remember = current.rememberCredentials
                )
                _uiEvent.emit(LoginUiEvent.LoginSuccess(userResponse))
            }
        }
    }

    private fun persistCredentialsForRememberMe(email: String, password: String, remember: Boolean) {
        if (remember) {
            sharedPrefHelper.putShareBoolean(KEY_LOGIN_REMEMBER, true)
            sharedPrefHelper.putShareString(KEY_LOGIN_EMAIL, email)
            sharedPrefHelper.putShareString(KEY_LOGIN_PASSWORD, password)
        } else {
            sharedPrefHelper.putShareBoolean(KEY_LOGIN_REMEMBER, false)
            sharedPrefHelper.removeKey(KEY_LOGIN_EMAIL)
            sharedPrefHelper.removeKey(KEY_LOGIN_PASSWORD)
        }
    }

    companion object {
        private const val KEY_LOGIN_REMEMBER = "login_remember_credentials"
        private const val KEY_LOGIN_EMAIL = "login_saved_email"
        private const val KEY_LOGIN_PASSWORD = "login_saved_password"
    }

    private fun validateEmail(email: String): Int? {
        if (email.isBlank()) return R.string.error_email_required
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return R.string.error_email_invalid
        }
        return null
    }

    private fun validatePassword(password: String): Int? {
        if (password.isBlank()) return R.string.error_password_required
        if (password.length < 6) return R.string.error_password_too_short
        return null
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberCredentials: Boolean = false,
    val emailErrorRes: Int? = null,
    val passwordErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false
) {
    fun withComputedEnabled(): LoginUiState {
        val enabled = !isLoading && email.isNotBlank() && password.isNotBlank()
        return copy(isSubmitEnabled = enabled)
    }
}

sealed interface LoginUiEvent {
    data class LoginSuccess(val user: UserResponse) : LoginUiEvent
}
