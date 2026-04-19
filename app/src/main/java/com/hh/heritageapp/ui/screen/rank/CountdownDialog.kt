package com.hh.heritageapp.ui.screen.rank

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import com.hh.app.libbase.common.BaseDialogFragmentVBNotVM
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.DialogCountdownBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CountdownDialog : BaseDialogFragmentVBNotVM<DialogCountdownBinding>(
    DialogCountdownBinding::inflate,
) {
    override val isFullScreen: Boolean = true

    override fun getTheme(): Int = R.style.Theme_HeritageApp_Dialog_Countdown

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            statusBarColor = android.graphics.Color.TRANSPARENT
        }
    }

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        val label = arguments?.getString(ARG_LABEL) ?: getString(R.string.prepare_yourself)
        val rankName = arguments?.getString(ARG_RANK_NAME).orEmpty()

        binding.tvCountdownLabel.text = label.uppercase()
        if (rankName.isNotEmpty()) {
            binding.tvCountdownRankLabel.text =
                getString(R.string.countdown_rank_challenge_format, rankName)
            binding.tvCountdownRankLabel.visibility = View.VISIBLE
        } else {
            binding.tvCountdownRankLabel.visibility = View.GONE
        }

        binding.tvCountdown.alpha = 0f
        startCountdown()
    }

    override fun listener() {
        binding.tvSkip.setOnClickListener { finishCountdown() }
        binding.root.setOnClickListener { /* consume */ }
    }

    // ──────────────────────────────────────────────
    // Countdown
    // ──────────────────────────────────────────────

    private fun startCountdown() {
        scope.launch {
            for (count in 3 downTo 1) {
                showNumber(count.toString(), isLast = false)
                delay(900)
                animateOut()
                delay(100)
            }
            showNumber(getString(R.string.countdown_go), isLast = true)
            delay(700)
            finishCountdown()
        }
    }

    private fun showNumber(text: String, isLast: Boolean) {
        binding.tvCountdown.apply {
            this.text = text
            if (isLast) {
                setTextColor(ContextCompat.getColor(context, R.color.home_green_active))
                textSize = 96f
            } else {
                setTextColor(ContextCompat.getColor(context, R.color.home_gold))
                textSize = 128f
            }
            alpha = 0f
            scaleX = 1.6f
            scaleY = 1.6f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(350)
                .setInterpolator(DecelerateInterpolator(2f))
                .start()
        }
    }

    private fun animateOut() {
        binding.tvCountdown.animate()
            .alpha(0f)
            .scaleX(0.7f)
            .scaleY(0.7f)
            .setDuration(120)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun finishCountdown() {
        binding.root.animate()
            .alpha(0f)
            .setDuration(300)
            .withEndAction {
                val key = arguments?.getString(ARG_RESULT_KEY) ?: RESULT_KEY
                setFragmentResult(key, bundleOf())
                dismiss()
            }
            .start()
    }

    companion object {
        const val TAG = "CountdownDialog"
        const val RESULT_KEY = "countdown_finished"
        const val RESULT_KEY_NEXT = "countdown_next_question"

        private const val ARG_RANK_NAME = "rank_name"
        private const val ARG_LABEL = "label"
        private const val ARG_RESULT_KEY = "result_key"

        fun newInstance(
            rankName: String = "",
            label: String? = null,
            resultKey: String = RESULT_KEY,
        ): CountdownDialog = CountdownDialog().apply {
            arguments = Bundle().apply {
                putString(ARG_RANK_NAME, rankName)
                putString(ARG_RESULT_KEY, resultKey)
                if (!label.isNullOrEmpty()) putString(ARG_LABEL, label)
            }
        }
    }
}
