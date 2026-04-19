package com.hh.heritageapp.ui.screen.main

import android.os.Bundle
import android.view.View
import androidx.appcompat.graphics.drawable.DrawerArrowDrawable
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.GravityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.onNavDestinationSelected
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseActivityHerit
import com.hh.heritageapp.databinding.ActivityMainBinding
import com.hh.heritageapp.di.SessionExpiredNotifier
import com.hh.heritageapp.di.TokenProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : BaseActivityHerit<ActivityMainBinding, MainViewModel>({
    ActivityMainBinding.inflate(it)
}) {

    @Inject
    lateinit var tokenProvider: TokenProvider

    @Inject
    lateinit var sessionExpiredNotifier: SessionExpiredNotifier

    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    override val classTypeOfViewModel: Class<MainViewModel>
        get() = MainViewModel::class.java

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
    }

    override fun initControl(savedInstanceState: Bundle?) {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val navGraph = navController.navInflater.inflate(R.navigation.nav_graph)
        if (tokenProvider.isLoggedIn()) {
            navGraph.setStartDestination(R.id.homeFragment)
        } else {
            navGraph.setStartDestination(R.id.loginFragment)
        }
        navController.graph = navGraph
        // ------------------------------------------

        setSupportActionBar(binding.toolbar)

        val topLevelDestinations = setOf(
            R.id.homeFragment,
            R.id.mapFragment,
            R.id.rankFragment,
            R.id.boardFragment,
            R.id.studyFragment
        )

        appBarConfiguration = AppBarConfiguration(topLevelDestinations, binding.drawerLayout)

        setupActionBarWithNavController(navController, appBarConfiguration)
        applyToolbarIconTint()

        binding.bottomNav.setupWithNavController(navController)
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            val handled = when (menuItem.itemId) {
                R.id.menu_change_language -> {
                    toggleLanguage()
                    true
                }

                R.id.menu_logout -> {
                    performLogout()
                    true
                }

                else -> menuItem.onNavDestinationSelected(navController)
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            handled
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when {
                destination.id in topLevelDestinations -> {
                    binding.bottomNav.visibility = View.VISIBLE
                    binding.toolbar.visibility = View.VISIBLE
                }

                destination.id == R.id.loginFragment || destination.id == R.id.registerFragment -> {
                    binding.bottomNav.visibility = View.GONE
                    binding.toolbar.visibility = View.GONE
                }

                else -> {
                    binding.bottomNav.visibility = View.GONE
                    binding.toolbar.visibility = View.VISIBLE
                }
            }
            applyToolbarIconTint()
        }

        updateLanguageIcon()
    }

    override fun listener() {
    }

    override fun observer() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.logoutEvent.collect {
                        navigateToLoginClearingSession()
                    }
                }
                launch {
                    sessionExpiredNotifier.events.collect {
                        navigateToLoginClearingSession()
                    }
                }
            }
        }
    }

    private fun navigateToLoginClearingSession() {
        tokenProvider.clearToken()
        if (navController.currentDestination?.id == R.id.loginFragment) return
        navController.navigate(
            R.id.loginFragment,
            null,
            NavOptions.Builder()
                .setPopUpTo(R.id.homeFragment, true)
                .build()
        )
    }

    private fun updateLanguageIcon() {
        val currentLang = viewModel.getLocaleShare() ?: "vi"
        if (currentLang == "vi") {
        } else {
        }
    }

    private fun toggleLanguage() {
        val currentLang = viewModel.getLocaleShare() ?: "vi"
        val newLang = if (currentLang == "vi") "en" else "vi"
        viewModel.setLocaleShare(newLang)
        recreate()
    }

    private fun performLogout() {
        viewModel.logout()
    }

    private fun applyToolbarIconTint() {
        val iconColor = ContextCompat.getColor(this, R.color.color_pri01)
        binding.toolbar.navigationIcon?.mutate()?.setTint(iconColor)
        (binding.toolbar.navigationIcon as? DrawerArrowDrawable)?.color = iconColor
        binding.toolbar.overflowIcon?.mutate()?.setTint(iconColor)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}
