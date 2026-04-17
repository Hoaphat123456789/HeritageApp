package com.hh.app.libbase.common

import android.animation.Animator
import android.animation.AnimatorInflater
import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.createViewModelLazy
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.hh.app.libbase.common.type.ProgressType
import com.hh.app.libbase.common.type.ViewState
import com.hh.app.libbase.permission.PermissionHandler
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach


// This is for ViewBinding
abstract class BaseFragmentVB<VB : ViewBinding, VM : BaseViewModel>(val bindingFactory: (LayoutInflater) -> VB) :
    Fragment() {

    protected lateinit var viewModel: VM private set
    protected lateinit var binding: VB private set
    protected abstract val classTypeOfViewModel: Class<VM>
    private var isDataInitialized = false

    inline fun safeWithActivity(crossinline block: (Activity) -> Unit) {
        val act = activity
        if (act == null || act.isFinishing || act.isDestroyed) {
            return
        }
        if (!isAdded || isDetached || isRemoving) return
        if (view == null) return
        block(act)
    }
    abstract fun initControl(view: View, savedInstanceState: Bundle?)
    open fun listener() {}
    open fun observer() {}

    protected val scope: LifecycleCoroutineScope
        get() {
            return viewLifecycleOwner.lifecycleScope
        }

    /**
     * Lazy initialization of the permission handler
     */
    protected lateinit var permissionHandler: PermissionHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionHandler = PermissionHandler.from(this)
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
        if (!isDataInitialized) {
            initData()
            isDataInitialized = true
        }
    }

    open fun initData() {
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

     fun observeViewModelState(viewModel: BaseViewModel) {
        viewModel.viewStateFlow.filterIsInstance<ViewState.Loading>().map { it.progress }
            .onEach(this::showProgressView).launchIn(scope)

        viewModel.viewStateFlow.filterIsInstance<ViewState.Idle>().onEach(this::hideProgress)
            .launchIn(scope)

        viewModel.viewStateFlow.filterIsInstance<ViewState.Error>().onEach(this::displayError)
            .launchIn(scope)
    }

    abstract fun showProgressView(progress: ProgressType)

    abstract fun hideProgress(idle: ViewState.Idle)

    abstract fun displayError(error: ViewState.Error)

    fun showToast(msg: String, duration: Int = Toast.LENGTH_LONG) {
        Toast.makeText(context, msg, duration).show()
    }

    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup?)?.endViewTransition(binding.root)
        super.onDestroyView()
    }
}
