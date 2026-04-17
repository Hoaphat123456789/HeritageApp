package com.hh.heritageapp.ui.screen.rank

import android.graphics.Rect
import android.util.TypedValue
import android.view.View
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentRankBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class RankFragment : BaseFragmentHerit<FragmentRankBinding, RankViewModel>({
    FragmentRankBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<RankViewModel>
        get() = RankViewModel::class.java

    private val rankAdapter by lazy {
        RankScreenAdapter(onRankNow = { showCountdownDialog() })
    }

    override fun initControl(view: View, savedInstanceState: android.os.Bundle?) {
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
        viewModel.rankItems
            .onEach { items -> rankAdapter.submitList(items) }
            .launchIn(scope)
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
        val rankName = viewModel.rankState.value.currentTier.displayName.uppercase()
        CountdownDialog.newInstance(rankName)
            .show(childFragmentManager, CountdownDialog.TAG)
    }
}
