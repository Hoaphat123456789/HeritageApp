package com.hh.heritageapp.ui.screen.study

import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentStudyBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class StudyFragment : BaseFragmentHerit<FragmentStudyBinding, StudyViewModel>({
    FragmentStudyBinding.inflate(it)
}) {
    override val classTypeOfViewModel: Class<StudyViewModel>
        get() = StudyViewModel::class.java

    private val studyAdapter by lazy {
        StudyAdapter(
            onBeginDeepDive = { /* TODO: navigate to deep dive */ },
            onViewAll = { /* TODO: navigate to all sites */ },
        )
    }

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        val spanCount = 2
        val gridLayoutManager = GridLayoutManager(requireContext(), spanCount)
        gridLayoutManager.spanSizeLookup = studyAdapter.buildSpanSizeLookup(spanCount)

        binding.rvStudy.apply {
            layoutManager = gridLayoutManager
            adapter = studyAdapter
        }
    }

    override fun observer() {
        viewModel.studyItems
            .onEach { items -> studyAdapter.submitList(items) }
            .launchIn(scope)
    }

    override fun listener() {
    }
}
