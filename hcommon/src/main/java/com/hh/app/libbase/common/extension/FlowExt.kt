package com.hh.app.libbase.common.extension

import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

fun <T> Flow<T>.collectIn(
    scope: CoroutineScope,
    lifecycle: Lifecycle,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    collector: suspend (T) -> Unit
) {
    scope.launch {
        lifecycle.repeatOnLifecycle(state) {
            collect { collector(it) }
        }
    }
}

fun <T> Flow<T>.collectIn(
    owner: LifecycleOwner,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    collector: suspend (T) -> Unit
) {
    owner.lifecycleScope.launch {
        owner.lifecycle.repeatOnLifecycle(state) {
            collect { collector(it) }
        }
    }
}

fun <T> Flow<T>.collectIn(
    fragment: Fragment,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    collector: suspend (T) -> Unit
) {
    fragment.viewLifecycleOwner.lifecycleScope.launch {
        fragment.viewLifecycleOwner.lifecycle.repeatOnLifecycle(state) {
            collect { collector(it) }
        }
    }
}

fun <T> Flow<T>.collectOnce(
    fragment: Fragment,
    collector: suspend (T) -> Unit
) {
    fragment.viewLifecycleOwner.lifecycleScope.launch {
        firstOrNull()?.let { collector(it) }
    }
}

fun <T> CoroutineScope.collectFlow(flow: Flow<T>, action: suspend (T) -> Unit) {
    launch {
        flow.collect { action(it) }
    }
}
