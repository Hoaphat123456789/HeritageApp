package com.hh.heritageapp.ui.screen.login

import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentLoginBinding
import com.hh.heritageapp.di.TokenProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : BaseFragmentHerit<FragmentLoginBinding, LoginViewModel>({
    FragmentLoginBinding.inflate(it)
}) {

    @Inject
    lateinit var tokenProvider: TokenProvider

    override val classTypeOfViewModel: Class<LoginViewModel>
        get() = LoginViewModel::class.java

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            viewModel.loadSavedCredentials()
        }
        val state = viewModel.uiState.value
        binding.etEmail.setText(state.email)
        binding.etPassword.setText(state.password)
        binding.cbRememberMe.isChecked = state.rememberCredentials
    }

    override fun listener() {
        binding.etEmail.doAfterTextChanged { text ->
            viewModel.onEmailChanged(text?.toString().orEmpty())
        }

        binding.etPassword.doAfterTextChanged { text ->
            viewModel.onPasswordChanged(text?.toString().orEmpty())
        }

        binding.btnLogin.setOnClickListener {
            viewModel.onLoginClicked()
        }

        binding.cbRememberMe.setOnCheckedChangeListener { _, isChecked ->
            viewModel.onRememberMeChanged(isChecked)
        }

        binding.tvGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }

    override fun observer() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.emailInputLayout.error = state.emailErrorRes?.let(::getString)
                        binding.passwordInputLayout.error = state.passwordErrorRes?.let(::getString)
                        binding.btnLogin.isEnabled = state.isSubmitEnabled
                        binding.btnLogin.alpha = if (state.isSubmitEnabled) 1f else 0.6f
                        binding.btnLogin.text =
                            if (state.isLoading) getString(R.string.login_loading) else getString(R.string.login_enter_archive)
                    }
                }

                launch {
                    viewModel.uiEvent.collect { event ->
                        if (event is LoginUiEvent.LoginSuccess) {
                            tokenProvider.saveToken(
                                event.user.accessToken.toString(),
                                event.user.refreshToken.toString()
                            )
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                        }
                    }
                }
            }
        }
    }
}
