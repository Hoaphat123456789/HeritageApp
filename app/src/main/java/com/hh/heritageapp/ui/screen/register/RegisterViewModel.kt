package com.hh.heritageapp.ui.screen.register

import androidx.lifecycle.viewModelScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseViewModelHerit
import com.hh.heritageapp.data.model.request.RegisterRequest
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
class RegisterViewModel @Inject constructor(
    private val repository: HeriRepository
) : BaseViewModelHerit() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<RegisterUiEvent>()
    val uiEvent: SharedFlow<RegisterUiEvent> = _uiEvent.asSharedFlow()

    fun onAliasChanged(value: String) {
        _uiState.update { it.copy(alias = value.trim(), aliasErrorRes = null).withComputedEnabled() }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value.trim(), emailErrorRes = null).withComputedEnabled() }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { current ->
            current.copy(password = value, passwordErrorRes = null, confirmPasswordErrorRes = null)
                .withComputedEnabled()
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { current ->
            current.copy(confirmPassword = value, confirmPasswordErrorRes = null).withComputedEnabled()
        }
    }

    fun onRegisterClicked() {
        val current = _uiState.value
        val aliasError = validateAlias(current.alias)
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)
        val confirmPasswordError = validateConfirmPassword(current.password, current.confirmPassword)

        if (aliasError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.update {
                it.copy(
                    aliasErrorRes = aliasError,
                    emailErrorRes = emailError,
                    passwordErrorRes = passwordError,
                    confirmPasswordErrorRes = confirmPasswordError
                ).withComputedEnabled()
            }
            return
        }

        viewModelScope.launch {
            val request = RegisterRequest(
                type = "mobile",
                name = current.alias,
                email = current.email,
                password = current.password
            )

            justSubscribe(
                source = repository.register(request),
                progressType = ProgressType.ProgressDialog,
                onLoading = { loading ->
                    _uiState.update { it.copy(isLoading = loading).withComputedEnabled() }
                }
            ).collect {
                _uiEvent.emit(RegisterUiEvent.RegisterSuccess)
            }
        }
    }

    private fun validateAlias(alias: String): Int? {
        if (alias.isBlank()) return R.string.error_alias_required
        return null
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

    private fun validateConfirmPassword(password: String, confirm: String): Int? {
        if (confirm.isBlank()) return R.string.error_confirm_password_required
        if (password != confirm) return R.string.error_confirm_password_mismatch
        return null
    }
}

data class RegisterUiState(
    val alias: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val aliasErrorRes: Int? = null,
    val emailErrorRes: Int? = null,
    val passwordErrorRes: Int? = null,
    val confirmPasswordErrorRes: Int? = null,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false
) {
    fun withComputedEnabled(): RegisterUiState {
        val enabled = !isLoading &&
            alias.isNotBlank() &&
            email.isNotBlank() &&
            password.isNotBlank() &&
            confirmPassword.isNotBlank()
        return copy(isSubmitEnabled = enabled)
    }
}

sealed interface RegisterUiEvent {
    data object RegisterSuccess : RegisterUiEvent
}
