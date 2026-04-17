package com.hh.app.libbase.common

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import com.hh.app.libbase.dialog.DialogLoading
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

abstract class BaseActivity<DB : ViewDataBinding, VM : BaseViewModel>(val bindingFactory: (LayoutInflater) -> DB) :
    AppCompatActivity() {

    @Inject
    lateinit var dialogLoading: DialogLoading

    protected lateinit var viewModel: VM private set
    protected lateinit var binding: DB private set
    protected abstract val classTypeOfViewModel: Class<VM>
    var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[classTypeOfViewModel]
        binding = bindingFactory(layoutInflater)

        setStatusBarColor(window = window, color = Color.TRANSPARENT)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        setContentView(binding.root)

        binding.lifecycleOwner = this
//        binding.setVariable(BR.viewModel, viewModel)
        observeViewModelState(viewModel)
        initControl(savedInstanceState)
    }

    fun setStatusBarColor(window: Window, color: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) { // Android 15+
            window.decorView.setOnApplyWindowInsetsListener { view, insets ->
                view.setBackgroundColor(color)
                insets
            }
        } else {
            // For Android 14 and below
            window.statusBarColor = color
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        return if (isNavigating) {
            true
        } else {
            super.dispatchTouchEvent(ev)
        }
    }

    fun showLoading() {
        dialogLoading.showLoading()
    }

    fun hideLoading() {
        dialogLoading.dismissLoading()
    }


    protected abstract fun initControl(savedInstanceState: Bundle?)

    abstract fun displayError(error: ViewState.Error)

    protected val scope: LifecycleCoroutineScope
        get() {
            return lifecycleScope
        }

    private fun observeViewModelState(viewModel: BaseViewModel) {
        viewModel.viewStateFlow
            .filterIsInstance<ViewState.Loading>()
            .map { it.progress }
            .onEach(this::showProgressView)
            .launchIn(scope)

        viewModel.viewStateFlow
            .filterIsInstance<ViewState.Idle>()
            .onEach(this::hideProgress)
            .launchIn(scope)

        viewModel.viewStateFlow
            .filterIsInstance<ViewState.Error>()
            .onEach(this::displayError)
            .launchIn(scope)
    }

    abstract fun showProgressView(progress: ProgressType)

    abstract fun hideProgress(idle: ViewState.Idle)

}