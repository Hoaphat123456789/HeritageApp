package com.hh.app.libbase.common

import android.animation.Animator
import android.animation.AnimatorInflater
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.createViewModelLazy
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

abstract class BaseBottomSheetVB<DB : ViewBinding, VM : BaseViewModel>(val bindingFactory: (LayoutInflater) -> DB) :
    BottomSheetDialogFragment() {

    protected lateinit var viewModel: VM private set
    protected lateinit var binding: DB private set

    protected abstract val classTypeOfViewModel: Class<VM>

    protected abstract fun initControl()
    protected abstract fun listener()

//    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = bindingFactory(layoutInflater)
        viewModel = createViewModelLazy(classTypeOfViewModel.kotlin, { viewModelStore }).value
        return binding.root
    }

//    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
//        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
//        dialog.setOnShowListener {
//            val bottomSheet =
//                dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
//            bottomSheet?.let {
//                val behavior = BottomSheetBehavior.from(it)
//                behavior.skipCollapsed = true
//                behavior.state = BottomSheetBehavior.STATE_EXPANDED
//            }
//        }
//        return dialog
//    }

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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomSheetBehavior()
        initControl()
        listener()
    }

    private fun setupBottomSheetBehavior() {
        dialog?.let { dialog ->
            val bottomSheetDialog = dialog as com.google.android.material.bottomsheet.BottomSheetDialog
            val bottomSheet = bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let { sheet ->
                val behavior = com.google.android.material.bottomsheet.BottomSheetBehavior.from(sheet)
                behavior.state = com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isHideable = true
                behavior.isDraggable = true
            }
        }
    }

    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup)?.endViewTransition(binding.root)
        super.onDestroyView()
    }
}