package com.hh.app.libbase.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.view.Window
import androidx.core.graphics.drawable.toDrawable
import com.hh.app.libbase.R
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class DialogLoading @Inject constructor(@ActivityContext context: Context) {
    private val mDialog = Dialog(context, R.style.LoadingDialog)

    init {
        mDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        mDialog.setContentView(R.layout.dialog_loading)
        mDialog.setCancelable(true)
        mDialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
    }

    fun showLoading() {
        mDialog.show()
    }

    fun dismissLoading() {
        if (mDialog.isShowing) {
            mDialog.dismiss()
        }
    }
}