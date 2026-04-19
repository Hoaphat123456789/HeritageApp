package com.hh.heritageapp.ui.screen.home

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentHomeBinding
import com.hh.heritageapp.ui.screen.rank.CountdownDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : BaseFragmentHerit<FragmentHomeBinding, HomeViewModel>({
    FragmentHomeBinding.inflate(it)
}) {

    private val homeAdapter by lazy {
        HomeAdapter(
            onStartGuessing = { showCountdownDialog() },
            onViewMap = { toast(getString(R.string.view_map)) },
            onSeeAll = { toast(getString(R.string.see_all)) },
            onEmbark = { toast(getString(R.string.embark)) },
            onGlobalStandings = { toast(getString(R.string.global_standings)) },
        )
    }

    override val classTypeOfViewModel: Class<HomeViewModel>
        get() = HomeViewModel::class.java

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = homeAdapter
        }
    }

    override fun observer() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.homeContent.collect { items ->
                    homeAdapter.submitList(items)
                }
            }
        }
    }

    override fun listener() {
        childFragmentManager.setFragmentResultListener(
            CountdownDialog.RESULT_KEY,
            viewLifecycleOwner,
        ) { _, _ ->
            findNavController().navigate(R.id.gameFragment)
        }
    }

    private fun showCountdownDialog() {
        if (childFragmentManager.findFragmentByTag(CountdownDialog.TAG) != null) return
        CountdownDialog.newInstance(rankName = getString(R.string.home_countdown_rank_challenger))
            .show(childFragmentManager, CountdownDialog.TAG)
    }

    private fun navigateToMapTab() {
        findNavController().navigate(R.id.mapFragment)
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
