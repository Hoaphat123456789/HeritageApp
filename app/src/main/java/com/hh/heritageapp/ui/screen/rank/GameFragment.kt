package com.hh.heritageapp.ui.screen.rank

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.google.android.gms.maps.StreetViewPanorama
import com.google.android.gms.maps.SupportStreetViewPanoramaFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.StreetViewPanoramaLocation
import com.hh.heritageapp.R
import com.hh.heritageapp.common.base.BaseFragmentHerit
import com.hh.heritageapp.databinding.FragmentGameBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class GameFragment : BaseFragmentHerit<FragmentGameBinding, GameViewModel>(
    FragmentGameBinding::inflate,
) {
    override val classTypeOfViewModel: Class<GameViewModel>
        get() = GameViewModel::class.java

    private var streetViewPanorama: StreetViewPanorama? = null
    private var panoramaValid = false
    private val mainHandler = Handler(Looper.getMainLooper())

    private val errorTimeoutRunnable = Runnable {
        if (panoramaValid || !isAdded) return@Runnable
        showStreetError()
    }

    // ──────────────────────────────────────────────
    // Setup
    // ──────────────────────────────────────────────

    override fun initControl(view: View, savedInstanceState: Bundle?) {
        setupStreetView()
        setupSlider()
    }

    private fun setupStreetView() {
        val streetFragment =
            childFragmentManager.findFragmentById(R.id.streetViewHost)
                    as? SupportStreetViewPanoramaFragment ?: return

        streetFragment.getStreetViewPanoramaAsync { panorama ->
            streetViewPanorama = panorama
            panorama.isStreetNamesEnabled = false
            panorama.setOnStreetViewPanoramaChangeListener { location: StreetViewPanoramaLocation? ->
                if (location?.panoId.isNullOrBlank()) {
                    panoramaValid = false
                    mainHandler.removeCallbacks(errorTimeoutRunnable)
                    hideStreetViewLoading()
                    showStreetError()
                } else {
                    panoramaValid = true
                    mainHandler.removeCallbacks(errorTimeoutRunnable)
                    binding.layoutStreetError.visibility = View.GONE
                    hideStreetViewLoading()
                }
            }
            // Load the initial spot as soon as the panorama is ready
            val spot = viewModel.gameState.value.currentSpot
            if (spot != null) loadSpotPanorama(panorama, spot)
        }
    }

    private fun setupSlider() {
        binding.sliderYears.apply {
            valueFrom = GameViewModel.MIN_YEARS.toFloat()
            valueTo = GameViewModel.MAX_YEARS.toFloat()
            stepSize = GameViewModel.STEP_YEARS.toFloat()
            value = GameViewModel.MIN_YEARS.toFloat()
        }
        binding.tvYearsValue.text =
            getString(R.string.game_years_value_fmt, GameViewModel.MIN_YEARS)

        binding.sliderYears.addOnChangeListener { _, value, _ ->
            binding.tvYearsValue.text = getString(R.string.game_years_value_fmt, value.toInt())
        }
    }

    // ──────────────────────────────────────────────
    // Listeners
    // ──────────────────────────────────────────────

    override fun listener() {
        binding.btnSubmitGuess.setOnClickListener { onSubmitClicked() }

        binding.etHeritageName.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                onSubmitClicked()
                true
            } else false
        }

        binding.btnAi.setOnClickListener {
            showAiHint()
        }

        // CountdownDialog (next question) result
        childFragmentManager.setFragmentResultListener(
            CountdownDialog.RESULT_KEY_NEXT,
            viewLifecycleOwner,
        ) { _, _ ->
            val state = viewModel.gameState.value
            if (state.isAllAnswered) {
                navigateToResult(state)
            } else {
                viewModel.moveToNextQuestion()
                resetInputUI()
            }
        }

        childFragmentManager.setFragmentResultListener(
            AnswerFeedbackBottomSheet.RESULT_CONTINUE,
            viewLifecycleOwner,
        ) { _, _ ->
            viewModel.proceedAfterAnswerFeedback()
        }
    }

    // ──────────────────────────────────────────────
    // Observers
    // ──────────────────────────────────────────────

    override fun observer() {
        // Timer text
        viewModel.gameState
            .map { it.timerText }
            .distinctUntilChanged()
            .onEach { binding.tvTimer.text = it }
            .launchIn(scope)

        // Progress text
        viewModel.gameState
            .map { it.answers.size to it.spots.size }
            .distinctUntilChanged()
            .onEach { (answered, total) ->
                binding.tvProgress.text = getString(R.string.game_progress_fmt, answered, total)
            }
            .launchIn(scope)

        // Current spot changes → reload Street View
        viewModel.gameState
            .map { it.currentSpot }
            .distinctUntilChanged()
            .onEach { spot ->
                if (spot != null) {
                    streetViewPanorama?.let { loadSpotPanorama(it, spot) }
                }
            }
            .launchIn(scope)

        // One-shot events
        viewModel.events
            .onEach { event ->
                when (event) {
                    is GameEvent.ShowAnswerFeedback -> {
                        dismissAiChatIfOpen()
                        showAnswerFeedbackBottomSheet(event.payload)
                    }

                    GameEvent.ShowNextCountdown -> {
                        dismissAiChatIfOpen()
                        showNextQuestionCountdown()
                    }

                    GameEvent.TimerWarning -> showTimerWarningToast()
                }
            }
            .launchIn(scope)
    }

    // ──────────────────────────────────────────────
    // Game logic
    // ──────────────────────────────────────────────

    private fun onSubmitClicked() {
        val name = binding.etHeritageName.text?.toString()?.trim() ?: ""
        if (name.isBlank()) {
            Toast.makeText(
                requireContext(),
                getString(R.string.game_toast_name_required),
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        hideKeyboard()
        val years = binding.sliderYears.value.toInt()
        viewModel.submitGuess(name, years)
        binding.btnSubmitGuess.isEnabled = false
    }

    private fun showAiHint() {
        if (childFragmentManager.findFragmentByTag(AiHintBottomSheet.TAG) != null) return
        val spot = viewModel.gameState.value.currentSpot
        val spotName = spot?.name ?: getString(R.string.game_spot_name_fallback)
        val locationId = spot?.id?.toIntOrNull()
        AiHintBottomSheet.newInstance(spotName, locationId)
            .show(childFragmentManager, AiHintBottomSheet.TAG)
    }

    private fun dismissAiChatIfOpen() {
        val sheet = childFragmentManager.findFragmentByTag(AiHintBottomSheet.TAG)
                as? AiHintBottomSheet
        sheet?.dismissAllowingStateLoss()
    }

    private fun showTimerWarningToast() {
        if (!isAdded) return
        Toast.makeText(
            requireContext(),
            getString(R.string.game_timer_warning_fmt, GameViewModel.WARNING_SECONDS),
            Toast.LENGTH_LONG,
        ).show()
    }

    private fun showAnswerFeedbackBottomSheet(payload: AnswerFeedbackPayload) {
        if (childFragmentManager.findFragmentByTag(AnswerFeedbackBottomSheet.TAG) != null) return
        AnswerFeedbackBottomSheet.newInstance(payload)
            .show(childFragmentManager, AnswerFeedbackBottomSheet.TAG)
    }

    private fun showNextQuestionCountdown() {
        if (childFragmentManager.findFragmentByTag(CountdownDialog.TAG) != null) return
        CountdownDialog.newInstance(
            label = getString(R.string.countdown_label_next_question),
            resultKey = CountdownDialog.RESULT_KEY_NEXT,
        ).show(childFragmentManager, CountdownDialog.TAG)
    }

    private fun navigateToResult(state: GameState) {
        findNavController().navigate(
            GameFragmentDirections.actionGameFragmentToResultFragment(
                correctCount = state.correctCount,
                totalCount = state.totalQuestions,
                actualNames = state.answers.map { it.spot.name }.toTypedArray(),
                guessedNames = state.answers.map { it.guessedName }.toTypedArray(),
                isCorrects = state.answers.map { it.isNameCorrect }.toBooleanArray(),
            ),
        )
    }

    private fun resetInputUI() {
        binding.etHeritageName.setText("")
        binding.sliderYears.value = GameViewModel.MIN_YEARS.toFloat()
        binding.tvYearsValue.text =
            getString(R.string.game_years_value_fmt, GameViewModel.MIN_YEARS)
        binding.btnSubmitGuess.isEnabled = true
        binding.layoutStreetError.visibility = View.GONE
    }

    // ──────────────────────────────────────────────
    // Street View helpers
    // ──────────────────────────────────────────────

    private fun loadSpotPanorama(panorama: StreetViewPanorama, spot: RankHeritageSpot) {
        panoramaValid = false
        binding.layoutStreetError.visibility = View.GONE
        showStreetViewLoading()
        mainHandler.removeCallbacks(errorTimeoutRunnable)
        panorama.setPosition(
            LatLng(spot.latitude, spot.longitude),
            spot.streetViewSearchRadiusMeters
        )
        mainHandler.postDelayed(errorTimeoutRunnable, STREET_VIEW_TIMEOUT_MS)
    }

    private fun showStreetViewLoading() {
        binding.layoutStreetLoading.visibility = View.VISIBLE
    }

    private fun hideStreetViewLoading() {
        binding.layoutStreetLoading.visibility = View.GONE
    }

    private fun showStreetError() {
        if (!isAdded) return
        hideStreetViewLoading()
        binding.layoutStreetError.visibility = View.VISIBLE
    }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    override fun onDestroyView() {
        mainHandler.removeCallbacks(errorTimeoutRunnable)
        hideStreetViewLoading()
        streetViewPanorama = null
        super.onDestroyView()
    }

    companion object {
        private const val STREET_VIEW_TIMEOUT_MS = 15_000L
    }
}
