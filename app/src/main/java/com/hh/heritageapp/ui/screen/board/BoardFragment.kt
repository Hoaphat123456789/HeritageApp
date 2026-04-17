package com.hh.heritageapp.ui.screen.board

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentBoardBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class BoardFragment : BaseFragmentHerit<FragmentBoardBinding, BoardViewModel>({
    FragmentBoardBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<BoardViewModel>
        get() = BoardViewModel::class.java

    private val boardAdapter by lazy { BoardAdapter() }

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        binding.rvBoard.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = boardAdapter
        }
    }

    override fun observer() {
        viewModel.boardItems
            .onEach { items -> boardAdapter.submitList(items) }
            .launchIn(scope)
    }

    override fun listener() {
    }
}
