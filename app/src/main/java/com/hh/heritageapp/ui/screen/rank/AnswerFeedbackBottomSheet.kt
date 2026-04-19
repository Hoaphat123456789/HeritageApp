package com.hh.heritageapp.ui.screen.rank

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.BottomSheetAnswerFeedbackBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

class AnswerFeedbackBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAnswerFeedbackBinding? = null
    private val binding get() = _binding!!

    private val gson = Gson()

    private val payload: AnswerFeedbackPayload
        get() = gson.fromJson(
            requireArguments().getString(ARG_JSON)!!,
            AnswerFeedbackPayload::class.java,
        )

    override fun getTheme(): Int = R.style.Theme_HeritageApp_BottomSheet_Dark

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetAnswerFeedbackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindPayload()
        binding.btnContinue.setOnClickListener {
            parentFragmentManager.setFragmentResult(RESULT_CONTINUE, Bundle())
            dismiss()
        }
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog ?: return
        val sheet =
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
                ?: return
        sheet.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        val behavior = BottomSheetBehavior.from(sheet)
        behavior.skipCollapsed = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.isDraggable = false
    }

    private fun bindPayload() {
        val p = payload
        val ctx = requireContext()
        binding.tvStatusTitle.text = p.statusTitle
        binding.tvSubtitle.text = p.subtitle
        binding.tvDescription.text = p.description

        val titleColor = when (p.titleKind) {
            AnswerFeedbackKinds.FULL -> R.color.home_green_light
            AnswerFeedbackKinds.PARTIAL -> R.color.home_green_active
            AnswerFeedbackKinds.MISSED, AnswerFeedbackKinds.TIMEOUT -> R.color.home_text_warm
            else -> R.color.home_text_primary
        }
        binding.tvStatusTitle.setTextColor(ContextCompat.getColor(ctx, titleColor))

        val nf = NumberFormat.getNumberInstance(Locale.US)
        binding.tvPointsValue.text = nf.format(p.pointsEarned)

        binding.tvNameScore.text = p.nameScoreLine
        binding.tvAgeScore.text = p.ageScoreLine

        val pct = (p.similarity01.coerceIn(0f, 1f) * 100f).roundToInt()
        binding.progressSimilarity.progress = pct
        binding.tvSimilarityLabel.text = p.similarityPercentLabel
        binding.tvTimelineLabel.text = p.timelineLabel
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "AnswerFeedbackBottomSheet"
        const val RESULT_CONTINUE = "answer_feedback_continue"
        private const val ARG_JSON = "json"

        fun newInstance(payload: AnswerFeedbackPayload): AnswerFeedbackBottomSheet =
            AnswerFeedbackBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_JSON, Gson().toJson(payload))
                }
            }
    }
}
