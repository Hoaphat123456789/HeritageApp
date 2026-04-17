package com.hh.app.libbase.common.extension

import android.app.Activity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager

fun FragmentActivity.getTopFragment(): Fragment? {
    val fm = supportFragmentManager
    val count = fm.backStackEntryCount
    if (count == 0) return null
    val tag = fm.getBackStackEntryAt(count - 1).name
    return fm.findFragmentByTag(tag)
}

inline fun Fragment.withSafeActivity(block: (Activity) -> Unit) {
    val act = activity ?: return
    if (!isAdded || isDetached || view == null) return
    if (act.isFinishing || act.isDestroyed) return
    block(act)
}

val Fragment.isSafe: Boolean
    get() = isAdded && activity != null && view != null

fun Fragment.switchFragmentFullSlide(fragmentActivity: FragmentActivity, containerViewId: Int) {
    val tag = this::class.simpleName
    fragmentActivity.supportFragmentManager.beginTransaction().apply {
        add(containerViewId, this@switchFragmentFullSlide, tag)
        addToBackStack(tag)
        commitAllowingStateLoss()
    }
}

fun Fragment.switchFragmentTab(
    fragmentActivity: FragmentActivity,
    containerViewId: Int,
    tag: String
) {
    val fm = fragmentActivity.supportFragmentManager
    if (fm.findFragmentByTag(tag) != null) return
    clearBackStack(fm)
    fm.beginTransaction().apply {
        add(containerViewId, this@switchFragmentTab, tag)
        addToBackStack(tag)
        commitAllowingStateLoss()
    }
}

private fun clearBackStack(fm: FragmentManager) {
    val count = fm.backStackEntryCount
    if (count == 0) return
    fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
}

fun Fragment.replaceFragment(fragmentActivity: FragmentActivity, containerViewId: Int) {
    val tag = this::class.simpleName
    fragmentActivity.supportFragmentManager
        .beginTransaction()
        .replace(containerViewId, this, tag)
        .addToBackStack(tag)
        .commitAllowingStateLoss()
}

fun Fragment.addFragment(fragmentActivity: FragmentActivity, containerViewId: Int) {
    val tag = this::class.simpleName
    fragmentActivity.supportFragmentManager
        .beginTransaction()
        .add(containerViewId, this, tag)
        .addToBackStack(tag)
        .commitAllowingStateLoss()
}
