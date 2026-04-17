package com.hh.heritageapp.ui.screen.register

import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.FragmentRegisterBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : BaseFragmentHerit<FragmentRegisterBinding, RegisterViewModel>({
    FragmentRegisterBinding.inflate(it)
}) {

    override val classTypeOfViewModel: Class<RegisterViewModel>
        get() = RegisterViewModel::class.java

    override fun initControl(view: View, savedInstanceState: Bundle?) {
    }

    override fun listener() {
        binding.etAlias.doAfterTextChanged { text ->
            viewModel.onAliasChanged(text?.toString().orEmpty())
        }

        binding.etEmail.doAfterTextChanged { text ->
            viewModel.onEmailChanged(text?.toString().orEmpty())
        }

        binding.etPassword.doAfterTextChanged { text ->
            viewModel.onPasswordChanged(text?.toString().orEmpty())
        }

        binding.etConfirmPassword.doAfterTextChanged { text ->
            viewModel.onConfirmPasswordChanged(text?.toString().orEmpty())
        }

        binding.btnRegister.setOnClickListener { viewModel.onRegisterClicked() }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.tvEnterArchive.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun observer() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.aliasInputLayout.error = state.aliasErrorRes?.let(::getString)
                        binding.emailInputLayout.error = state.emailErrorRes?.let(::getString)
                        binding.passwordInputLayout.error = state.passwordErrorRes?.let(::getString)
                        binding.confirmPasswordInputLayout.error = state.confirmPasswordErrorRes?.let(::getString)
                        binding.btnRegister.isEnabled = state.isSubmitEnabled
                        binding.btnRegister.alpha = if (state.isSubmitEnabled) 1f else 0.6f
                        binding.btnRegister.text =
                            if (state.isLoading) getString(R.string.register_loading) else getString(R.string.register_button)
                    }
                }

                launch {
                    viewModel.uiEvent.collect { event ->
                        if (event is RegisterUiEvent.RegisterSuccess) {
                            findNavController().popBackStack()
                        }
                    }
                }
            }
        }
    }
}
