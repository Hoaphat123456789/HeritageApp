package com.hh.app.libbase.common

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import com.hh.app.libbase.dialog.DialogLoading
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

abstract class BaseActivityVB<VB : ViewBinding, VM : BaseViewModel>(
    private val bindingFactory: (LayoutInflater) -> VB,
) : AppCompatActivity() {

    @Inject
    lateinit var dialogLoading: DialogLoading

    protected lateinit var binding: VB
        private set

    protected lateinit var viewModel: VM private set
    protected abstract val classTypeOfViewModel: Class<VM>

    protected val scope: LifecycleCoroutineScope
        get() {
            return lifecycleScope
        }
    protected open val typeFullScreen: TypeFullScreen = TypeFullScreen.HIDE_BOTH
    var isNavigating = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocalizationHelper.wrapWithSavedLanguage(newBase))
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = ViewModelProvider(this)[classTypeOfViewModel]
        binding = bindingFactory(layoutInflater)
        setContentView(binding.root)
        hideSystemUI()
        observeViewModelState()
        initControl(savedInstanceState)
        listener()
        observer()
    }


    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        return if (isNavigating) true else super.dispatchTouchEvent(ev)
    }

    fun showLoading() {
        dialogLoading.showLoading()
    }

    fun hideLoading() {
        dialogLoading.dismissLoading()
    }

    private fun hideSystemUI() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        when (typeFullScreen) {
            TypeFullScreen.HIDE_NAVIGATION_BAR -> {
                controller.hide(WindowInsetsCompat.Type.navigationBars())
            }

            TypeFullScreen.HIDE_STATUS_BAR -> {
                controller.hide(WindowInsetsCompat.Type.statusBars())
            }

            TypeFullScreen.HIDE_BOTH -> {
                controller.hide(
                    WindowInsetsCompat.Type.statusBars() or
                            WindowInsetsCompat.Type.navigationBars()
                )
            }

            TypeFullScreen.NORMAL -> {
                controller.show(
                    WindowInsetsCompat.Type.statusBars() or
                            WindowInsetsCompat.Type.navigationBars()
                )
            }
        }

        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    protected abstract fun initControl(savedInstanceState: Bundle?)
    open fun listener() {}
    open fun observer() {}

    abstract fun displayError(error: ViewState.Error)

    private fun observeViewModelState() {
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

enum class TypeFullScreen {
    HIDE_NAVIGATION_BAR,
    HIDE_STATUS_BAR,
    HIDE_BOTH,
    NORMAL
}