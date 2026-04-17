package com.hh.app.libbase.common

import android.animation.Animator
import android.animation.AnimatorInflater
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.createViewModelLazy
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.hh.app.libbase.R
import com.hh.app.libbase.common.manager.AppErrorManager
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

abstract class BaseDialogFragmentVB<DB : ViewBinding, VM : BaseViewModel>(val bindingFactory: (LayoutInflater) -> DB) :
    DialogFragment() {

    protected lateinit var viewModel: VM private set
    protected lateinit var binding: DB private set

    private val progressTypeMap = mutableMapOf<Int, ProgressType>()
    protected abstract val classTypeOfViewModel: Class<VM>
    abstract fun initControl(view: View, savedInstanceState: Bundle?)
    open fun listener() {}
    open fun observer() {}

    protected val scope: LifecycleCoroutineScope
        get() {
            return viewLifecycleOwner.lifecycleScope
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.CustomDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = bindingFactory(layoutInflater)
        viewModel = createViewModelLazy(classTypeOfViewModel.kotlin, { viewModelStore }).value
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModelState(viewModel)
        initControl(view, savedInstanceState)
        listener()
        observer()
    }

    private fun observeViewModelState(viewModel: BaseViewModel) {
        viewModel.viewStateFlow.filterIsInstance<ViewState.Loading>().map { it.progress }
            .onEach(this::showProgressView).launchIn(scope)

        viewModel.viewStateFlow.filterIsInstance<ViewState.Idle>().onEach(this::hideProgress)
            .launchIn(scope)

        viewModel.viewStateFlow.filterIsInstance<ViewState.Error>().onEach(this::displayError)
            .launchIn(scope)
    }

    open fun showProgressView(progress: ProgressType) {
        progressTypeMap[progress.uuid] = progress
    }

    open fun hideProgress(idle: ViewState.Idle) {

    }


    open fun displayError(error: ViewState.Error) {
        if (!error.showError) return
        // Show warning dialog for offline and timeout case
        when (error.code) {
            AppErrorManager.ERROR_CODE_OFFLINE -> {
            }

            AppErrorManager.ERROR_CODE_TIMEOUT -> {
            }

            else -> {
            }
        }
    }

    /**
     * Because of NavigationUI default is objectAnimator
     * so we need to check in onCreateAnimator instead of onCreateAnimation
     * also other fragments must to use animator directory instead of anim
     */
    override fun onCreateAnimator(transit: Int, enter: Boolean, nextAnim: Int): Animator? {
        if (nextAnim == 0 || !enter) return super.onCreateAnimator(transit, enter, nextAnim)
        return AnimatorInflater.loadAnimator(context, nextAnim).apply {
            addListener(object : Animator.AnimatorListener {

                override fun onAnimationStart(p0: Animator) {
                    (activity as? BaseActivity<*, *>)?.isNavigating = true
                }

                override fun onAnimationEnd(p0: Animator) {
                    (activity as? BaseActivity<*, *>)?.isNavigating = false
                }

                override fun onAnimationCancel(p0: Animator) {
                    (activity as? BaseActivity<*, *>)?.isNavigating = false
                }

                override fun onAnimationRepeat(p0: Animator) {
                    (activity as? BaseActivity<*, *>)?.isNavigating = true
                }
            })
        }
    }


    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup?)?.endViewTransition(binding.root)
        super.onDestroyView()
    }
}
