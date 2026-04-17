package com.hh.heritageapp.common.base

import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.viewbinding.ViewBinding
import com.hh.app.libbase.common.BaseFragmentVB
import com.hh.app.libbase.common.BaseViewModel
import com.hh.app.libbase.common.manager.AppErrorManager
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState


abstract class BaseFragmentHerit<VB : ViewBinding, VM : BaseViewModel>(bindingFactory: (LayoutInflater) -> VB) :
    BaseFragmentVB<VB, VM>(bindingFactory) {


    val callback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
        }
    }

    override fun showProgressView(progress: ProgressType) {

    }

    override fun hideProgress(idle: ViewState.Idle) {
    }

    override fun displayError(error: ViewState.Error) {
        if (!error.showError) return
        // Show warning dialog for offline and timeout case
        when (error.code) {
            AppErrorManager.ERROR_CODE_OFFLINE, AppErrorManager.ERROR_CODE_TIMEOUT -> {
                activity?.let { act ->
                    if (!act.isFinishing) {
                        Toast.makeText(act, error.error, Toast.LENGTH_LONG).show()
                    }
                }
            }

            else -> {
                activity?.let { act ->
                    if (!act.isFinishing) {
                        Toast.makeText(act, error.error, Toast.LENGTH_LONG).show()
                    }
                }

            }
        }
    }

}