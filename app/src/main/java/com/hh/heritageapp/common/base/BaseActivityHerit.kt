package com.hh.heritageapp.common.base

import android.view.LayoutInflater
import androidx.viewbinding.ViewBinding
import com.hh.app.libbase.common.BaseActivityVB
import com.hh.app.libbase.common.BaseViewModel
import com.hh.app.libbase.common.TypeFullScreen
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState


abstract class BaseActivityHerit<DB : ViewBinding, VM : BaseViewModel>(bindingFactory: (LayoutInflater) -> DB) :
    BaseActivityVB<DB, VM>(bindingFactory) {

    override val typeFullScreen: TypeFullScreen
        get() = TypeFullScreen.HIDE_NAVIGATION_BAR

    override fun displayError(error: ViewState.Error) {
    }

    override fun showProgressView(progress: ProgressType) {
    }

    override fun hideProgress(idle: ViewState.Idle) {
    }

}