package com.hh.app.libbase.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.hh.app.libbase.R

abstract class BaseBottomSheetNotVM<DB : ViewBinding>(val bindingFactory: (LayoutInflater) -> DB) :
    BottomSheetDialogFragment() {
    protected lateinit var binding: DB private set
    protected abstract fun initControl()
    abstract fun listener()

    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = bindingFactory(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupBottomSheetBehavior()
        initControl()
        listener()
    }

    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup)?.endViewTransition(binding.root)
        super.onDestroyView()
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
}