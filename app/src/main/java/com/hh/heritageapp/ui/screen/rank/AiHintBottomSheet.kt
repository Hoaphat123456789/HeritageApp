package com.hh.heritageapp.ui.screen.rank

import android.app.Dialog
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.hh.heritageapp.R
import com.hh.heritageapp.databinding.BottomSheetAiHintBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AiHintBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetAiHintBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AiHintViewModel by viewModels()

    private val adapter = AiChatAdapter()
    private val messages = mutableListOf<AiChatMessage>()

    private val spotName: String
        get() = arguments?.getString(ARG_SPOT_NAME) ?: getString(R.string.heritage_this)

    private val locationId: Int?
        get() = arguments?.takeIf { it.containsKey(ARG_LOCATION_ID) }?.getInt(ARG_LOCATION_ID)

    override fun getTheme(): Int = R.style.Theme_HeritageApp_BottomSheet_Dark

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).also { dlg ->
            dlg.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetAiHintBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupChips()
        setupInput()
        showGreeting()
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog ?: return
        val sheet =
            dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
                ?: return

        sheet.background = null
        sheet.backgroundTintList = null

        sheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        sheet.requestLayout()

        val behavior = BottomSheetBehavior.from(sheet)
        behavior.isFitToContents = false
        behavior.expandedOffset = 0
        behavior.peekHeight = 0
        behavior.skipCollapsed = true
        behavior.isDraggable = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    private fun setupRecyclerView() {
        val llm = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        binding.rvChat.apply {
            layoutManager = llm
            adapter = this@AiHintBottomSheet.adapter
            itemAnimator = null
        }
    }

    private fun setupChips() {
        val ctx = requireContext()
        val suggestions = listOf(
            ctx.getString(R.string.ai_hint_chip_architecture),
            ctx.getString(R.string.ai_hint_chip_history_fmt, spotName),
            ctx.getString(R.string.ai_hint_chip_unesco),
            ctx.getString(R.string.ai_hint_chip_culture_fmt, spotName),
            ctx.getString(R.string.ai_hint_chip_visit_timing),
        )
        suggestions.forEach { text ->
            val chip = TextView(requireContext()).apply {
                this.text = text
                textSize = 12f
                setTextColor(0xFFAAAAAA.toInt())
                setBackgroundResource(R.drawable.bg_chat_chip)
                setPadding(dpToPx(14), dpToPx(8), dpToPx(14), dpToPx(8))
                layoutParams = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { marginEnd = dpToPx(8) }
                setOnClickListener { sendMessage(text) }
            }
            binding.layoutChips.addView(chip)
        }
    }

    private fun setupInput() {
        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnSend.setOnClickListener { commitInput() }

        binding.etInput.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                commitInput()
                true
            } else false
        }
    }

    private fun commitInput() {
        val text = binding.etInput.text?.toString()?.trim() ?: return
        if (text.isBlank()) return
        binding.etInput.setText("")
        hideKeyboard()
        sendMessage(text)
    }

    private fun showGreeting() {
        val greeting = AiChatMessage(
            content = getString(R.string.ai_hint_greeting_fmt, spotName),
            type = AiChatMessage.Type.AI,
            timestamp = getString(R.string.chat_just_finished),
        )
        addMessage(greeting)
    }

    private fun sendMessage(text: String) {
        addMessage(
            AiChatMessage(
                content = text,
                type = AiChatMessage.Type.USER,
            ),
        )
        setInputEnabled(false)
        val typingId = addTypingIndicator()

        viewModel.sendChatMessage(text, locationId) { reply ->
            if (!isAdded) return@sendChatMessage
            removeTypingIndicator(typingId)
            val body = reply.ifBlank { getString(R.string.chat_reply_empty) }
            addMessage(
                AiChatMessage(
                    content = body,
                    type = AiChatMessage.Type.AI,
                    timestamp = getString(R.string.chat_just_finished),
                ),
            )
            setInputEnabled(true)
        }
    }

    private fun addMessage(msg: AiChatMessage) {
        messages.add(msg)

        adapter.submitList(messages.toList()) {
            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
        }
    }

    private fun addTypingIndicator(): String {
        val typing = AiChatMessage(
            content = "",
            type = AiChatMessage.Type.TYPING,
        )
        messages.add(typing)
        adapter.submitList(messages.toList()) {
            binding.rvChat.scrollToPosition(adapter.itemCount - 1)
        }
        return typing.id
    }

    private fun removeTypingIndicator(id: String) {
        messages.removeAll { it.id == id }
        adapter.submitList(messages.toList()) {
            if (adapter.itemCount > 0) {
                binding.rvChat.scrollToPosition(adapter.itemCount - 1)
            }
        }
    }

    private fun setInputEnabled(enabled: Boolean) {
        binding.etInput.isEnabled = enabled
        binding.btnSend.alpha = if (enabled) 1f else 0.4f
        binding.btnSend.isEnabled = enabled
    }

    private fun hideKeyboard() {
        val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "AiHintBottomSheet"
        private const val ARG_SPOT_NAME = "spot_name"
        private const val ARG_LOCATION_ID = "location_id"

        fun newInstance(spotName: String, locationId: Int? = null): AiHintBottomSheet =
            AiHintBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_SPOT_NAME, spotName)
                    locationId?.let { putInt(ARG_LOCATION_ID, it) }
                }
            }
    }
}
