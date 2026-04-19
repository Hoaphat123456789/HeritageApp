package com.hh.heritageapp.ui.screen.rank

import android.graphics.Rect
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentRankBinding
import java.util.Locale
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RankFragment : BaseFragmentHerit<FragmentRankBinding, RankViewModel>({
    FragmentRankBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<RankViewModel>
        get() = RankViewModel::class.java

    private val rankAdapter by lazy {
        RankScreenAdapter(onRankNow = { showCountdownDialog() })
    }

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        val gridLayoutManager = GridLayoutManager(requireContext(), 2)
        gridLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                when (rankAdapter.getItemViewType(position)) {
                    RankScreenAdapter.TYPE_LADDER_ITEM -> 1
                    else -> 2
                }
        }

        val gapPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 6f, resources.displayMetrics,
        ).toInt()
        val sidePx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 24f, resources.displayMetrics,
        ).toInt()

        binding.rvRankScreen.apply {
            layoutManager = gridLayoutManager
            adapter = rankAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State,
                ) {
                    val pos = parent.getChildAdapterPosition(view)
                    if (pos == RecyclerView.NO_ID.toInt()) return
                    when (rankAdapter.getItemViewType(pos)) {
                        RankScreenAdapter.TYPE_LADDER_ITEM -> {
                            val lp = view.layoutParams as GridLayoutManager.LayoutParams
                            outRect.left = if (lp.spanIndex == 0) sidePx else gapPx
                            outRect.right = if (lp.spanIndex == 0) gapPx else sidePx
                        }
                        else -> {
                            outRect.left = 0
                            outRect.right = 0
                        }
                    }
                }
            })
        }
    }

    override fun observer() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.rankItems.collect { items ->
                    rankAdapter.submitList(items)
                }
            }
        }
    }

    override fun listener() {
        childFragmentManager.setFragmentResultListener(
            CountdownDialog.RESULT_KEY,
            viewLifecycleOwner,
        ) { _, _ ->
            findNavController().navigate(
                RankFragmentDirections.actionRankFragmentToGameFragment(),
            )
        }
    }

    private fun showCountdownDialog() {
        if (childFragmentManager.findFragmentByTag(CountdownDialog.TAG) != null) return
        val tier = viewModel.rankState.value.currentTier
        val rankName = getString(tier.displayNameRes).uppercase(Locale.getDefault())
        CountdownDialog.newInstance(rankName)
            .show(childFragmentManager, CountdownDialog.TAG)
    }
}
