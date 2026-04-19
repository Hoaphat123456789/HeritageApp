package com.hh.heritageapp.ui.screen.rank

import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentResultBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ResultFragment : BaseFragmentHerit<FragmentResultBinding, ResultViewModel>(
    FragmentResultBinding::inflate,
) {
    override val classTypeOfViewModel: Class<ResultViewModel>
        get() = ResultViewModel::class.java

    private val args: ResultFragmentArgs by navArgs()

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        val correct = args.correctCount
        val total = args.totalCount

        binding.tvScoreBig.text = getString(R.string.result_score_fmt, correct, total)
        binding.tvScoreLabel.text = getString(R.string.result_score_label_correct)
        binding.tvEncouragement.text = encouragementText(correct, total)

        // Build answer list from args
        val actualNames = args.actualNames.toList()
        val guessedNames = args.guessedNames.toList()
        val isCorrects = args.isCorrects.toList()

        val items = actualNames.indices.map { i ->
            ResultAnswerItem(
                actualName = actualNames.getOrElse(i) { "?" },
                guessedName = guessedNames.getOrElse(i) { "" },
                isCorrect = isCorrects.getOrElse(i) { false },
            )
        }

        binding.rvAnswers.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = ResultAnswerAdapter(items)
        }
    }

    override fun listener() {
        binding.btnBackToRank.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun encouragementText(correct: Int, total: Int): String = when {
        correct == total -> getString(R.string.result_encouragement_perfect)
        correct >= total * 0.8 -> getString(R.string.result_encouragement_excellent)
        correct >= total * 0.6 -> getString(R.string.result_encouragement_good)
        correct >= total * 0.4 -> getString(R.string.result_encouragement_try_harder)
        else -> getString(R.string.result_encouragement_practice_more)
    }
}
