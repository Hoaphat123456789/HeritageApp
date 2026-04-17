package com.hh.app.libbase.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText

object KeyboardUtils {

    interface Listener {
        fun onKeyboardHide()
    }

    @SuppressLint("ClickableViewAccessibility")
    fun setupKeyBoard(view: View) {
        if (view !is EditText || !view.isFocusable) {
            view.setOnTouchListener { v, _ ->
                hideSoftKeyboard(v)
                false
            }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                setupKeyBoard(view.getChildAt(i))
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun setupKeyBoard(view: View, listener: Listener) {
        if (view !is EditText || !view.isFocusable) {
            view.setOnTouchListener { v, _ ->
                hideSoftKeyboard(v)
                listener.onKeyboardHide()
                false
            }
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                setupKeyBoard(view.getChildAt(i), listener)
            }
        }
    }

    fun showSoftKeyboard(activity: Activity) {
        showSoftKeyboard(activity.window.decorView.rootView)
    }

    fun hideSoftKeyboard(activity: Activity) {
        hideSoftKeyboard(activity.window.decorView.rootView)
    }

    fun showSoftKeyboard(view: View?) {
        if (view == null) return
        if (view.requestFocus()) {
            val imm =
                view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    fun hideSoftKeyboard(view: View?) {
        if (view == null) return
        val inputManager =
            view.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputManager.hideSoftInputFromWindow(view.windowToken, 0)
    }
}