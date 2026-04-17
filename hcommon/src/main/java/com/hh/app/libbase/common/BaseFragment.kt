package com.hh.app.libbase.common

import android.animation.Animator
import android.animation.AnimatorInflater
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.fragment.app.createViewModelLazy
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.lifecycleScope
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

abstract class BaseFragment<DB : ViewDataBinding, VM : BaseViewModel>(val bindingFactory: (LayoutInflater) -> DB) :
    Fragment() {

    protected lateinit var viewModel: VM private set
    protected lateinit var binding: DB private set
    protected abstract val classTypeOfViewModel: Class<VM>
    abstract fun initControl(view: View, savedInstanceState: Bundle?)
//        View Model
//    protected val viewModel: VM by lazy {
//        ViewModelProvider(this)[classTypeOfViewModel]
//    }

    protected val scope: LifecycleCoroutineScope
        get() {
            return viewLifecycleOwner.lifecycleScope
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = bindingFactory(layoutInflater)
        viewModel = createViewModelLazy(classTypeOfViewModel.kotlin, { viewModelStore }).value
//        binding.setVariable(BR.viewModel, viewModel)
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModelState(viewModel)
        initControl(view, savedInstanceState)
    }


    /**
     * Because of NavigationUI default is objectAnimator
     * so we need to check in onCreateAnimator instead of onCreateAnimation
     * also other fragments must to use animator directory instead of anim
     * @see NavigationUI.onNavDestinationSelected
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

    abstract fun displayError(error: ViewState.Error)

    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup?)?.endViewTransition(binding.root)
        super.onDestroyView()
    }
}