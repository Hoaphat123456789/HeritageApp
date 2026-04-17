package com.hh.heritageapp.ui.screen.rank

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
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

    @SuppressLint("SetTextI18n")
    override fun initControl(view: View, savedInstanceState: Bundle?) {
        val correct = args.correctCount
        val total = args.totalCount

        binding.tvScoreBig.text = "$correct / $total"
        binding.tvScoreLabel.text = "CORRECT ANSWERS"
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
            // Pop back to rankFragment, clearing the game stack
            findNavController().popBackStack(
                com.hh.heritageapp.R.id.rankFragment,
                false,
            )
        }
    }

    private fun encouragementText(correct: Int, total: Int): String = when {
        correct == total -> "Hoàn hảo! 🏆"
        correct >= total * 0.8 -> "Xuất sắc!"
        correct >= total * 0.6 -> "Tốt lắm!"
        correct >= total * 0.4 -> "Cố gắng thêm!"
        else -> "Luyện tập thêm nhé!"
    }
}
