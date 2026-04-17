package com.hh.app.libbase.common.extension

import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.navigation.NavDirections
import androidx.navigation.fragment.DialogFragmentNavigator
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.findNavController

fun Fragment.safeNavigateFromNavController(directions: NavDirections) {
    val navController = findNavController()
    val nav = navController.currentDestination
    if (nav is FragmentNavigator.Destination && javaClass.name == nav.className) {
        navController.navigate(directions)
    }
}

fun DialogFragment.safeNavigateFromNavController(directions: NavDirections) {
    val navController = findNavController()
    val nav = navController.currentDestination
    if (nav is DialogFragmentNavigator.Destination && javaClass.name == nav.className) {
        navController.navigate(directions)
    }
}

fun <T> Fragment.getNavigationResult(key: String = "result") =
    findNavController().currentBackStackEntry?.savedStateHandle?.get<T>(key)

fun <T> Fragment.getNavigationResultLiveData(key: String = "result") =
    findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<T>(key)

fun <T> Fragment.setNavigationResult(result: T, key: String = "result") {
    findNavController().previousBackStackEntry?.savedStateHandle?.set(key, result)
}

fun <T> Fragment.clearNavigationResult(key: String = "result") {
    findNavController().currentBackStackEntry?.savedStateHandle?.remove<T>(key)
}
