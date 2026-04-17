package com.hh.app.libbase.common.extension

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Executes [action] once when this [LifecycleOwner] reaches [Lifecycle.State.RESUMED].
 * Automatically removes the observer after execution or on destroy.
 */
fun LifecycleOwner.runWhenResumed(action: () -> Unit) {
    lifecycle.addObserver(object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    lifecycle.removeObserver(this)
                    action()
                }
                Lifecycle.Event.ON_DESTROY -> {
                    lifecycle.removeObserver(this)
                }
                else -> Unit
            }
        }
    })
}

/**
 * Executes [action] once when this [LifecycleOwner] reaches [Lifecycle.State.STARTED].
 */
fun LifecycleOwner.runWhenStarted(action: () -> Unit) {
    lifecycle.addObserver(object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            when (event) {
                Lifecycle.Event.ON_START -> {
                    lifecycle.removeObserver(this)
                    action()
                }
                Lifecycle.Event.ON_DESTROY -> {
                    lifecycle.removeObserver(this)
                }
                else -> Unit
            }
        }
    })
}
