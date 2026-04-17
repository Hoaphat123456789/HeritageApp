package com.hh.app.libbase.dialog.progress

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.hh.app.libbase.R
import com.hh.app.libbase.common.BaseDialogFragmentVB
import com.hh.app.libbase.databinding.DialogLoadingBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class ProgressDialog : BaseDialogFragmentVB<DialogLoadingBinding, ProgressDialogViewModel>({
    DialogLoadingBinding.inflate(it)
}) {

    companion object {
        const val TIMEOUT = 30 * 1000L
    }

    private var shouldShow: Boolean? = null
    private var jobCancel: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeData()
        isCancelable = false
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return Dialog(ContextThemeWrapper(requireActivity(), R.style.DialogAnimation)).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
        }
    }

    override fun onStart() {
        super.onStart()
        setupDialogStyle()
    }

    override fun onResume() {
        super.onResume()
        // dismiss the dialog when back from a fragment to the previous one
        if (shouldShow == false) {
            this.hideProgress()
        }
    }

    override fun onDetach() {
        hideProgress()
        super.onDetach()
    }


    private fun observeData() {
    }


    private fun setupDialogStyle() {
        dialog?.window?.apply {
            val width = ViewGroup.LayoutParams.WRAP_CONTENT
            val height = ViewGroup.LayoutParams.WRAP_CONTENT
            setLayout(width, height)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

//            // Center the dialog
            setGravity(Gravity.CENTER)
//
//            // Remove dimming effect
            attributes?.apply {
                dimAmount = 0.0F
                flags = flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND.inv()
            }

            // Keep system navigation bar color consistent
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

        }
    }

    fun showProgress(fm: FragmentManager, timeout: Long = TIMEOUT) {
        if (true == shouldShow) return
        shouldShow = true
        if (!this.isAdded && this.dialog?.isShowing != true) {
            runCatching {
                this.show(fm, null)
                jobCancel?.cancel()
                jobCancel = lifecycleScope.launch {
                    delay(timeout)
                    hideProgress()
                }
            }
        }
    }

    fun hideProgress() {
        shouldShow = false
        if (this.isAdded && this.dialog?.isShowing == true) {
            this.dismissAllowingStateLoss()
        }
    }

    override val classTypeOfViewModel: Class<ProgressDialogViewModel>
        get() = ProgressDialogViewModel::class.java


    override fun initControl(view: View, savedInstanceState: Bundle?) {
        viewModel.apply {

        }
    }
}