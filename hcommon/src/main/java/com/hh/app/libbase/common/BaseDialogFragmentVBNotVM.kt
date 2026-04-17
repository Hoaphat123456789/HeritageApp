package com.hh.app.libbase.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding

abstract class BaseDialogFragmentVBNotVM<DB : ViewBinding>(val bindingFactory: (LayoutInflater) -> DB) :
    DialogFragment() {

    protected lateinit var binding: DB private set
    protected open val isFullScreen: Boolean = false

    abstract fun initControl(view: View, savedInstanceState: Bundle?)
    abstract fun listener()

    protected val scope: LifecycleCoroutineScope
        get() {
            return viewLifecycleOwner.lifecycleScope
        }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val widthParam =
            if (isFullScreen) ViewGroup.LayoutParams.MATCH_PARENT else ViewGroup.LayoutParams.WRAP_CONTENT
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            widthParam
        )
    }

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
        initControl(view, savedInstanceState)
        listener()
    }

    override fun onDestroyView() {
        (binding.root.parent as? ViewGroup?)?.endViewTransition(binding.root)
        super.onDestroyView()
    }
}
